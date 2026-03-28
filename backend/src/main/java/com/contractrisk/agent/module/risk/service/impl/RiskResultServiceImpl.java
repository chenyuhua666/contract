package com.contractrisk.agent.module.risk.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.contractrisk.agent.common.exception.BusinessException;
import com.contractrisk.agent.module.risk.entity.RiskResult;
import com.contractrisk.agent.module.risk.mapper.RiskResultMapper;
import com.contractrisk.agent.module.risk.service.RiskResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RiskResultServiceImpl implements RiskResultService {

    private final RiskResultMapper riskResultMapper;

    @Override
    public List<RiskResult> listByTask(Long taskId, String riskLevel) {
        LambdaQueryWrapper<RiskResult> wrapper = new LambdaQueryWrapper<RiskResult>()
                .eq(RiskResult::getTaskId, taskId)
                .orderByAsc(RiskResult::getId);

        if (StringUtils.hasText(riskLevel)) {
            wrapper.eq(RiskResult::getRiskLevel, riskLevel);
        }
        return riskResultMapper.selectList(wrapper);
    }

    @Override
    public RiskResult getById(Long id) {
        RiskResult result = riskResultMapper.selectById(id);
        if (result == null) {
            throw new BusinessException(404, "风险记录不存在");
        }
        return result;
    }
}
