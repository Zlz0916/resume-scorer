package com.stella.resume.model.dto;

/**
 * 上传后的即时响应。
 *
 * <p>注意它**不含分数**：上传接口必须立刻返回，评分是异步做的。
 *
 * @param id       简历 id，前端拿它轮询
 * @param status   当前状态，正常是 PENDING
 * @param fileName 原始文件名
 */
public record SubmitResponse(
        Long id,
        String status,
        String fileName
) {
}
