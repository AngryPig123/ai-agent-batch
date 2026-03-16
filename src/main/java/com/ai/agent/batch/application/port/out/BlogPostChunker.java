package com.ai.agent.batch.application.port.out;

import com.ai.agent.batch.application.dto.BlogChunk;
import com.ai.agent.batch.application.dto.H2Section;

import java.util.List;

public interface BlogPostChunker {
    List<H2Section> chunked(String html);
    List<BlogChunk> sectionChunked(List<H2Section> h2Sections);
}
