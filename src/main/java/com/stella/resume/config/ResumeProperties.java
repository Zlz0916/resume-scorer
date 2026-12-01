package com.stella.resume.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 业务配置，对应 application.yml 里的 {@code resume.*}。
 */
@Data
@ConfigurationProperties(prefix = "resume")
public class ResumeProperties {

    /** 简历正文最大长度，防止超长文本把 prompt 撑爆 */
    private int maxTextLength = 20000;

    private Analysis analysis = new Analysis();

    @Data
    public static class Analysis {
        /** LLM 调用最多尝试几次 */
        private int maxAttempts = 3;

        /** 重试退避基数（毫秒）：第 n 次失败后等 n * backoffMs */
        private long backoffMs = 500;
    }
}
