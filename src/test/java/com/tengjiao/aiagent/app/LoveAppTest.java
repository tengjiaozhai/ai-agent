package com.tengjiao.aiagent.app;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

@SpringBootTest
class LoveAppTest {

    @Resource
    private LoveApp loveApp;

    @Test
    public void chatWithVectorRag() {
        String chatId = UUID.randomUUID().toString();
        String message = "我已经结婚了，但是婚后关系不太亲密，怎么办？";
        String answer = loveApp.chatWithVectorRag(message, chatId);
        Assertions.assertNotNull(answer);
    }

    @Test
    void testChat() {
        String chatId = UUID.randomUUID().toString();
        // 第一轮
        System.out.println("第一轮");
        String message = "我单身，想找对象";
        String result = loveApp.chat(message, chatId);
        // 第二轮
        System.out.println("第二轮");
        message = "我想让另一半（编程导航）更爱我";
        result = loveApp.chat(message, chatId);
        Assertions.assertNotNull(result);
        // 第三轮
        System.out.println("第三轮");
        message = "我的另一半叫什么来着？想一想刚刚和你说过，帮我回忆一下";
        result = loveApp.chat(message, chatId);
        Assertions.assertNotNull(result);
    }

    @Test
    public void doChatWithCloudRag() {
        String chatId = UUID.randomUUID().toString();
        String message = "我看上了一个女生，但是还不熟，我怎么追求她？";
        String answer = loveApp.doChatWithCloudRag(message, chatId);
        Assertions.assertNotNull(answer);

    }

}
