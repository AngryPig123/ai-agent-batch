package com.ai.agent.batch.domain.model;

import com.ai.agent.batch.common.domain.model.BaseId;

import java.util.UUID;

public class BlogPostId extends BaseId<UUID> {
    public BlogPostId(UUID value) {
        super(value);
    }
}
