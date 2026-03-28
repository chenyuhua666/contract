package com.contractrisk.agent.module.review.service;

import com.contractrisk.agent.module.review.entity.ReviewTask;

public interface ReviewTaskService {

    /** 发起审查任务，异步执行 */
    ReviewTask startReview(Long contractId, String mode, Long userId);

    /** 查询任务状态 */
    ReviewTask getStatus(Long taskId, Long userId);
}
