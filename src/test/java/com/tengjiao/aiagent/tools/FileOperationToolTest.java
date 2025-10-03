package com.tengjiao.aiagent.tools;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FileOperationToolTest {

    @Test
    void readFile() {
        FileOperationTool fileOperationTool = new FileOperationTool();
        String fileName = "test.txt";
        String content = fileOperationTool.readFile(fileName);
        Assertions.assertNotNull(content);
        System.out.println(content);
    }

    @Test
    void writeFile() {
        FileOperationTool fileOperationTool = new FileOperationTool();
        String fileName = "test.txt";
        String content = "Hello, World! \n ai-agent test writeFile tool";
        String result = fileOperationTool.writeFile(fileName, content);
        Assertions.assertNotNull(result);
        System.out.println(result);
    }
}