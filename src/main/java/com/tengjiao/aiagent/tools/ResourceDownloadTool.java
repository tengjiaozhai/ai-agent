package com.tengjiao.aiagent.tools;

import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.tengjiao.aiagent.constant.FileConstant;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * 资源下载工具
 *
 * @author 沈鸣杰
 * @since 2025-10-03 16:26
 */

public class ResourceDownloadTool {

    @Tool(description = "Download a resource from a given URL")
    public String downloadResource(@ToolParam(description = "URL of the resource to download") String url,
                                   @ToolParam(description = "name of file to save the download resource") String fileName) {
        try {
            String dir = FileConstant.FILE_SAVE_PATH + "/download";
            String filePath = dir + "/" + fileName;
            FileUtil.touch( filePath);
            HttpResponse response = HttpRequest.get(url)
                    .timeout(5000)  // 设置超时
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
                            "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Safari/537.36")
                    .header("Referer", "https://image.baidu.com/")  // 设置 referer，如果目标资源有防盗链要求
                    // 如有 cookie / 验证 token，可加下面一行：
                    // .header("Cookie", "name=value; name2=value2")
                    .execute();

            int status = response.getStatus();
            if (status != 200) {
                throw new IOException("Failed to download, HTTP status: " + status);
            }

            try (InputStream in = response.bodyStream()) {
                FileUtil.writeFromStream(in, filePath);
            }
            return "Resource downloaded successfully to:"+ filePath;
        } catch (Exception e) {
            return "Error downloading resource"+e.getMessage();
        }
    }
}
