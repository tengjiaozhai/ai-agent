package com.tengjiao.aiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WebScrapingToolTest {

    @Test
    void scrapeWeb() {
        WebScrapingTool webScrapingTool = new WebScrapingTool();
        String content = webScrapingTool.scrapeWeb("https://blog.csdn.net/hedon954/article/details/106933323");
        assertNotNull(content);
        System.out.println( content);
    }
}