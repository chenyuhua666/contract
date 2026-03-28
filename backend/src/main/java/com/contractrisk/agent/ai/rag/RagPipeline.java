package com.contractrisk.agent.ai.rag;

import com.contractrisk.agent.ai.splitter.ClauseChunk;
import com.contractrisk.agent.module.risk.entity.RiskResult;

import java.util.List;

/**
 * RAG Pipeline接口：完整的合同风险分析流程
 */
public interface RagPipeline {

    /**
     * 对单个合同条款切片执行RAG风险分析
     *
     * @param chunk     条款切片
     * @param taskId    审查任务ID
     * @param contractId 合同ID
     * @return 该切片识别出的风险结果列表（可能为空）
     */
    List<RiskResult> analyzeChunk(ClauseChunk chunk, Long taskId, Long contractId);

    /**
     * 对整份合同执行完整RAG分析
     *
     * @param rawText    合同原始文本
     * @param taskId     审查任务ID
     * @param contractId 合同ID
     * @param mode       执行模式: mock/rag/llm
     * @return 所有风险结果
     */
    List<RiskResult> analyzeContract(String rawText, Long taskId, Long contractId, String mode);
}
