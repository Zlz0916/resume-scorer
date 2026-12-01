package com.stella.resume.config;

import com.stella.resume.llm.LlmClient;
import com.stella.resume.llm.MockLlmClient;
import com.stella.resume.llm.OpenAiCompatibleLlmClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** LLM 客户端装配。 */
@Configuration
public class LlmConfig {

    @Bean
    @ConditionalOnProperty(name = "llm.provider", havingValue = "mock", matchIfMissing = true)
    public LlmClient mockLlmClient() {
        return new MockLlmClient();
    }

    @Bean
    @ConditionalOnProperty(name = "llm.provider", havingValue = "openai")
    public LlmClient openAiLlmClient(LlmProperties properties) {
        return new OpenAiCompatibleLlmClient(properties);
    }
}
