package com.tengjiao.aiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PdfGenerationToolTest {

    @Test
    void generatePdf() {
        PdfGenerationTool pdfGenerationTool = new PdfGenerationTool();
        String result = pdfGenerationTool.generatePdf("This is a test content for pdf generation tool\n" +
                        "ai-agent test pdf generation tool \n" +
                        "pdf generation tool test",
                "test.pdf");
        assertNotNull(result);
        System.out.println(result);
    }
}