package com.contractrisk.agent.module.risk.controller;

import com.contractrisk.agent.common.exception.BusinessException;
import com.contractrisk.agent.common.result.Result;
import com.contractrisk.agent.common.util.UserContext;
import com.contractrisk.agent.module.review.entity.ReviewTask;
import com.contractrisk.agent.module.review.mapper.ReviewTaskMapper;
import com.contractrisk.agent.module.risk.entity.RiskResult;
import com.contractrisk.agent.module.risk.service.RiskResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/risk")
@RequiredArgsConstructor
public class RiskResultController {

    private final RiskResultService riskResultService;
    private final ReviewTaskMapper reviewTaskMapper;

    @GetMapping("/{id}")
    public Result<RiskResult> detail(@PathVariable Long id) {
        // Bug 4: 验证风险记录归属，防止越权读取
        Long userId = UserContext.getUserId();
        RiskResult riskResult = riskResultService.getById(id);

        // 通过taskId查找任务，验证用户归属
        ReviewTask task = reviewTaskMapper.selectById(riskResult.getTaskId());
        if (task == null || !task.getUserId().equals(userId)) {
            throw new BusinessException(404, "风险记录不存在");
        }

        return Result.ok(riskResult);
    }
}
