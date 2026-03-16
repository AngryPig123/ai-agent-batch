package com.ai.agent.batch.application.port.out;

import com.ai.agent.batch.application.dto.BlogPostSnapshot;

public interface BlogPostParser {
    BlogPostSnapshot extract(String blogUrl);
}

