package com.stella.resume.parser;

import java.io.InputStream;

/** 文档解析器接口。 */
public interface DocumentParser {

    /** 支持的文件扩展名（小写，不带点） */
    String extension();

    /** 把文件流解析成纯文本 */
    String parse(InputStream inputStream) throws Exception;
}
