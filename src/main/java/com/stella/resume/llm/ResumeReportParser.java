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

/**
 * 把大模型返回的文本解析成 {@link ResumeReport}。
 *
 * <p>为什么需要单独一层？因为大模型的输出<b>不可信</b>：
 * <ul>
 *   <li>可能带 markdown 代码块 ```` ```json ````；</li>
 *   <li>可能在 JSON 前面加一句"好的，以下是分析结果："；</li>
 *   <li>可能字段名对、但类型不对（score 写成字符串）。</li>
 * </ul>
 * 所以这里做三件事：截取 JSON 片段 → 宽松解析 → 字段缺失时给默认值。
 * 解析失败就抛业务异常，交给上层重试。
 */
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

    /**
     * 从可能夹带说明文字的返回里，抠出第一个 { 到最后一个 } 之间的内容。
     */
    private String extractJson(String raw) {
        int start = raw.indexOf('{');
        int end = raw.lastIndexOf('}');
        if (start < 0 || end <= start) {
            throw new BusinessException(ErrorCode.LLM_ERROR, "AI 未返回 JSON");
        }
        return raw.substring(start, end + 1);
    }
}
