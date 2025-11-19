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
 * 绩效KPi档案知识库
 *
 * @author tengjiao
 * @since 2025-11-19 10:31
 */
@Configuration
@Slf4j
public class KpiRagCloudAdvisorConfig {

    @Value("${spring.ai.dashscope.api-key}")
    private String dashscopeApiKey;

    @Bean
    public Advisor kpiRagCloudAdvisor() {
        DashScopeApi dashScopeApi = DashScopeApi.builder()
            .apiKey(dashscopeApiKey)
            .build();
        final String KNOWLEDGE_INDEX = "绩效kpi档案数据";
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
