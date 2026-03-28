package com.contractrisk.agent.module.risk.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_risk_result")
public class RiskResult {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long taskId;

    private Long contractId;

    /** 原始条款文本 */
    private String clauseText;

    /** 风险类型，如：违约责任不明确 */
    private String riskType;

    /** 风险等级：红色 / 黄色 / 绿色 */
    private String riskLevel;

    /** 风险分析说明 */
    private String analysis;

    private String impactOnPartyA;

    private String impactOnPartyB;

    private String revisionSuggestion;

    private String replacementText;

    /** 条款位置信息（JSON），用于前端高亮 */
    private String clausePosition;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
