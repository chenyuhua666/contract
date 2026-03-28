package com.contractrisk.agent.ai;

import com.contractrisk.agent.ai.embedding.EmbeddingService;
import com.contractrisk.agent.ai.embedding.MockEmbeddingService;
import com.contractrisk.agent.ai.embedding.OpenAiEmbeddingService;
import com.contractrisk.agent.ai.llm.LlmClient;
import com.contractrisk.agent.ai.llm.MockLlmClient;
import com.contractrisk.agent.ai.llm.OpenAiLlmClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * AI模块Bean配置
 * 根据 ai.mode 配置项自动选择 Mock 或真实实现
 */
@Slf4j
@Configuration
public class AiConfig {

    @Value("${ai.mode:mock}")
    private String aiMode;

    @Value("${ai.openai.api-key:}")
    private String openaiApiKey;

    @Value("${ai.openai.base-url:https://api.openai.com/v1}")
    private String openaiBaseUrl;

    @Value("${ai.openai.chat-model:gpt-4o-mini}")
    private String openaiChatModel;

    @Value("${ai.openai.embedding-model:text-embedding-3-small}")
    private String openaiEmbeddingModel;

    @Value("${ai.qwen.api-key:}")
    private String qwenApiKey;

    @Value("${ai.qwen.base-url:https://dashscope.aliyuncs.com/compatible-mode/v1}")
    private String qwenBaseUrl;

    @Value("${ai.qwen.chat-model:qwen-plus}")
    private String qwenChatModel;

    @Value("${ai.qwen.embedding-model:text-embedding-v3}")
    private String qwenEmbeddingModel;

    @Value("${ai.minimax.api-key:}")
    private String minimaxApiKey;

    @Value("${ai.minimax.base-url:https://api.minimax.chat/v1}")
    private String minimaxBaseUrl;

    @Value("${ai.minimax.chat-model:MiniMax-Text-01}")
    private String minimaxChatModel;

    @Value("${ai.minimax.embedding-model:embo-01}")
    private String minimaxEmbeddingModel;

    @Bean
    public OkHttpClient okHttpClient() {
        return new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    @Bean
    public LlmClient llmClient(OkHttpClient httpClient, ObjectMapper objectMapper) {
        log.info("AI模式: {}", aiMode);
        return switch (aiMode) {
            case "openai" -> {
                log.info("使用 OpenAI LLM, model={}", openaiChatModel);
                yield new OpenAiLlmClient(httpClient, objectMapper, openaiApiKey, openaiBaseUrl, openaiChatModel);
            }
            case "qwen" -> {
                log.info("使用 通义千问 LLM, model={}", qwenChatModel);
                // 通义千问兼容OpenAI接口
                yield new OpenAiLlmClient(httpClient, objectMapper, qwenApiKey, qwenBaseUrl, qwenChatModel);
            }
            case "minimax" -> {
                log.info("使用 MiniMax LLM, model={}", minimaxChatModel);
                yield new OpenAiLlmClient(httpClient, objectMapper, minimaxApiKey, minimaxBaseUrl, minimaxChatModel);
            }
            default -> {
                log.info("使用 Mock LLM（开发模式）");
                yield new MockLlmClient(objectMapper);
            }
        };
    }

    @Bean
    public EmbeddingService embeddingService(OkHttpClient httpClient, ObjectMapper objectMapper) {
        return switch (aiMode) {
            case "openai" -> {
                log.info("使用 OpenAI Embedding, model={}", openaiEmbeddingModel);
                yield new OpenAiEmbeddingService(httpClient, objectMapper, openaiApiKey, openaiBaseUrl, openaiEmbeddingModel);
            }
            case "qwen" -> {
                log.info("使用 通义千问 Embedding, model={}", qwenEmbeddingModel);
                yield new OpenAiEmbeddingService(httpClient, objectMapper, qwenApiKey, qwenBaseUrl, qwenEmbeddingModel);
            }
            case "minimax" -> {
                log.info("使用 MiniMax Embedding, model={}", minimaxEmbeddingModel);
                yield new OpenAiEmbeddingService(httpClient, objectMapper, minimaxApiKey, minimaxBaseUrl, minimaxEmbeddingModel);
            }
            default -> {
                log.info("使用 Mock Embedding（开发模式）");
                yield new MockEmbeddingService();
            }
        };
    }
}
