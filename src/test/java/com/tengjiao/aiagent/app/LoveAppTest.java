package com.tengjiao.aiagent.app;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LoveAppTest {

    @Resource
    private LoveApp loveApp;

    @Test
    void testChat() {
        // 第一轮
        System.out.println("第一轮");
        String message = "我单身，想找对象";
        String chatId = UUID.randomUUID().toString();
        String result = loveApp.chat(message, chatId);
        // 第二轮
        System.out.println("第二轮");
        message = "我想让另一半（编程导航）更爱我";
        result = loveApp.chat(message, chatId);
        Assertions.assertNotNull( result);
        // 第三轮
        System.out.println("第三轮");
        message = "我的另一半叫什么来着？想一想刚刚和你说过，帮我回忆一下";
        result = loveApp.chat(message, chatId);
        Assertions.assertNotNull( result);
    }

}