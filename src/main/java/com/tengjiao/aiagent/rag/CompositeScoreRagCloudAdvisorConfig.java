package com.tengjiao.aiagent.rag;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.rag.DashScopeDocumentRetriever;
import com.alibaba.cloud.ai.dashscope.rag.DashScopeDocumentRetrieverOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 绩效综合得分档案知识库
 *
 * @author tengjiao
 * @since 2025-11-19 10:31
 */
@Configuration
@Slf4j
public class CompositeScoreRagCloudAdvisorConfig {

    @Value("${spring.ai.dashscope.api-key}")
    private String dashscopeApiKey;

    @Bean
    public Advisor compositeScoreRagCloudAdvisor() {
        DashScopeApi dashScopeApi = DashScopeApi.builder()
            .apiKey(dashscopeApiKey)
            .build();
        final String KNOWLEDGE_INDEX = "绩效综合得分数据档案";
        DashScopeDocumentRetriever dashScopeDocumentRetriever = new DashScopeDocumentRetriever(dashScopeApi,
            DashScopeDocumentRetrieverOptions.builder()
                .withIndexName(KNOWLEDGE_INDEX)
                .build()
        );
        return RetrievalAugmentationAdvisor.builder()
            .documentRetriever(dashScopeDocumentRetriever)
            .build();
    }
}
