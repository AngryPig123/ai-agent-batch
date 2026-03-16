package com.ai.agent.batch.infrastructure.persistence.jpa;

import com.ai.agent.batch.infrastructure.persistence.entity.BlogPostChunkJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlogPostChunkJpaRepository extends JpaRepository<BlogPostChunkJpaEntity, Long> {
}
