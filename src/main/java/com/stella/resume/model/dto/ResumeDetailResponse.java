package com.stella.resume.model.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 简历详情（含分析结果）。
 *
 * <p>未完成分析时，score/dimensions/suggestions 为 null 或空，
 * 但接口仍然返回 200 —— 前端靠 status 判断要不要继续轮询。
 */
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
