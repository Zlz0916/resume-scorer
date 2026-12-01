package com.stella.resume.llm;

/**
 * 简历评分报告。
 *
 * @param score       总分（0-100）
 * @param summary     一句话总评
 * @param dimensions  各维度得分，如 {"技术深度": 82, "项目经验": 75}
 * @param suggestions 改进建议
 */
public record ResumeReport(
        int score,
        String summary,
        java.util.Map<String, Integer> dimensions,
        java.util.List<String> suggestions
) {
}
