package com.ai.agent.batch.application.port.out;

import com.ai.agent.batch.domain.model.BlogPost;

import java.util.List;
import java.util.Optional;

public interface BlogPostRepository {

    List<BlogPost> findAll();

    Optional<BlogPost> findBySourcePath(String sourcePath);

    BlogPost save(BlogPost blogPost);

    BlogPost update(BlogPost blogPost);

}
