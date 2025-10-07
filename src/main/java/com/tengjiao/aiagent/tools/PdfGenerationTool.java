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
import java.net.URL;
import java.util.Objects;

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
            // 假设你把字体文件放在 resources/fonts/ 目录下，打包后能通过这个路径读取
            // 例如：resources/fonts/SourceHanSansCN-Regular.otf
            String resourcePath = "font/SourceHanSansSC-Regular.otf";

// 取得 URL
            URL url = getClass().getClassLoader().getResource(resourcePath);
            if (url == null) {
                return "not found font file path for generate pdf";
            }
            String fontPath = url.getPath();  // 可能是文件系统路径或 jar 内部路径String fontPath = Objects.requireNonNull(this.getClass().getResource("/fonts/SourceHanSansCN-Regular.otf")).getPath();
            // 或者如果在 classpath 下，可以用 this.getClass().getResource(...) 来定位

            // 使用 itext 的 FontProgramFactory 与 PdfFontFactory 来加载字体
            com.itextpdf.io.font.FontProgram fontProgram =
                    com.itextpdf.io.font.FontProgramFactory.createFont(fontPath);
            // 用 Unicode 编码（Identity-H）以支持中文字符
            PdfFont pdfFont = PdfFontFactory.createFont(fontProgram,
                    com.itextpdf.io.font.PdfEncodings.IDENTITY_H);

            // 设置默认字体
            document.setFont(pdfFont);

            // 添加段落（包含中文内容）
            Paragraph paragraph = new Paragraph(content);
            document.add(paragraph);

            document.close();
            return "PDF generated successfully to: " + filePath;
        } catch (Exception e) {
            return "Error generating PDF"+e.getMessage();
        }

    }
}
