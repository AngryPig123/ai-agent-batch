package com.ai.agent.batch.client.http;

import com.ai.agent.batch.application.service.BlogCatalogSyncService;
import com.ai.agent.batch.infrastructure.parser.JsoupBlogPostParser;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;

@SpringBootTest
@Transactional
@Rollback(value = false)
class JekyllSitemapClientTest {

    @Autowired
    private BlogCatalogSyncService blogCatalogSyncService;

    @Test
    void testt() throws Exception {
        blogCatalogSyncService.syncAll();
    }

}