package com.stella.resume.parser;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.stereotype.Component;

import java.io.InputStream;

/**
 * DOCX 解析（Apache POI）。
 *
 * <p>要点：简历里的教育经历、技能列表经常放在<b>表格</b>里，
 * 只读段落会漏掉一大半内容，所以表格也要遍历。
 */
@Component
public class DocxDocumentParser implements DocumentParser {

    @Override
    public String extension() {
        return "docx";
    }

    @Override
    public String parse(InputStream inputStream) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (XWPFDocument document = new XWPFDocument(inputStream)) {
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                String text = paragraph.getText();
                if (text != null && !text.isBlank()) {
                    sb.append(text).append('\n');
                }
            }
            for (XWPFTable table : document.getTables()) {
                for (XWPFTableRow row : table.getRows()) {
                    for (XWPFTableCell cell : row.getTableCells()) {
                        String text = cell.getText();
                        if (text != null && !text.isBlank()) {
                            sb.append(text).append('\t');
                        }
                    }
                    sb.append('\n');
                }
            }
        }
        return sb.toString();
    }
}
