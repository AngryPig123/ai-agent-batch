package com.ai.agent.batch.application.port.out;

import com.ai.agent.batch.application.dto.VectorBlogPostSnapshot;

public interface VectorDBBlogPostRepository {
    void insert(VectorBlogPostSnapshot vectorBlogPostSnapshot);
}
