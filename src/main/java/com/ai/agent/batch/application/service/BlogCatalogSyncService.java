package com.ai.agent.batch.application.service;

import com.ai.agent.batch.application.dto.BlogPostSnapshot;
import com.ai.agent.batch.application.port.out.BlogPostParser;
import com.ai.agent.batch.application.port.out.BlogPostRepository;
import com.ai.agent.batch.application.port.out.BlogSourceClient;
import com.ai.agent.batch.application.usecase.SyncBlogCatalogUseCase;
import com.ai.agent.batch.domain.model.BlogPost;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

import static com.ai.agent.batch.application.mapper.BlogPostApplicationMapper.snapshotToBlogPost;

@Slf4j
@Service
@RequiredArgsConstructor
public class BlogCatalogSyncService implements SyncBlogCatalogUseCase {

    private final BlogPostRepository blogPostRepository;
    private final BlogSourceClient blogSourceClient;
    private final BlogPostParser blogPostParser;

    @Override
    public void syncAll() {

        List<String> blogUrls = blogSourceClient.extractLocs();

        for (String blogUrl : blogUrls) {
            BlogPostSnapshot snapshot = blogPostParser.extract(blogUrl);
            blogPostRepository.findBySourcePath(snapshot.getSourcePath())
                    .ifPresentOrElse(
                            existing -> updateIfNeeded(existing, snapshot),
                            () -> saveNew(snapshot)
                    );
        }

    }

    private void saveNew(BlogPostSnapshot snapshot) {
        BlogPost newPost = snapshotToBlogPost(snapshot);
        log.info("newPost = {}",newPost);
        blogPostRepository.save(newPost);
    }

    private void updateIfNeeded(BlogPost existing, BlogPostSnapshot snapshot) {
        if (!existing.needsUpdate(snapshot.getUpdated())) {
            return;
        }
        existing.updateFrom(
                snapshot.getTitle(),
                snapshot.getDescription(),
                snapshot.getContent(),
                Objects.isNull(snapshot.getUpdated()) ? null : snapshot.getUpdated(),
                Instant.now()
        );
        blogPostRepository.update(existing);
    }

}
