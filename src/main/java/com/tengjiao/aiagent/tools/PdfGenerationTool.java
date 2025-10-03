package com.tengjiao.aiagent.tools;

import cn.hutool.core.io.FileUtil;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.tengjiao.aiagent.constant.FileConstant;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.IOException;

/**
 * pdf生成工具
 *
 * @author 沈鸣杰
 * @since 2025-10-03 16:43
 */

public class PdfGenerationTool {

    @Tool(description = "Generate a PDF file with given content")
    public String generatePdf(@ToolParam(description = "content to be include in the PDF") String content,
                              @ToolParam(description = "name of file to save the generated PDF") String fileName) {
        // 使用pdf生成工具库进行pdf生成
        // 返回生成的pdf文件路径
        String dir = FileConstant.FILE_SAVE_PATH + "/pdf";
        String filePath = dir + "/" + fileName;
        try {
            FileUtil.touch(filePath);
            PdfWriter pdfWriter = new PdfWriter(filePath);
            PdfDocument pdfDocument = new PdfDocument(pdfWriter);
            Document document = new Document(pdfDocument);
            PdfFont pdfFont = PdfFontFactory.createFont("STSong-Light", "UniGB-UCS2-H");
            document.setFont(pdfFont);
            Paragraph paragraph = new Paragraph(content);
            document.add(paragraph);
            document.close();
            return "PDF generated successfully to:"+ filePath;
        } catch (Exception e) {
            return "Error generating PDF"+e.getMessage();
        }

    }
}
