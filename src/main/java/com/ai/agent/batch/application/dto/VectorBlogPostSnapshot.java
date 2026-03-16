package com.ai.agent.batch.application.dto;

import com.ai.agent.batch.domain.model.BlogPostId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
@AllArgsConstructor
public class VectorBlogPostSnapshot {

    private BlogPostId blogPostId;
    private int chunkIndex;
    private String title;
    private String sectionTitle;
    private float[] embedding;
    private Instant createAt;

}
