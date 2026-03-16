package com.ai.agent.batch.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class BlogChunk {
    private final int chunkIndex;
    private final String heading;
    private final String content;
    private final int length;
}
