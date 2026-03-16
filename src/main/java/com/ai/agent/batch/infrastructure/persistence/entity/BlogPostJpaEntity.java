package com.ai.agent.batch.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Getter
@Entity
@Table(name = "blog_post")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BlogPostJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "source_path", nullable = false, unique = true, length = 500)
    private String sourcePath;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "tags_json", nullable = false, columnDefinition = "TEXT")
    private String tagsJson;

    @Column(name = "updated")
    private Instant updated;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Builder
    public BlogPostJpaEntity(String title, String description, String sourcePath, String content, String tagsJson, Instant updated, Instant createdAt, Instant updatedAt) {
        this.title = title;
        this.description = description;
        this.sourcePath = sourcePath;
        this.content = content;
        this.tagsJson = tagsJson;
        this.updated = updated;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public void update(String title, String description, String content, String tagsJson, Instant updated) {
        this.title = title;
        this.description = description;
        this.content = content;
        this.tagsJson = tagsJson;
        this.updated = updated;
        this.updatedAt = Instant.now();
    }

}
