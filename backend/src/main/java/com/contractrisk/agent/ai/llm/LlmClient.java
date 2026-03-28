package com.contractrisk.agent.ai.llm;

import java.util.List;

/**
 * LLM客户端接口：屏蔽底层模型差异
 */
public interface LlmClient {

    /**
     * 发送对话请求，返回模型回复文本
     *
     * @param systemPrompt 系统提示词
     * @param userMessage  用户消息
     * @return 模型回复的原始文本
     */
    String chat(String systemPrompt, String userMessage);
}
