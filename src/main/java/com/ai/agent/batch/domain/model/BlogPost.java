package com.ai.agent.batch.domain.model;

import com.ai.agent.batch.common.domain.model.AggregateRoot;

import java.time.Instant;
import java.util.Objects;

public class BlogPost extends AggregateRoot<BlogPostId> {

    private String title;
    private String description;
    private String sourcePath;
    private String content;
    private String tagsJson;
    private Instant updated;
    private final Instant createdAt;
    private Instant updatedAt;

    public boolean needsUpdate(Instant updated) {
        return !Objects.equals(this.updated, updated);
    }

    public void updateFrom(
            String title,
            String description,
            String content,
            Instant updated,
            Instant now
    ) {
        this.title = title;
        this.description = description;
        this.content = content;
        this.updated = updated;
        this.updatedAt = now;
    }

    private BlogPost(Builder builder) {
        super.setId(builder.blogPostId);
        title = builder.title;
        description = builder.description;
        sourcePath = builder.sourcePath;
        content = builder.content;
        tagsJson = builder.tagsJson;
        updated = builder.updated;
        createdAt = builder.createdAt;
        updatedAt = builder.updatedAt;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getSourcePath() {
        return sourcePath;
    }

    public String getContent() {
        return content;
    }

    public String getTagsJson() {
        return tagsJson;
    }

    public Instant getUpdated() {
        return updated;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public static final class Builder {
        private BlogPostId blogPostId;
        private String title;
        private String description;
        private String sourcePath;
        private String content;
        private String tagsJson;
        private Instant updated;
        private final Instant createdAt;
        private final Instant updatedAt;

        private Builder(Instant createdAt, Instant updatedAt) {
            this.createdAt = createdAt;
            this.updatedAt = updatedAt;
        }

        public static Builder builder(Instant createdAt, Instant updatedAt) {
            return new Builder(createdAt, updatedAt);
        }

        public Builder id(BlogPostId val) {
            blogPostId = val;
            return this;
        }

        public Builder title(String val) {
            title = val;
            return this;
        }

        public Builder description(String val) {
            description = val;
            return this;
        }

        public Builder sourcePath(String val) {
            sourcePath = val;
            return this;
        }

        public Builder content(String val) {
            content = val;
            return this;
        }

        public Builder tagsJson(String val) {
            tagsJson = val;
            return this;
        }


        public Builder updated(Instant val) {
            updated = val;
            return this;
        }

        public BlogPost build() {
            return new BlogPost(this);
        }
    }

    @Override
    public String toString() {
        return "BlogPost{" +
                "title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", sourcePath='" + sourcePath + '\'' +
                ", content='" + content + '\'' +
                ", tagsJson='" + tagsJson + '\'' +
                ", updated=" + updated +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }

}
