package com.stella.resume.common;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 业务错误码。
 */
@Getter
public enum ErrorCode {

    FILE_EMPTY(40001, "文件为空", HttpStatus.BAD_REQUEST),
    FILE_TOO_LARGE(40002, "文件超过 10MB", HttpStatus.BAD_REQUEST),
    UNSUPPORTED_TYPE(40003, "只支持 PDF / DOCX / TXT", HttpStatus.BAD_REQUEST),
    PARSE_FAILED(40004, "文件解析失败", HttpStatus.BAD_REQUEST),
    TEXT_TOO_LONG(40005, "简历内容过长", HttpStatus.BAD_REQUEST),
    RESUME_NOT_FOUND(40401, "简历不存在", HttpStatus.NOT_FOUND),
    NOT_FOUND(40400, "接口不存在", HttpStatus.NOT_FOUND),
    UNSUPPORTED_MEDIA_TYPE(41501, "请使用 multipart/form-data 上传文件", HttpStatus.UNSUPPORTED_MEDIA_TYPE),
    LLM_ERROR(50201, "AI 服务暂时不可用，请稍后重试", HttpStatus.BAD_GATEWAY),
    SYSTEM_ERROR(50000, "系统繁忙，请稍后再试", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}
