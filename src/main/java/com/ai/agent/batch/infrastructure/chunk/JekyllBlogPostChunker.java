package com.ai.agent.batch.infrastructure.chunk;

import com.ai.agent.batch.application.dto.BlogChunk;
import com.ai.agent.batch.application.dto.H2Section;
import com.ai.agent.batch.application.port.out.BlogPostChunker;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.parser.Tag;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class JekyllBlogPostChunker implements BlogPostChunker {

    private static final int TARGET_LENGTH = 900;
    private static final int MAX_LENGTH = 1200;
    private static final int MIN_LENGTH = 150;
    private static final int OVERLAP = 120;

    public List<H2Section> chunked(String html) {
        List<H2Section> result = new ArrayList<>();

        if (html == null || html.isBlank()) {
            return result;
        }

        Document doc = Jsoup.parse(html);
        Element root = findRoot(doc);

        String currentHeading = "INTRO";
        Element buffer = new Element(Tag.valueOf("div"), "");

        for (Element child : root.children()) {
            if (isH2(child)) {
                addSectionIfPresent(result, currentHeading, buffer);

                currentHeading = normalize(child.text());
                buffer = new Element(Tag.valueOf("div"), "");
            } else {
                buffer.appendChild(child.clone());
            }
        }

        addSectionIfPresent(result, currentHeading, buffer);

        return result;
    }

    @Override
    public List<BlogChunk> sectionChunked(List<H2Section> sections) {
        List<BlogChunk> temp = new ArrayList<>();
        int chunkIndex = 0;

        for (H2Section section : sections) {
            if (section == null || isBlank(section.getContent())) {
                continue;
            }

            List<String> splitChunks = splitSection(section.getContent());

            for (String splitChunk : splitChunks) {
                String normalized = normalize(splitChunk);
                if (normalized.isBlank()) {
                    continue;
                }

                temp.add(BlogChunk.builder()
                        .chunkIndex(chunkIndex++)
                        .heading(section.getHeading())
                        .content(normalized)
                        .length(normalized.length())
                        .build());
            }
        }

        return mergeSmallChunks(temp);
    }

    private List<String> splitSection(String content) {
        List<String> result = new ArrayList<>();

        String normalized = normalize(content);
        if (normalized.isBlank()) {
            return result;
        }

        if (normalized.length() <= MAX_LENGTH) {
            result.add(normalized);
            return result;
        }

        int start = 0;
        while (start < normalized.length()) {
            int candidateEnd = Math.min(start + TARGET_LENGTH, normalized.length());

            if (candidateEnd == normalized.length()) {
                result.add(normalized.substring(start).trim());
                break;
            }

            int end = findSplitPoint(normalized, start, candidateEnd);

            if (end <= start) {
                end = Math.min(start + MAX_LENGTH, normalized.length());
            }

            if (end <= start) {
                break;
            }

            result.add(normalized.substring(start, end).trim());

            if (end >= normalized.length()) {
                break;
            }

            start = Math.max(end - OVERLAP, start + 1);
        }

        return result;
    }

    private int findSplitPoint(String text, int start, int candidateEnd) {
        int minAcceptable = Math.min(start + 300, text.length());

        for (int i = candidateEnd; i > minAcceptable; i--) {
            char ch = text.charAt(i - 1);

            if (ch == '.' || ch == '!' || ch == '?') {
                return i;
            }

            if (ch == '\n') {
                return i;
            }

            if (looksLikeKoreanSentenceEnding(text, i)) {
                return i;
            }

        }

        for (int i = candidateEnd; i > minAcceptable; i--) {
            if (Character.isWhitespace(text.charAt(i - 1))) {
                return i;
            }
        }

        return Math.min(start + MAX_LENGTH, text.length());
    }

    private boolean looksLikeKoreanSentenceEnding(String text, int index) {
        char ch = text.charAt(index - 1);

        if (ch != '다' && ch != '요') {
            return false;
        }

        if (index >= text.length()) {
            return true;
        }

        char next = text.charAt(index);
        return next == ' ' || next == '\n';
    }

    private List<BlogChunk> mergeSmallChunks(List<BlogChunk> chunks) {
        List<BlogChunk> merged = new ArrayList<>();

        for (BlogChunk current : chunks) {
            if (merged.isEmpty()) {
                merged.add(current);
                continue;
            }

            BlogChunk previous = merged.get(merged.size() - 1);

            boolean sameHeading = safeEquals(previous.getHeading(), current.getHeading());
            boolean currentTooSmall = current.getLength() < MIN_LENGTH;
            boolean canMerge = previous.getLength() + current.getLength() + 1 <= MAX_LENGTH;

            if (sameHeading && currentTooSmall && canMerge) {
                String mergedContent = previous.getContent() + "\n" + current.getContent();

                BlogChunk mergedChunk = BlogChunk.builder()
                        .chunkIndex(previous.getChunkIndex())
                        .heading(previous.getHeading())
                        .content(mergedContent)
                        .length(mergedContent.length())
                        .build();

                merged.set(merged.size() - 1, mergedChunk);
            } else {
                merged.add(current);
            }
        }

        return reindex(merged);
    }

    private List<BlogChunk> reindex(List<BlogChunk> chunks) {
        List<BlogChunk> result = new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {
            BlogChunk chunk = chunks.get(i);

            result.add(BlogChunk.builder()
                    .chunkIndex(i)
                    .heading(chunk.getHeading())
                    .content(chunk.getContent())
                    .length(chunk.getContent().length())
                    .build());
        }

        return result;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private boolean safeEquals(String a, String b) {
        if (a == null) {
            return b == null;
        }
        return a.equals(b);
    }

    private Element findRoot(Document doc) {
        Element root = doc.selectFirst("div.post-content");
        if (root != null) {
            return root;
        }

        root = doc.selectFirst("div.post");
        if (root != null) {
            return root;
        }

        return doc.body();
    }

    private boolean isH2(Element element) {
        return "h2".equalsIgnoreCase(element.tagName());
    }

    private void addSectionIfPresent(List<H2Section> result, String heading, Element buffer) {
        String content = extractContent(buffer);

        if (content.isBlank()) {
            return;
        }

        result.add(
                H2Section.builder()
                        .heading(heading)
                        .content(content)
                        .build()
        );
    }

    private String extractContent(Element buffer) {
        return normalize(buffer.text());
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace('\u00A0', ' ')
                .replaceAll("\\s+", " ")
                .trim();
    }

}