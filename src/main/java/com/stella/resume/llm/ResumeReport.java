package com.stella.resume.llm;

/** 简历评分报告。 */
public record ResumeReport(
        int score,
        String summary,
        java.util.Map<String, Integer> dimensions,
        java.util.List<String> suggestions
) {
}
