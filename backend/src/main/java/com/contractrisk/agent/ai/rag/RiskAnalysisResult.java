package com.contractrisk.agent.ai.rag;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * LLM输出的单条风险分析结果（对应JSON字段）
 */
@Data
public class RiskAnalysisResult {

    @JsonProperty("risk_type")
    private String riskType;

    @JsonProperty("risk_level")
    private String riskLevel;

    @JsonProperty("analysis")
    private String analysis;

    @JsonProperty("impact_on_party_a")
    private String impactOnPartyA;

    @JsonProperty("impact_on_party_b")
    private String impactOnPartyB;

    @JsonProperty("revision_suggestion")
    private String revisionSuggestion;

    @JsonProperty("replacement_text")
    private String replacementText;
}
