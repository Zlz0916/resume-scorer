package com.stella.resume.model.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** 简历详情（含分析结果）。 */
public record ResumeDetailResponse(
        Long id,
        String fileName,
        String status,
        Integer score,
        String summary,
        Map<String, Integer> dimensions,
        List<String> suggestions,
        String errorMsg,
        int retryCount,
        LocalDateTime createTime
) {
}
