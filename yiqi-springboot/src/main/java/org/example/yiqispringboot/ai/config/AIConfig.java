package org.example.yiqispringboot.ai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * AI 配置类
 * 配置 ChatClient 和相关 Bean
 */
@Configuration
public class AIConfig {

    /**
     * 创建 ChatClient Bean
     * ChatClient 是 Spring AI 的核心接口，用于与 AI 模型交互
     */
    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }
}
