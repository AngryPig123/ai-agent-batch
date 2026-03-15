package com.ai.agent.batch.client.http;

import com.ai.agent.batch.infrastructure.crawler.JsoupBlogPostParser;
import com.ai.agent.batch.domain.model.BlogPost;
import com.ai.agent.batch.infrastructure.crawler.JekyllSitemapClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.util.List;

@SpringBootTest
class JekyllSitemapClientTest {

    @Autowired
    private JsoupBlogPostParser blogPostExtractor;

    @Test
    void testt() throws Exception {
        blogPostExtractor.extract().forEach(item -> System.out.println(item));
    }

}