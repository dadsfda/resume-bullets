package com.example.assistant.rag;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.document.Document;

import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class VectorStoreConfig {

    private static final Logger log = LoggerFactory.getLogger(VectorStoreConfig.class);

    /**
     * 用一条特殊文本作为“初始化标记”。
     * 如果能在向量库里检索到这条标记，说明演示知识库已经导入过了，
     * 这样 Pinecone 这类持久化向量库在应用重启时就不会重复灌库。
     */
    private static final String KNOWLEDGE_BASE_MARKER = "medical-kb-init-marker-v1-20260402";

    @Autowired
    private  VectorStore vectorStore;

    @Bean
    public CommandLineRunner initializeKnowledgeBase() {
        return args -> {
            if (knowledgeBaseAlreadyInitialized(vectorStore)) {
                log.info("Knowledge base already initialized, skipping demo document import.");
                return;
            }

            /*
             * 如果当前接入的是 Pinecone，这些文档会被写入 Pinecone 索引并持久保存。
             */
            TextReader textReader = new TextReader("classpath:demo-knowledge-base.txt");
            // 把文档切分成 tokens 每块默认是800个字符
            List<Document> documents = new TokenTextSplitter().transform(textReader.read());
            documents.add(markerDocument());

            /*
             * Document 还支持 metadata。
             * 可以把业务文档改成 new Document(text, Map.of("category", "medical")) 这种形式。
             */
            vectorStore.add(documents);
            log.info("Medical knowledge base initialized with {} documents.", documents.size());
        };
    }

    private boolean knowledgeBaseAlreadyInitialized(VectorStore vectorStore) {
        /*
         * 检索初始化标记文档。
         * 这里把阈值设得比较高，是因为标记文本是唯一的固定串，
         * 理论上只有之前写入过同一条 marker 才能命中。
         */
        List<Document> matches = vectorStore.similaritySearch(
            SearchRequest.builder()
                .query(KNOWLEDGE_BASE_MARKER)
                .topK(1)
                .similarityThreshold(0.95)
                .build()
        );

        return matches != null && !matches.isEmpty();
    }

    private Document markerDocument() {
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("type", "init-marker");
        metadata.put("knowledgeBase", "medical-demo");
        metadata.put("version", "v1");
        return new Document(KNOWLEDGE_BASE_MARKER, metadata);
    }
}
