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
    public void chatWithVectorRag(){
        String chatId = UUID.randomUUID().toString();
        String message = "我已经结婚了，但是婚后关系不太亲密，怎么办？";
        String answer = loveApp.chatWithVectorRag(message, chatId);
        Assertions.assertNotNull(answer);

    }

    @Test
    public void doChatWithCloudRag(){
        String chatId = UUID.randomUUID().toString();
        String message = "我看上了一个女生，但是还不熟，我怎么追求她？";
        String answer = loveApp.doChatWithCloudRag(message, chatId);
        Assertions.assertNotNull(answer);

    }

}
