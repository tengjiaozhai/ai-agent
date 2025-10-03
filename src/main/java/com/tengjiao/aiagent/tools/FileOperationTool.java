package com.tengjiao.aiagent.tools;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IORuntimeException;
import com.tengjiao.aiagent.constant.FileConstant;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * 文件操作工具类
 *
 * @author 沈鸣杰
 * @since 2025-10-03 15:42
 */

public class FileOperationTool {

    private final String FILE_DIR = FileConstant.FILE_SAVE_PATH+"/file";

    @Tool(description = "Read content from a file")
    public String readFile(@ToolParam(description = "name of file to read") String fileName) {
        String filePath = FILE_DIR + "/" + fileName;
        try {
            return FileUtil.readUtf8String(filePath);
        } catch (Exception e) {
            return "Error reading file"+e.getMessage();
        }
    }

    @Tool(description = "Write content to a file")
    public String writeFile(@ToolParam(description = "name of file to write") String fileName,
                            @ToolParam(description = "content to write") String content){
        String filePath = FILE_DIR + "/" + fileName;
        try {
            FileUtil.touch(filePath);
            FileUtil.writeUtf8String(content, filePath);
            return "File written successfully";
        } catch (Exception e) {
            return "Error writing file"+e.getMessage();
        }
    }
}
