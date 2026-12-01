package com.stella.resume.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * LLM 配置，对应 application.yml 里的 {@code llm.*}。
 */
@Data
@ConfigurationProperties(prefix = "llm")
public class LlmProperties {

    /** mock：本地假实现（默认，不花钱）；openai：调用 OpenAI 兼容接口 */
    private String provider = "mock";

    private String baseUrl = "https://api.deepseek.com";

    private String apiKey = "";

    private String model = "deepseek-chat";

    private int timeoutSeconds = 30;
}
