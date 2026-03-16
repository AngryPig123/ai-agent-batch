package com.ai.agent.batch.infrastructure.persistence.mapper;

import com.ai.agent.batch.application.dto.VectorBlogPostSnapshot;
import com.ai.agent.batch.infrastructure.persistence.entity.BlogPostChunkJpaEntity;

public class BlogPostChunkPersistenceMapper {

    public static BlogPostChunkJpaEntity toEntity(VectorBlogPostSnapshot post) {
        return BlogPostChunkJpaEntity.builder()
                .blogPostId(post.getBlogPostId().getValue())
                .chunkIndex(post.getChunkIndex())
                .sectionTitle(post.getSectionTitle())
                .title(post.getTitle())
                .embedding(post.getEmbedding())
                .build();
    }

}
