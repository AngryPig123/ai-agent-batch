package com.ai.agent.batch.application;

import java.time.Instant;
import java.util.List;

public record BlogPostSnapshot(
        String title,
        String description,
        String sourcePath,
        String content,
        List<String> tags,
        String contentHash,
        Instant sourceUpdated
) {
}
