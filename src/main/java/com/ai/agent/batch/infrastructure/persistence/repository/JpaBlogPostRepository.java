package com.ai.agent.batch.infrastructure.persistence.repository;

import com.ai.agent.batch.application.port.out.BlogPostRepository;
import com.ai.agent.batch.domain.exception.BlogPostBatchDomainException;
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
    public List<BlogPost> findAll() {
        return blogPostJpaRepository.findAll().stream()
                .map(BlogPostPersistenceMapper::toEntity)
                .toList();
    }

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

    @Override
    public BlogPost update(BlogPost blogPost) {
        String sourcePath = blogPost.getSourcePath();
        Optional<BlogPostJpaEntity> blogPostJpaOptionalEntity = blogPostJpaRepository.findBySourcePath(sourcePath);
        if (blogPostJpaOptionalEntity.isEmpty()) {
            throw new BlogPostBatchDomainException("업데이트 할 대상이 없습니다.");
        }
        BlogPostJpaEntity blogPostJpaEntity = blogPostJpaOptionalEntity.get();
        blogPostJpaEntity.update(
                blogPost.getTitle(),
                blogPost.getDescription(),
                blogPost.getContent(),
                blogPost.getTagsJson(),
                blogPost.getUpdated()
        );
        BlogPostJpaEntity saveEntity = blogPostJpaRepository.save(blogPostJpaEntity);
        return toEntity(saveEntity);
    }

}
