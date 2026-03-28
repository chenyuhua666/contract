package com.contractrisk.agent.common.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.contractrisk.agent.ai.rag.RagPipeline;
import com.contractrisk.agent.module.contract.entity.Contract;
import com.contractrisk.agent.module.contract.mapper.ContractMapper;
import com.contractrisk.agent.module.review.entity.ReviewTask;
import com.contractrisk.agent.module.review.mapper.ReviewTaskMapper;
import com.contractrisk.agent.module.risk.entity.RiskResult;
import com.contractrisk.agent.module.risk.mapper.RiskResultMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 异步审查服务：避免同类内部调用导致@Async失效
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AsyncService {

    private final ReviewTaskMapper reviewTaskMapper;
    private final ContractMapper contractMapper;
    private final RiskResultMapper riskResultMapper;
    private final RagPipeline ragPipeline;

    @Async("taskExecutor")
    public void executeReviewAsync(Long taskId) {
        ReviewTask task = reviewTaskMapper.selectById(taskId);
        if (task == null) {
            log.error("审查任务不存在, taskId={}", taskId);
            return;
        }

        try {
            task.setStatus(1); // 执行中
            reviewTaskMapper.updateById(task);

            Contract contract = contractMapper.selectById(task.getContractId());

            // NPE防护：合同不存在或未解析
            if (contract == null) {
                throw new RuntimeException("合同不存在, contractId=" + task.getContractId());
            }
            if (contract.getRawText() == null || contract.getRawText().isBlank()) {
                throw new RuntimeException("合同内容为空或尚未解析, contractId=" + task.getContractId());
            }

            String rawText = contract.getRawText();

            // 调用RAG Pipeline执行分析，传入task的mode
            List<RiskResult> results = ragPipeline.analyzeContract(
                    rawText, task.getId(), task.getContractId(), task.getMode());

            // 事务边界：先删旧结果再插入新结果
            executeWithTransaction(task.getId(), results);

            task.setStatus(2); // 完成
            task.setFinishedAt(LocalDateTime.now());
            reviewTaskMapper.updateById(task);
            log.info("审查任务完成, taskId={}, 风险数={}", taskId, results.size());

        } catch (Exception e) {
            log.error("审查任务执行失败, taskId={}", taskId, e);
            task.setStatus(3); // 失败
            task.setErrorMsg(e.getMessage());
            task.setFinishedAt(LocalDateTime.now());
            reviewTaskMapper.updateById(task);
        }
    }

    /**
     * 事务边界：删除旧结果 + 插入新结果
     */
    @Transactional(rollbackFor = Exception.class)
    public void executeWithTransaction(Long taskId, List<RiskResult> results) {
        // 删除该任务的旧结果
        LambdaQueryWrapper<RiskResult> wrapper = new LambdaQueryWrapper<RiskResult>()
                .eq(RiskResult::getTaskId, taskId);
        riskResultMapper.delete(wrapper);

        // 插入新结果
        results.forEach(riskResultMapper::insert);
    }
}
