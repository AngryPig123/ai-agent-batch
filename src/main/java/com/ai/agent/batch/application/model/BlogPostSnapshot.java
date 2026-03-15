package com.ai.agent.batch.application.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
@AllArgsConstructor
public class BlogPostSnapshot {

    private String title;
    private String description;
    private String sourcePath;
    private String content;
    private String tagsJson;
    private String contentHash;
    private Instant updated;

}
