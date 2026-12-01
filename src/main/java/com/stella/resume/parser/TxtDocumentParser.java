package com.stella.resume.parser;

import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** 纯文本解析（txt / md）。 */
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
