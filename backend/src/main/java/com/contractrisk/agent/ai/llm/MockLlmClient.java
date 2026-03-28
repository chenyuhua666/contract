package com.contractrisk.agent.ai.llm;

import com.contractrisk.agent.ai.rag.RiskAnalysisResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * Mock LLM客户端：不调用任何外部API，直接返回预设的结构化风险分析
 * 用于开发、测试和演示
 */
@Slf4j
@RequiredArgsConstructor
public class MockLlmClient implements LlmClient {

    private final ObjectMapper objectMapper;

    @Override
    public String chat(String systemPrompt, String userMessage) {
        log.debug("[Mock LLM] 收到请求，返回预设风险分析");

        // 根据条款内容关键词返回不同的Mock结果
        String riskLevel = detectRiskLevel(userMessage);
        String riskType = detectRiskType(userMessage);

        RiskAnalysisResult result = new RiskAnalysisResult();
        result.setRiskType(riskType);
        result.setRiskLevel(riskLevel);
        result.setAnalysis("【Mock分析】该条款存在" + riskType + "风险，建议审慎评估。");
        result.setImpactOnPartyA("甲方在该条款下具有一定优势地位");
        result.setImpactOnPartyB("乙方需注意该条款带来的潜在风险");
        result.setRevisionSuggestion("建议双方协商，明确该条款的具体权利义务边界");
        result.setReplacementText("【建议替换文本】双方应在平等协商基础上，明确约定各自的权利与义务，确保条款公平合理。");

        try {
            // 包装为数组，与真实LLM输出格式一致
            return objectMapper.writeValueAsString(List.of(result));
        } catch (Exception e) {
            return "[]";
        }
    }

    private String detectRiskLevel(String text) {
        if (text.contains("违约金") || text.contains("赔偿") || text.contains("终止")) return "红色";
        if (text.contains("保密") || text.contains("管辖") || text.contains("续约")) return "黄色";
        return "绿色";
    }

    private String detectRiskType(String text) {
        if (text.contains("违约金") || text.contains("赔偿")) return "违约责任风险";
        if (text.contains("保密")) return "保密条款风险";
        if (text.contains("管辖") || text.contains("仲裁")) return "争议解决风险";
        if (text.contains("续约") || text.contains("续签")) return "自动续约风险";
        if (text.contains("付款") || text.contains("支付")) return "付款条款风险";
        return "权利义务不对等";
    }
}
