package com.ai.agent.batch.application.service;

import com.ai.agent.batch.application.usecase.SyncBlogEmbeddingUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class BlogEmbeddingSyncServiceTest {

    @Autowired
    private SyncBlogEmbeddingUseCase syncBlogEmbeddingUseCase;

    @Test
    void testt() {
        syncBlogEmbeddingUseCase.syncAll();
    }

}