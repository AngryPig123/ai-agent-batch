package com.ai.agent.batch.infrastructure.persistence.repository;

import com.ai.agent.batch.application.dto.VectorBlogPostSnapshot;
import com.ai.agent.batch.application.port.out.VectorDBBlogPostRepository;
import com.ai.agent.batch.infrastructure.persistence.entity.BlogPostChunkJpaEntity;
import com.ai.agent.batch.infrastructure.persistence.jpa.BlogPostChunkJpaRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import static com.ai.agent.batch.infrastructure.persistence.mapper.BlogPostChunkPersistenceMapper.toEntity;

@Slf4j
@Repository
@Transactional
@RequiredArgsConstructor
public class JpaBlogPostChunkRepository implements VectorDBBlogPostRepository {

    private final BlogPostChunkJpaRepository blogPostChunkJpaRepository;

    @Override
    public void insert(VectorBlogPostSnapshot vectorBlogPostSnapshot) {
        BlogPostChunkJpaEntity entity = toEntity(vectorBlogPostSnapshot);
        blogPostChunkJpaRepository.save(entity);
    }

}
