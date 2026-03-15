package com.ai.agent.batch.infrastructure.persistence.jpa;

import com.ai.agent.batch.infrastructure.persistence.entity.BlogPostJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BlogPostJpaRepository extends JpaRepository<BlogPostJpaEntity, Long> {

    Optional<BlogPostJpaEntity> findBySourcePath(String sourcePath);

}
