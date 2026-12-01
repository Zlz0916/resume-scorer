package com.stella.resume.parser;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.InputStream;

/**
 * PDF 解析（Apache PDFBox）。
 */
@Component
public class PdfDocumentParser implements DocumentParser {

    @Override
    public String extension() {
        return "pdf";
    }

    @Override
    public String parse(InputStream inputStream) throws Exception {
        try (PDDocument document = PDDocument.load(inputStream)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            return stripper.getText(document);
        }
    }
}
