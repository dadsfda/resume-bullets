package com.example.assistant.rag;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Author  Wyp
 * creatTime  2026-04-02-下午 5:47
 * description
 */
@SpringBootTest
class VectorStoreConfigTest {
    @Resource
    private VectorStore vectorStore;

    @Test
    void initializeKnowledgeBase() {
        List<Document> documents = vectorStore.similaritySearch(SearchRequest.builder().query("肚子疼").build());
        System.out.println(documents);
    }
}