package com.tengjiao.aiagent.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
 * 终端操作工具类
 *
 * @author 沈鸣杰
 * @since 2025-10-03 16:17
 */

public class TerminalOperationTool {

    @Tool(description = "Execute a command in the terminal")
    public String executeCommand(@ToolParam(description = "command to execute") String command) {
        StringBuilder output = new StringBuilder();
        try {
            Process process = Runtime.getRuntime().exec(command);
            try(BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                output.append( "Command execution failed with exit code " + exitCode);
            }
        } catch (Exception e) {
            output.append("Error executing command"+e.getMessage());
        }
        return output.toString();
    }
}
