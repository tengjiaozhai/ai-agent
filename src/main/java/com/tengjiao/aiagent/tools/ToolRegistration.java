package com.tengjiao.aiagent.tools;

import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 工具注册
 *
 * @author 沈鸣杰
 * @since 2025-10-03 16:49
 */
@Configuration
public class ToolRegistration {

    @Value("${search.api-key}")
    private String searchApiKey;

    @Bean
    public ToolCallback[] allTools() {
        return ToolCallbacks.from(
                new WebScrapingTool(),
                new TerminalOperationTool(),
                new ResourceDownloadTool(),
                new PdfGenerationTool(),
                new FileOperationTool(),
                new WebSearchTool(searchApiKey),
                new TerminateTool()
        );
    }
}
