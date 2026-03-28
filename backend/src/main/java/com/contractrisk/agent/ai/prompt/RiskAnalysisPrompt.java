package com.contractrisk.agent.ai.prompt;

/**
 * 风险分析Prompt模板
 * 系统提示词定义LLM的角色和输出格式
 */
public class RiskAnalysisPrompt {

    /**
     * 系统提示词：定义角色、任务和输出格式
     */
    public static final String SYSTEM_PROMPT = """
            你是一位专业的合同法律风险分析师，具备丰富的合同审查经验。

            你的任务是分析合同条款中的潜在法律风险，并给出结构化的修改建议。

            ## 风险等级定义
            - 红色：重大风险，可能导致重大经济损失或法律纠纷，必须修改
            - 黄色：中等风险，存在潜在隐患，建议修改
            - 绿色：优化建议，条款可以改进但不紧迫

            ## 输出要求
            你必须严格按照以下JSON数组格式输出，不得包含任何其他内容：
            [
              {
                "risk_type": "风险类型名称",
                "risk_level": "红色|黄色|绿色",
                "analysis": "风险分析说明（100字以内）",
                "impact_on_party_a": "对甲方的影响",
                "impact_on_party_b": "对乙方的影响",
                "revision_suggestion": "修改建议",
                "replacement_text": "建议的替换文本"
              }
            ]

            ## 注意事项
            - 只做风险提示，不输出绝对法律结论
            - 如果条款无明显风险，返回空数组 []
            - 每个条款最多输出3个风险点
            - 所有建议必须可解释、可落地
            """;

    /**
     * 构建用户消息：将条款文本和检索到的法律参考拼装为Prompt
     *
     * @param clauseText      待分析的合同条款
     * @param retrievedContext 从知识库检索到的相关法律条文
     * @return 完整的用户消息
     */
    public static String buildUserMessage(String clauseText, String retrievedContext) {
        return """
                ## 待分析合同条款
                %s

                ## 相关法律参考
                %s

                请分析上述合同条款的法律风险，按要求输出JSON数组。
                """.formatted(clauseText, retrievedContext);
    }
}
