package com.contractrisk.agent.module.review.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.contractrisk.agent.common.exception.BusinessException;
import com.contractrisk.agent.common.service.AsyncService;
import com.contractrisk.agent.module.contract.entity.Contract;
import com.contractrisk.agent.module.contract.mapper.ContractMapper;
import com.contractrisk.agent.module.review.entity.ReviewTask;
import com.contractrisk.agent.module.review.mapper.ReviewTaskMapper;
import com.contractrisk.agent.module.review.service.ReviewTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewTaskServiceImpl implements ReviewTaskService {

    private final ReviewTaskMapper reviewTaskMapper;
    private final ContractMapper contractMapper;
    private final AsyncService asyncService;

    @Override
    public ReviewTask startReview(Long contractId, String mode, Long userId) {
        Contract contract = contractMapper.selectById(contractId);
        if (contract == null || !contract.getUserId().equals(userId)) {
            throw new BusinessException(404, "合同不存在");
        }
        if (contract.getParseStatus() != 2) {
            throw new BusinessException(400, "合同尚未解析完成，请等待解析后再发起审查");
        }

        // Bug 8: 检查是否已有待执行或执行中的任务，防止重复提交
        LambdaQueryWrapper<ReviewTask> wrapper = new LambdaQueryWrapper<ReviewTask>()
                .eq(ReviewTask::getContractId, contractId)
                .eq(ReviewTask::getUserId, userId)
                .in(ReviewTask::getStatus, 0, 1); // 待执行或执行中
        Long existingCount = reviewTaskMapper.selectCount(wrapper);
        if (existingCount > 0) {
            throw new BusinessException(400, "该合同已有正在执行中的审查任务，请等待完成后查看结果");
        }

        ReviewTask task = new ReviewTask();
        task.setContractId(contractId);
        task.setUserId(userId);
        task.setStatus(0);
        task.setMode(mode != null ? mode : "mock");
        reviewTaskMapper.insert(task);

        // Bug 2: 通过AsyncService调用，避免同类内部@Async失效
        asyncService.executeReviewAsync(task.getId());
        return task;
    }

    @Override
    public ReviewTask getStatus(Long taskId, Long userId) {
        ReviewTask task = reviewTaskMapper.selectById(taskId);
        if (task == null || !task.getUserId().equals(userId)) {
            throw new BusinessException(404, "任务不存在");
        }
        return task;
    }
}
