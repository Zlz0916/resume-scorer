package com.stella.resume.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stella.resume.common.BusinessException;
import com.stella.resume.common.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 把大模型返回的文本解析成 {@link ResumeReport}。 */
@Component
@RequiredArgsConstructor
public class ResumeReportParser {

    private final ObjectMapper objectMapper;

    public ResumeReport parse(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new BusinessException(ErrorCode.LLM_ERROR, "AI 返回内容为空");
        }
        String json = extractJson(raw);
        try {
            JsonNode root = objectMapper.readTree(json);

            int score = root.path("score").asInt(-1);
            if (score < 0 || score > 100) {
                throw new BusinessException(ErrorCode.LLM_ERROR, "AI 返回的分数不合法: " + score);
            }

            Map<String, Integer> dimensions = new LinkedHashMap<>();
            JsonNode dimensionNode = root.path("dimensions");
            if (dimensionNode.isObject()) {
                dimensionNode.fields().forEachRemaining(entry ->
                        dimensions.put(entry.getKey(), Math.max(0, Math.min(100, entry.getValue().asInt()))));
            }

            List<String> suggestions = new ArrayList<>();
            JsonNode suggestionNode = root.path("suggestions");
            if (suggestionNode.isArray()) {
                suggestionNode.forEach(item -> suggestions.add(item.asText()));
            }

            String summary = root.path("summary").asText("");
            return new ResumeReport(score, summary, dimensions, suggestions);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.LLM_ERROR, "AI 返回的不是合法 JSON");
        }
    }

    /** 从可能夹带说明文字的返回里，抠出第一个 { 到最后一个 } 之间的内容。 */
    private String extractJson(String raw) {
        int start = raw.indexOf('{');
        int end = raw.lastIndexOf('}');
        if (start < 0 || end <= start) {
            throw new BusinessException(ErrorCode.LLM_ERROR, "AI 未返回 JSON");
        }
        return raw.substring(start, end + 1);
    }
}
