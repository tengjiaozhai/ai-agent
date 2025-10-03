package com.tengjiao.aiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResourceDownloadToolTest {

    @Test
    void downloadResource() {
        ResourceDownloadTool resourceDownloadTool = new ResourceDownloadTool();
        String downloadResource = resourceDownloadTool.downloadResource("https://ww2.sinaimg.cn/mw690/9bca8f70gy1i06aqeb3fxj20on1hc76l.jpg", "logo.jpg");
        assertNotNull(downloadResource);
        System.out.println(downloadResource);

    }
}