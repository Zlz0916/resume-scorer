package com.stella.resume.parser;

import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * 纯文本解析（txt / md）。
 *
 * <p>注意处理 UTF-8 BOM：Windows 记事本保存的文件开头会带 {@code \uFEFF}，
 * 不处理的话会让后面的关键词匹配全部失效。
 */
@Component
public class TxtDocumentParser implements DocumentParser {

    @Override
    public String extension() {
        return "txt";
    }

    @Override
    public String parse(InputStream inputStream) throws Exception {
        String text = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        if (!text.isEmpty() && text.charAt(0) == '\uFEFF') {
            text = text.substring(1);
        }
        return text;
    }
}
