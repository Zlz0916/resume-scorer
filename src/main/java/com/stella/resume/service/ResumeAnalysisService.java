package com.stella.resume.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stella.resume.config.ResumeProperties;
import com.stella.resume.llm.LlmClient;
import com.stella.resume.llm.LlmPromptBuilder;
import com.stella.resume.llm.ResumeReport;
import com.stella.resume.llm.ResumeReportParser;
import com.stella.resume.mapper.ResumeMapper;
import com.stella.resume.model.AnalysisStatus;
import com.stella.resume.model.entity.ResumeEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 异步分析：调 LLM → 解析 → 落库，失败自动重试。
 *
 * <p><b>为什么单独抽一个 Service？</b>
 * {@code @Async} 靠 Spring 代理生效，同一个类里自己调自己（this.analyzeAsync）
 * 是不走代理的，等于白加注解。放到另一个 Bean 里由外部调用，才是异步的。
 * 这是 {@code @Async} 最经典的坑。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeAnalysisService {

    private final ResumeMapper resumeMapper;
    private final LlmClient llmClient;
    private final ResumeReportParser reportParser;
    private final ResumeProperties properties;
    private final ObjectMapper objectMapper;

    @Async("resumeAnalysisExecutor")
    public void analyzeAsync(Long resumeId) {
        ResumeEntity entity = resumeMapper.selectById(resumeId);
        if (entity == null) {
            log.warn("简历不存在，跳过分析 id={}", resumeId);
            return;
        }

        updateStatus(entity, AnalysisStatus.ANALYZING);
        log.info("开始分析 id={} provider={}", resumeId, llmClient.providerName());

        int maxAttempts = properties.getAnalysis().getMaxAttempts();
        long backoff = properties.getAnalysis().getBackoffMs();

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                String raw = llmClient.complete(
                        LlmPromptBuilder.SYSTEM_PROMPT,
                        LlmPromptBuilder.buildUserPrompt(entity.getContentText()));
                ResumeReport report = reportParser.parse(raw);

                entity.setScore(report.score());
                entity.setSummary(truncate(report.summary(), 900));
                entity.setDimensionsJson(objectMapper.writeValueAsString(report.dimensions()));
                entity.setSuggestionsJson(objectMapper.writeValueAsString(report.suggestions()));
                entity.setErrorMsg(null);
                entity.setRetryCount(attempt - 1);
                updateStatus(entity, AnalysisStatus.SUCCESS);

                log.info("分析完成 id={} score={} 用时尝试 {} 次", resumeId, report.score(), attempt);
                return;
            } catch (Exception e) {
                log.warn("第 {}/{} 次分析失败 id={} 原因={}", attempt, maxAttempts, resumeId, e.getMessage());
                entity.setRetryCount(attempt);
                entity.setUpdateTime(LocalDateTime.now());

                if (attempt >= maxAttempts) {
                    entity.setErrorMsg(truncate(e.getMessage(), 900));
                    updateStatus(entity, AnalysisStatus.FAILED);
                    return;
                }
                // 退避：第 1 次失败等 1*backoff，第 2 次等 2*backoff
                sleep(backoff * attempt);
            }
        }
    }

    private void updateStatus(ResumeEntity entity, AnalysisStatus status) {
        entity.setStatus(status.name());
        entity.setUpdateTime(LocalDateTime.now());
        resumeMapper.updateById(entity);
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
