package com.ai.agent.batch.application.dto;

import com.ai.agent.batch.domain.model.BlogPostId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.util.List;

@Getter
@Builder
@ToString
@AllArgsConstructor
public class EmbeddedChunk {
    private BlogPostId blogPostId;
    private Integer chunkIndex;
    private String title;
    private String heading;
    private List<Float> embedding;
}
