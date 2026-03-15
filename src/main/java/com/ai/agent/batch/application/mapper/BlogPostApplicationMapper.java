package com.ai.agent.batch.application.mapper;

import com.ai.agent.batch.application.model.BlogPostSnapshot;
import com.ai.agent.batch.domain.model.BlogPost;

import java.time.Instant;
import java.util.Objects;

public class BlogPostApplicationMapper {

    public static BlogPost snapshotToBlogPost(BlogPostSnapshot blogPostSnapshot){
        Instant now = Instant.now();
        return BlogPost.Builder.builder(now,now)
                .id(null)
                .title(blogPostSnapshot.getTitle())
                .description(blogPostSnapshot.getDescription())
                .sourcePath(blogPostSnapshot.getSourcePath())
                .content(blogPostSnapshot.getContent())
                .tagsJson(blogPostSnapshot.getTagsJson())
                .updated(Objects.isNull(blogPostSnapshot.getUpdated()) ? Instant.now() : blogPostSnapshot.getUpdated())
                .build();
    }

}
