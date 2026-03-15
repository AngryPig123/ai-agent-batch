package com.ai.agent.batch.infrastructure.persistence.repository;

import com.ai.agent.batch.application.port.out.BlogPostRepository;
import com.ai.agent.batch.domain.model.BlogPost;
import com.ai.agent.batch.infrastructure.persistence.entity.BlogPostJpaEntity;
import com.ai.agent.batch.infrastructure.persistence.jpa.BlogPostJpaRepository;
import com.ai.agent.batch.infrastructure.persistence.mapper.BlogPostPersistenceMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import static com.ai.agent.batch.infrastructure.persistence.mapper.BlogPostPersistenceMapper.toEntity;
import static com.ai.agent.batch.infrastructure.persistence.mapper.BlogPostPersistenceMapper.toJpaEntity;

@Slf4j
@Repository
@Transactional
@RequiredArgsConstructor
public class JpaBlogPostRepository implements BlogPostRepository {

    private final BlogPostJpaRepository blogPostJpaRepository;

    @Override
    public Optional<BlogPost> findBySourcePath(String sourcePath) {
        Optional<BlogPostJpaEntity> blogPostJpaEntity = blogPostJpaRepository.findBySourcePath(sourcePath);
        return blogPostJpaEntity.map(BlogPostPersistenceMapper::toEntity);
    }

    @Override
    public BlogPost save(BlogPost blogPost) {
        BlogPostJpaEntity save = blogPostJpaRepository.save(toJpaEntity(blogPost));
        return toEntity(save);
    }

}
