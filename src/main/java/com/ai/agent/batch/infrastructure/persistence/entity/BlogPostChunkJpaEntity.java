package com.ai.agent.batch.infrastructure.persistence.entity;

import com.ai.agent.batch.infrastructure.persistence.VectorConverter;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Getter
@Table(name = "blog_post_chunk")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BlogPostChunkJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "blog_post_id", nullable = false)
    private Long blogPostId;

    @Column(name = "chunk_index", nullable = false)
    private Integer chunkIndex;

    @Column(name = "section_title")
    private String sectionTitle;

    @Column(name = "title", nullable = false)
    private String title;

    @Convert(converter = VectorConverter.class)
    @JdbcTypeCode(SqlTypes.VECTOR)
    @Column(name = "embedding", columnDefinition = "vector(768)")
    private float[] embedding;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Builder
    public BlogPostChunkJpaEntity(
            Long blogPostId,
            Integer chunkIndex,
            String sectionTitle,
            String title,
            float[] embedding
    ) {
        this.blogPostId = blogPostId;
        this.chunkIndex = chunkIndex;
        this.sectionTitle = sectionTitle;
        this.title = title;
        this.embedding = embedding;
        this.createdAt = Instant.now();
    }

}
