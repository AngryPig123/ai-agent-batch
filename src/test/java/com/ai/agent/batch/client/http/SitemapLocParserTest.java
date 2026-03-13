package com.ai.agent.batch.client.http;

import com.ai.agent.batch.client.extractor.BlogPostExtractor;
import com.ai.agent.batch.domain.entity.BlogPost;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.util.List;

@SpringBootTest
class SitemapLocParserTest {

    @Autowired
    private SitemapLocParser sitemapLocParser;

    @Autowired
    private BlogPostExtractor blogPostExtractor;

    @Test
    void testt() throws Exception {
        List<String> strings = sitemapLocParser.extractLocs();
        strings.forEach(item -> {
            try {
                BlogPost extract = blogPostExtractor.extract(item);
                System.out.println(extract);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

}