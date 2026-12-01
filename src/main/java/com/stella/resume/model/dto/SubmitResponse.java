package com.stella.resume.model.dto;

/** 上传后的即时响应。 */
public record SubmitResponse(
        Long id,
        String status,
        String fileName
) {
}
