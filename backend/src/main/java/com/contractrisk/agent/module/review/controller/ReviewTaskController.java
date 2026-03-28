package com.contractrisk.agent.module.review.controller;

import com.contractrisk.agent.common.exception.BusinessException;
import com.contractrisk.agent.common.result.Result;
import com.contractrisk.agent.common.util.UserContext;
import com.contractrisk.agent.module.review.entity.ReviewTask;
import com.contractrisk.agent.module.review.service.ReviewTaskService;
import com.contractrisk.agent.module.risk.entity.RiskResult;
import com.contractrisk.agent.module.risk.service.RiskResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/review")
@RequiredArgsConstructor
public class ReviewTaskController {

    private final ReviewTaskService reviewTaskService;
    private final RiskResultService riskResultService;

    /**
     * 发起审查
     * 请求体: {"contractId": 1, "mode": "mock"}
     */
    @PostMapping("/start")
    public Result<ReviewTask> start(@RequestBody Map<String, Object> body) {
        Long contractId = Long.valueOf(body.get("contractId").toString());
        String mode = (String) body.getOrDefault("mode", "mock");
        Long userId = UserContext.getUserId();
        return Result.ok(reviewTaskService.startReview(contractId, mode, userId));
    }

    /** 查询任务状态（前端轮询） */
    @GetMapping("/{taskId}/status")
    public Result<ReviewTask> status(@PathVariable Long taskId) {
        Long userId = UserContext.getUserId();
        return Result.ok(reviewTaskService.getStatus(taskId, userId));
    }

    /** 获取审查结果列表 */
    @GetMapping("/{taskId}/result")
    public Result<List<RiskResult>> result(
            @PathVariable Long taskId,
            @RequestParam(required = false) String riskLevel) {
        // 验证任务归属
        Long userId = UserContext.getUserId();
        ReviewTask task = reviewTaskService.getStatus(taskId, userId);

        // 只能查看已完成任务的结果，执行中或失败返回错误
        if (task.getStatus() == 0) {
            throw new BusinessException(400, "任务尚未开始，请稍后");
        }
        if (task.getStatus() == 1) {
            throw new BusinessException(400, "任务执行中，请稍后");
        }
        if (task.getStatus() == 3) {
            throw new BusinessException(400, "任务执行失败: " + task.getErrorMsg());
        }

        return Result.ok(riskResultService.listByTask(task.getId(), riskLevel));
    }
}
