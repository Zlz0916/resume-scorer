package com.stella.resume.config;

import com.stella.resume.llm.LlmClient;
import com.stella.resume.llm.MockLlmClient;
import com.stella.resume.llm.OpenAiCompatibleLlmClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * LLM 客户端装配。
 *
 * <p>同一个 {@link LlmClient} 接口，两个实现，靠配置切换：
 * <pre>
 * llm.provider: mock    → 本地假实现，不联网、不花钱，开发/演示用
 * llm.provider: openai  → 真正调用大模型
 * </pre>
 *
 * <p>这是「策略模式 + 配置驱动」，好处是业务代码只依赖接口，
 * 换模型不用改一行 Service 代码。
 */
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
