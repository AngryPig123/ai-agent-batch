package com.ai.agent.batch.domain.model;

import com.ai.agent.batch.common.domain.model.BaseEntity;

import java.time.Instant;
import java.util.List;

public class BlogPostChunk extends BaseEntity<BlogPostChunkId> {

    private BlogPostId blogPostId;
    private int chunkIndex;
    private String sectionTitle;
    private String chunkContent;
    private String sourcePath;
    private String title;
    private List<Double> embedding;
    private Instant createdAt;

    private BlogPostChunk(Builder builder) {
        super.setId(builder.blogPostChunkId);
        blogPostId = builder.blogPostId;
        chunkIndex = builder.chunkIndex;
        sectionTitle = builder.sectionTitle;
        chunkContent = builder.chunkContent;
        sourcePath = builder.sourcePath;
        title = builder.title;
        embedding = builder.embedding;
        createdAt = builder.createdAt;
    }


    public static final class Builder {
        private BlogPostChunkId blogPostChunkId;
        private BlogPostId blogPostId;
        private int chunkIndex;
        private String sectionTitle;
        private String chunkContent;
        private String sourcePath;
        private String title;
        private List<Double> embedding;
        private Instant createdAt;

        private Builder() {
        }

        public static Builder builder() {
            return new Builder();
        }

        public Builder id(BlogPostChunkId val) {
            blogPostChunkId = val;
            return this;
        }

        public Builder blogPostId(BlogPostId val) {
            blogPostId = val;
            return this;
        }

        public Builder chunkIndex(int val) {
            chunkIndex = val;
            return this;
        }

        public Builder sectionTitle(String val) {
            sectionTitle = val;
            return this;
        }

        public Builder chunkContent(String val) {
            chunkContent = val;
            return this;
        }

        public Builder sourcePath(String val) {
            sourcePath = val;
            return this;
        }

        public Builder title(String val) {
            title = val;
            return this;
        }

        public Builder embedding(List<Double> val) {
            embedding = val;
            return this;
        }

        public Builder createdAt(Instant val) {
            createdAt = val;
            return this;
        }

        public BlogPostChunk build() {
            return new BlogPostChunk(this);
        }

    }

    public BlogPostId getBlogPostId() {
        return blogPostId;
    }

    public int getChunkIndex() {
        return chunkIndex;
    }

    public String getSectionTitle() {
        return sectionTitle;
    }

    public String getChunkContent() {
        return chunkContent;
    }

    public String getSourcePath() {
        return sourcePath;
    }

    public String getTitle() {
        return title;
    }

    public List<Double> getEmbedding() {
        return embedding;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

}
