package com.tengjiao.aiagent.tools;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.IOException;

/**
 * 网页抓取工具
 *
 * @author 沈鸣杰
 * @since 2025-10-03 16:10
 */

public class WebScrapingTool {

    @Tool(description = "Scrape and extract clean, useful content from a web page, removing noise like scripts, ads, and navigation")
    public String scrapeWeb(@ToolParam(description = "URL of the web page to scrape") String url){
        try {
            Document document = Jsoup.connect(url)
                    .timeout(5000)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Safari/537.36")
                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                    .header("Accept-Language", "zh-CN,zh;q=0.9")
                    .header("Referer", "https://www.baidu.com/")
                    .header("Connection", "keep-alive")
                    .header("Upgrade-Insecure-Requests", "1")
                    .cookie("BAIDUID_BFESS", "5C6E3895676E1A2ED19CC54488080F71:FG=1")
                    .cookie("ppfuid", "FOCoIC3q5fKa8fgJnwzbE0LGziLN3VHbX8wfShDP6RCsfXQp/69CStRUAcn/QmhIlFDxPrAc/s5tJmCocrihdwitHd04Lvs3Nfz26Zt2holplnIKVacidp8Sue4dMTyfg65BJnOFhn1HthtSiwtygiD7piS4vjG/W9dLb1VAdqMhYerfXPlOshfonGI7f0NbO0V6uxgO+hV7+7wZFfXG0GMgH/zmHNQbbBI5w4ICvExc4WCMyXvkFnyJbtHaKA6opzi818KPHfbBmJDIUqQg9rosl1yh4U6YdMRfRcMgCadOiKh0vcS6qC1mhevLkCQJMhdOrs6RztG4ASrAuQGBaIkLaYbtmaLD0vN3tdjrYkfdh9HpVY+LKIa4hoBBlNY4fPZpk1xp69li26I15Pv7Bor7CrQiJyHUJnSyxXYd2jl3kzZG0tnpdCdvqW8qFyW95vAiJxKIPZSyZqMMXpkQQFC12N7Lfv+TKXgkD0WnjOOFyKrCbg7PtEQxRyY9TJasGLuCKUuQG5fOO1qGRx/UNtG+KRXVSDNjL1lOlPJlejLE3zZ4w4G7FerfZVc94yKSNiFIE2/fD516Yy+P5A/lKXJ1VnbQxAl6nzmoXXV976l8PdPFmbnTVACpdSTTBBqTHqxQDZvyBvXMN63NjJKj5yuSi0lh17gV8Nj2QSXmMj/hsAPEOFwkjisrImPafP1MzIqeyPjdc53AdnxI0X0lOkhGzXnRrj4or60DQS7si2IzCiBnBqXGqomrvfHF+OTyqS0nsIhJLRJMX3ga1QOFGHw0ohpRnuDqsXempNXq5wuOZzyfLlun4NMusL2Vt6SDB+65I5LV04UAb9s9/6xWX0161LqasCObYYeynVpGgHBjO49qK1LHqJb2k6FRmlyM/1It+/X91BV+jdUoMGo7Z6SehLuO9GppsBiasWmm1aLzYRn2C9tjM0bYrkqseulaQm53bOx+ftXnyXkhHeSASSp+3iDt1hBmTo9JltsEyIr6cdu72/IBohb5iIJuK4OQxFEvozgHKDtTDKxnqr+9qBjv5ii+uLg9FdQTz76laHhgWa2XYnL0I/yMaYOB1fXv8cSTQyUvg5bG6rt5+COubpDRly8hJJQuMhC7lnfy1nB/byDVtojV8VzprVRC2O+E8cSTQyUvg5bG6rt5+COubomTY4K0wDrt8OFFV508V7i9BTP7hct8v25t214g385XJlf9dI0aUTGtVnNNQzVUXZbqyhFnB/aNBvyoMXs7d3ed0sIeyq9R1gs4TMyBREN1+COzqWiD/J/i86HI7d4aVw==")
                    .cookie("BDUSS","pqTGIyc35EYlZoU1dvcC15NkZrMGxFMFp6cExQVVE2azlMNnh-UldtTk8yQVZqSUFBQUFBJCQAAAAAAQAAAAEAAADOKIpVAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAE5L3mJOS95iUX")
                    .get();
            
            return extractCleanContent(document);
        } catch (IOException e) {
            return "Error scraping web page: " + e.getMessage();
        }
    }
    
    /**
     * 提取网页的核心内容，去除噪音
     */
    private String extractCleanContent(Document document) {
        StringBuilder result = new StringBuilder();
        
        // 1. 提取标题
        String title = document.title();
        if (title != null && !title.isEmpty()) {
            result.append("标题: ").append(title).append("\n\n");
        }
        
        // 2. 提取meta描述
        String description = document.select("meta[name=description]").attr("content");
        if (description != null && !description.isEmpty()) {
            result.append("描述: ").append(description).append("\n\n");
        }
        
        // 3. 移除噪音元素
        document.select("script, style, nav, header, footer, iframe, noscript").remove();
        document.select(".ad, .advertisement, .sidebar, .menu, .navigation").remove();
        document.select("[class*=comment], [class*=share], [class*=social]").remove();
        
        // 4. 提取主要内容 - 尝试多种常见的内容选择器
        String mainContent = extractMainContent(document);
        
        if (mainContent != null && !mainContent.isEmpty()) {
            result.append("正文:\n").append(mainContent);
        } else {
            // 如果没有找到主内容，使用body的文本
            String bodyText = document.body().text();
            result.append("正文:\n").append(cleanText(bodyText));
        }
        
        return result.toString();
    }
    
    /**
     * 提取主要内容区域
     */
    private String extractMainContent(Document document) {
        // 常见的内容选择器优先级列表
        String[] contentSelectors = {
            "article",
            "main",
            "[role=main]",
            ".article-content",
            ".post-content",
            ".entry-content",
            ".content",
            "#content",
            ".main-content",
            "#main-content"
        };
        
        for (String selector : contentSelectors) {
            var elements = document.select(selector);
            if (!elements.isEmpty()) {
                String text = elements.first().text();
                if (text.length() > 100) { // 确保内容足够长
                    return cleanText(text);
                }
            }
        }
        
        return null;
    }
    
    /**
     * 清理文本：去除多余空白、换行等
     */
    private String cleanText(String text) {
        if (text == null) return "";
        
        return text
            .replaceAll("\\s+", " ")  // 多个空白字符替换为单个空格
            .replaceAll("\\n+", "\n") // 多个换行替换为单个换行
            .trim();                   // 去除首尾空白
    }
}
