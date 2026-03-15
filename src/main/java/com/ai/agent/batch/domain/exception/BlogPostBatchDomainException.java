package com.ai.agent.batch.domain.exception;

import com.ai.agent.batch.common.domain.model.DomainException;

public class BlogPostBatchDomainException extends DomainException {

    public BlogPostBatchDomainException(String message) {
        super(message);
    }

    public BlogPostBatchDomainException(String message, Throwable cause) {
        super(message, cause);
    }

}
