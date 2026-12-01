package com.stella.resume.model.dto;

import java.time.LocalDateTime;

/**
 * 简历列表项（不含正文，避免列表接口返回大量文本）。
 */
public record ResumeListItem(
        Long id,
        String fileName,
        String status,
        Integer score,
        LocalDateTime createTime
) {
}
