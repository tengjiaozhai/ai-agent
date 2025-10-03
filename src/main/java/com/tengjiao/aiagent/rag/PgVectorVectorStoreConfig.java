package com.tengjiao.aiagent.rag;

import jakarta.annotation.Resource;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * pg数据库配置
 *
 * @author 沈鸣杰
 * @since 2025-10-02 22:10
 */
@Configuration
public class PgVectorVectorStoreConfig {

    @Resource
    private LoveAppDocumentLoader loveAppDocumentLoader;

//    @Bean
    public VectorStore pgVectorVectorStore(JdbcTemplate jdbcTemplate, EmbeddingModel dashscopeEmbeddingModel) {
        PgVectorStore vectorStore = PgVectorStore.builder(jdbcTemplate,dashscopeEmbeddingModel)
                .dimensions(1536)
                .distanceType(PgVectorStore.PgDistanceType.COSINE_DISTANCE)
                .indexType(PgVectorStore.PgIndexType.HNSW)
                .initializeSchema( true)
                .schemaName("public")
                .vectorTableName("vector_store")
                .maxDocumentBatchSize(1000)
                .build();
        // 加载文档
        List<Document> documents = loveAppDocumentLoader.loadDocuments();
        // 上限25个
        List<List<Document>> batches = new ArrayList<>();
        int total = documents.size();
        for (int i = 0; i < total; i += 25) {
            int end = Math.min(i + 25, total);
            batches.add(documents.subList(i, end));
        }
        for (List<Document> batch : batches) {
            vectorStore.add(batch);
        }
        return vectorStore;
    }
}
