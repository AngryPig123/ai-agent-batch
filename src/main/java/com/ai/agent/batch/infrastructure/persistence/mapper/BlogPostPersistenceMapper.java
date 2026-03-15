package com.ai.agent.batch.infrastructure.persistence.mapper;

import com.ai.agent.batch.domain.model.BlogPost;
import com.ai.agent.batch.domain.model.BlogPostId;
import com.ai.agent.batch.infrastructure.persistence.entity.BlogPostJpaEntity;

import java.time.Instant;

public class BlogPostPersistenceMapper {

    public static BlogPost toEntity(BlogPostJpaEntity jpaEntity){
        Instant now = Instant.now();
        return BlogPost.Builder.builder(now, now)
                .id(new BlogPostId(jpaEntity.getId()))
                .title(jpaEntity.getTitle())
                .description(jpaEntity.getDescription())
                .sourcePath(jpaEntity.getSourcePath())
                .content(jpaEntity.getContent())
                .tagsJson(jpaEntity.getTagsJson())
                .updated(jpaEntity.getUpdated())
                .build();
    }

    public static BlogPostJpaEntity toJpaEntity(BlogPost blogPost){
        return BlogPostJpaEntity.builder()
                .title(blogPost.getTitle())
                .description(blogPost.getDescription())
                .sourcePath(blogPost.getSourcePath())
                .content(blogPost.getContent())
                .tagsJson(blogPost.getTagsJson())
                .updated(blogPost.getUpdated())
                .createdAt(blogPost.getCreatedAt())
                .updatedAt(blogPost.getUpdatedAt())
                .build();
    }

}
