package com.stella.resume.parser;

import com.stella.resume.common.BusinessException;
import com.stella.resume.common.ErrorCode;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 解析器工厂：按文件扩展名选择具体的解析实现。
 */
@Component
public class DocumentParserFactory {

    private final Map<String, DocumentParser> parsers = new HashMap<>();

    public DocumentParserFactory(List<DocumentParser> parserList) {
        for (DocumentParser parser : parserList) {
            parsers.put(parser.extension(), parser);
        }
        // Markdown 和纯文本本质一样，复用 txt 解析器
        parsers.putIfAbsent("md", parsers.get("txt"));
    }

    /**
     * @param fileName 原始文件名，用来取扩展名
     * @param bytes    文件内容
     */
    public String parse(String fileName, byte[] bytes) {
        String extension = extensionOf(fileName);
        DocumentParser parser = parsers.get(extension);
        if (parser == null) {
            throw new BusinessException(ErrorCode.UNSUPPORTED_TYPE,
                    "不支持的文件类型: " + extension + "，请上传 PDF / DOCX / TXT");
        }
        try {
            return parser.parse(new ByteArrayInputStream(bytes));
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.PARSE_FAILED, "文件解析失败: " + e.getMessage());
        }
    }

    private String extensionOf(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            throw new BusinessException(ErrorCode.UNSUPPORTED_TYPE, "文件没有扩展名");
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
