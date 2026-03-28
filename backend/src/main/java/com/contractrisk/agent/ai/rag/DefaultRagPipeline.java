package com.contractrisk.agent.ai.rag;

import com.contractrisk.agent.ai.embedding.EmbeddingService;
import com.contractrisk.agent.ai.llm.LlmClient;
import com.contractrisk.agent.ai.llm.MockLlmClient;
import com.contractrisk.agent.ai.prompt.RiskAnalysisPrompt;
import com.contractrisk.agent.ai.splitter.ClauseChunk;
import com.contractrisk.agent.ai.splitter.ContractSplitter;
import com.contractrisk.agent.ai.vectorstore.VectorDocument;
import com.contractrisk.agent.ai.vectorstore.VectorStore;
import com.contractrisk.agent.module.risk.entity.RiskResult;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 默认RAG Pipeline实现：
 * 切分 → Embedding → 向量检索 → Prompt组装 → LLM → 解析结果
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DefaultRagPipeline implements RagPipeline {

    private final ContractSplitter contractSplitter;
    private final EmbeddingService embeddingService;
    private final VectorStore vectorStore;
    private final LlmClient llmClient;
    private final ObjectMapper objectMapper;

    @Value("${rag.top-k:3}")
    private int topK;

    @Override
    public List<RiskResult> analyzeContract(String rawText, Long taskId, Long contractId, String mode) {
        if (rawText == null || rawText.isBlank()) {
            log.warn("合同文本为空，跳过分析, taskId={}", taskId);
            return List.of();
        }

        // Step 1: 切分合同文本
        List<ClauseChunk> chunks = contractSplitter.split(rawText);
        log.info("合同切分完成，共 {} 个切片, taskId={}", chunks.size(), taskId);

        // 根据mode选择LLM客户端
        LlmClient effectiveLlmClient = selectLlmClient(mode);

        // Step 2: 逐切片分析
        List<RiskResult> allResults = new ArrayList<>();
        for (ClauseChunk chunk : chunks) {
            try {
                List<RiskResult> chunkResults = analyzeChunk(chunk, taskId, contractId, effectiveLlmClient);
                allResults.addAll(chunkResults);
            } catch (Exception e) {
                log.error("切片分析失败, chunkIndex={}, error={}", chunk.getIndex(), e.getMessage());
                // 单个切片失败不中断整体流程
            }
        }

        log.info("合同分析完成，共识别 {} 个风险点, taskId={}", allResults.size(), taskId);
        return allResults;
    }

    /**
     * 根据mode选择LLM客户端
     */
    private LlmClient selectLlmClient(String mode) {
        if ("mock".equals(mode)) {
            log.info("使用 Mock LLM（任务级mode={})", mode);
            return new MockLlmClient(objectMapper);
        }
        // rag和llm模式都使用配置的真实LLM
        return llmClient;
    }

    @Override
    public List<RiskResult> analyzeChunk(ClauseChunk chunk, Long taskId, Long contractId) {
        // 兼容旧接口，默认使用配置的LLM
        return analyzeChunk(chunk, taskId, contractId, llmClient);
    }

    /**
     * 使用指定LLM客户端分析单个条款切片
     */
    public List<RiskResult> analyzeChunk(ClauseChunk chunk, Long taskId, Long contractId, LlmClient client) {
        String clauseText = chunk.getText();

        // Step 2: 向量化当前条款
        float[] queryEmbedding = embeddingService.embed(clauseText);

        // Step 3: 检索相关法律条文
        List<VectorDocument> retrieved = vectorStore.search(queryEmbedding, topK);
        String retrievedContext = formatRetrievedContext(retrieved);

        // Step 4: 组装Prompt并调用LLM
        String userMessage = RiskAnalysisPrompt.buildUserMessage(clauseText, retrievedContext);
        String llmResponse = client.chat(RiskAnalysisPrompt.SYSTEM_PROMPT, userMessage);

        // Step 5: 解析LLM输出的JSON
        List<RiskAnalysisResult> analysisResults = parseLlmResponse(llmResponse);

        // Step 6: 转换为RiskResult实体
        return analysisResults.stream()
                .map(r -> toRiskResult(r, chunk, taskId, contractId))
                .collect(Collectors.toList());
    }

    /**
     * 将检索到的文档格式化为Prompt中的参考文本
     */
    private String formatRetrievedContext(List<VectorDocument> docs) {
        if (docs.isEmpty()) return "（暂无相关法律参考）";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < docs.size(); i++) {
            VectorDocument doc = docs.get(i);
            sb.append(i + 1).append(". 【").append(doc.getSource()).append("】\n");
            sb.append(doc.getContent()).append("\n\n");
        }
        return sb.toString().trim();
    }

    /**
     * 解析LLM返回的JSON，容错处理各种格式问题
     */
    private List<RiskAnalysisResult> parseLlmResponse(String response) {
        if (response == null || response.isBlank()) return List.of();
        try {
            // 尝试直接解析为数组
            String cleaned = extractJsonArray(response);
            return objectMapper.readValue(cleaned, new TypeReference<List<RiskAnalysisResult>>() {});
        } catch (Exception e) {
            log.warn("LLM响应JSON解析失败，原始内容: {}", response, e);
            return List.of();
        }
    }

    /**
     * 从LLM响应中提取JSON数组（处理模型可能输出的额外文字）
     */
    private String extractJsonArray(String text) {
        int start = text.indexOf('[');
        int end = text.lastIndexOf(']');
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        // 如果是JSON对象包裹的数组（response_format: json_object时）
        if (text.trim().startsWith("{")) {
            try {
                var node = objectMapper.readTree(text);
                // 找第一个数组字段
                var iter = node.fields();
                while (iter.hasNext()) {
                    var entry = iter.next();
                    if (entry.getValue().isArray()) {
                        return entry.getValue().toString();
                    }
                }
            } catch (Exception ignored) {}
        }
        return "[]";
    }

    /**
     * 将LLM分析结果转换为数据库实体
     */
    private RiskResult toRiskResult(RiskAnalysisResult r, ClauseChunk chunk, Long taskId, Long contractId) {
        RiskResult result = new RiskResult();
        result.setTaskId(taskId);
        result.setContractId(contractId);
        result.setClauseText(chunk.getText());
        result.setRiskType(r.getRiskType());
        result.setRiskLevel(r.getRiskLevel());
        result.setAnalysis(r.getAnalysis());
        result.setImpactOnPartyA(r.getImpactOnPartyA());
        result.setImpactOnPartyB(r.getImpactOnPartyB());
        result.setRevisionSuggestion(r.getRevisionSuggestion());
        result.setReplacementText(r.getReplacementText());
        // 记录条款位置，用于前端高亮
        result.setClausePosition(String.format(
                "{\"index\":%d,\"start\":%d,\"end\":%d,\"clauseNo\":\"%s\"}",
                chunk.getIndex(), chunk.getStartOffset(), chunk.getEndOffset(),
                chunk.getClauseNo() != null ? chunk.getClauseNo() : ""
        ));
        return result;
    }
}
