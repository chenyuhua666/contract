package com.contractrisk.agent.module.risk.service;

import com.contractrisk.agent.module.risk.entity.RiskResult;

import java.util.List;

public interface RiskResultService {

    List<RiskResult> listByTask(Long taskId, String riskLevel);

    RiskResult getById(Long id);
}
