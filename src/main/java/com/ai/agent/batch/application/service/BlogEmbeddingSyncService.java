package com.ai.agent.batch.application.service;

import com.ai.agent.batch.application.dto.BlogChunk;
import com.ai.agent.batch.application.dto.EmbeddedChunk;
import com.ai.agent.batch.application.dto.H2Section;
import com.ai.agent.batch.application.dto.VectorBlogPostSnapshot;
import com.ai.agent.batch.application.port.out.BlogPostChunker;
import com.ai.agent.batch.application.port.out.BlogPostRepository;
import com.ai.agent.batch.application.port.out.EmbeddingPort;
import com.ai.agent.batch.application.port.out.VectorDBBlogPostRepository;
import com.ai.agent.batch.application.usecase.SyncBlogEmbeddingUseCase;
import com.ai.agent.batch.domain.model.BlogPost;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Slf4j
@Service
public class BlogEmbeddingSyncService implements SyncBlogEmbeddingUseCase {

    private final EmbeddingPort embeddingPort;
    private final BlogPostChunker blogPostChunker;
    private final BlogPostRepository blogPostRepository;
    private final Executor blogEmbeddingExecutor;
    private final VectorDBBlogPostRepository vectorDBBlogPostRepository;

    public BlogEmbeddingSyncService(
            EmbeddingPort embeddingPort,
            BlogPostChunker blogPostChunker,
            BlogPostRepository blogPostRepository,
            @Qualifier("blogEmbeddingExecutor") Executor blogEmbeddingExecutor,
            @Qualifier("jpaBlogPostChunkRepository") VectorDBBlogPostRepository vectorDBBlogPostRepository
    ) {
        this.embeddingPort = embeddingPort;
        this.blogPostChunker = blogPostChunker;
        this.blogPostRepository = blogPostRepository;
        this.blogEmbeddingExecutor = blogEmbeddingExecutor;
        this.vectorDBBlogPostRepository = vectorDBBlogPostRepository;
    }

    @Override
    public void syncAll() {
        List<BlogPost> blogPosts = blogPostRepository.findAll();

        List<CompletableFuture<Void>> futures = blogPosts.stream()
                .map(post -> CompletableFuture.runAsync(() -> {
                    try {
                        processPost(post);
                    } catch (Exception e) {
                        log.error("blog embedding sync failed. postId={}, title={}", post.getId(), post.getTitle(), e);
                    }
                }, blogEmbeddingExecutor))
                .toList();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        log.info("all blog embedding sync completed. postCount={}", blogPosts.size());
    }

    private void processPost(BlogPost post) {

        List<H2Section> sections = blogPostChunker.chunked(post.getContent());
        List<BlogChunk> blogChunks = blogPostChunker.sectionChunked(sections);

        if (blogChunks.isEmpty()) {
            log.info("no chunks generated. postId={}, title={}", post.getId(), post.getTitle());
            return;
        }

        List<EmbeddedChunk> embeddedChunks = embeddedChunks(post, blogChunks);
        for (EmbeddedChunk chunk : embeddedChunks) {
            VectorBlogPostSnapshot vectorBlogPostSnapshot = VectorBlogPostSnapshot.builder()
                    .blogPostId(post.getId())
                    .chunkIndex(chunk.getChunkIndex())
                    .title(post.getTitle())
                    .sectionTitle(chunk.getHeading())
                    .embedding(toFloatArray(chunk.getEmbedding()))
                    .createAt(Instant.now())
                    .build();
            vectorDBBlogPostRepository.insert(vectorBlogPostSnapshot);
        }

    }

    private float[] toFloatArray(List<Float> values) {
        float[] result = new float[values.size()];
        for (int i = 0; i < values.size(); i++) {
            result[i] = values.get(i);
        }
        return result;
    }

    private List<EmbeddedChunk> embeddedChunks(BlogPost blogPost, List<BlogChunk> blogChunks) {
        List<EmbeddedChunk> embeddedChunks = new ArrayList<>();
        for (int i = 0; i < blogChunks.size(); i++) {
            BlogChunk chunk = blogChunks.get(i);
            List<Float> embed = embeddingPort.embed(chunk.getContent());
            embeddedChunks.add(
                    EmbeddedChunk.builder()
                            .blogPostId(blogPost.getId())
                            .chunkIndex(i)
                            .title(blogPost.getTitle())
                            .heading(chunk.getHeading())
                            .embedding(embed)
                            .build()
            );
        }
        return embeddedChunks;
    }

}
