package com.ai.agent.batch.domain.model;

import com.ai.agent.batch.common.domain.model.BaseId;

import java.util.UUID;

public class BlogPostId extends BaseId<Long> {
    public BlogPostId(Long value) {
        super(value);
    }
}
