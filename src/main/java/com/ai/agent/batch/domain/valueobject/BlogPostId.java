package com.ai.agent.batch.domain.valueobject;

import com.ai.agent.batch.domain.common.valueobject.BaseId;

import java.util.UUID;

public class BlogPostId extends BaseId<UUID> {
    public BlogPostId(UUID value) {
        super(value);
    }
}
