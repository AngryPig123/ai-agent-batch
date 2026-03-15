package com.ai.agent.batch.application.service;

import com.ai.agent.batch.application.port.out.BlogPostRepository;
import com.ai.agent.batch.domain.model.BlogPost;
import com.ai.agent.batch.application.port.out.ParserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;

import java.time.Clock;
import java.util.List;

@Slf4j
public class BlogCatalogSyncService implements SyncBlogCatalogUseCase {

    private final BlogPostRepository blogPostRepository;
    private final ParserService<BlogPost> parserService;
    private final Clock clock;

    public BlogCatalogSyncService(
            BlogPostRepository blogPostRepository,
            @Qualifier("jsoupBlogPostParser") ParserService<BlogPost> parserService,
            Clock clock
    ) {
        this.blogPostRepository = blogPostRepository;
        this.parserService = parserService;
        this.clock = clock;
    }

    @Override
    public void syncAll() {

        List<BlogPost> extract = parserService.extract();
        blogPostRepository.saveAll(extract);

    }

}
