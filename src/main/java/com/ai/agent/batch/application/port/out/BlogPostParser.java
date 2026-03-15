package com.ai.agent.batch.application.port.out;

import com.ai.agent.batch.application.model.BlogPostSnapshot;

public interface BlogPostParser {
    BlogPostSnapshot extract(String blogUrl);
}

