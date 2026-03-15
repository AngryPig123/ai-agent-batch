package com.ai.agent.batch.job.config;

import com.ai.agent.batch.application.service.SyncBlogCatalogUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@RequiredArgsConstructor
public class BlogCatalogSyncJobConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final SyncBlogCatalogUseCase syncBlogCatalogUseCase;

    @Bean
    public Step blogCatalogSyncStep() {
        return new StepBuilder("blogCatalogSyncStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    syncBlogCatalogUseCase.syncAll();
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }

    @Bean
    public Job blogCatalogSyncJob() {
        return new JobBuilder("blogCatalogSyncJob", jobRepository)
                .start(blogCatalogSyncStep())
                .build();
    }

}
