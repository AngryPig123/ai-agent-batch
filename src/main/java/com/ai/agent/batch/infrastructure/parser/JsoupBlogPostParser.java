package com.ai.agent.batch.infrastructure.parser;

import com.ai.agent.batch.application.dto.BlogPostSnapshot;
import com.ai.agent.batch.application.port.out.BlogPostParser;
import com.ai.agent.batch.domain.exception.BlogPostBatchDomainException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Slf4j
@RequiredArgsConstructor
@Component("jsoupBlogPostParser")
public class JsoupBlogPostParser implements BlogPostParser {

    private final ObjectMapper objectMapper;

    public BlogPostSnapshot extract(String blogUrl) {

        Document doc = null;
        try {
            doc = Jsoup.connect(blogUrl)
                    .userAgent("Mozilla/5.0")
                    .timeout(10000)
                    .get();
        } catch (IOException e) {
            log.error("블로그 글을 가져오지 못하였습니다 URL 정보를 확인해 주세요.", e);
            throw new BlogPostBatchDomainException("블로그 글을 가져오지 못하였습니다 URL 정보를 확인해 주세요.");
        }

        return extract(doc, blogUrl);
    }

    public String extractHtml(Document doc) {
        Element contentRoot = doc.selectFirst("div.post.pl-1.pr-1.pl-sm-2.pr-sm-2.pl-md-4.pr-md-4");
        if (contentRoot == null) return "";
        contentRoot.select("script, style, nav, footer, .toc, .sidebar, .post-tail-wrapper").remove();
        return normalize(contentRoot.html());
    }

    private BlogPostSnapshot extract(Document doc, String sourcePath) {
        List<String> tags = extractTags(doc);
        String title = extractTitle(doc);
        String description = extractDescription(doc);
        String content = extractHtml(doc);
        Instant updated = extractUpdated(doc);

        return BlogPostSnapshot.builder()
                .title(title)
                .description(description)
                .sourcePath(sourcePath)
                .content(content)
                .tagsJson(toJson(tags))
                .updated(updated)
                .build();
    }

    private String extractTitle(Document doc) {
        return firstNonBlank(
                attrOrNull(doc.selectFirst("meta[property=og:title]"), "content"),
                attrOrNull(doc.selectFirst("meta[name=twitter:title]"), "content"),
                textOrNull(doc.selectFirst("article h1")),
                textOrNull(doc.selectFirst("main h1")),
                textOrNull(doc.selectFirst("h1")),
                normalize(doc.title())
        );
    }

    private String extractDescription(Document doc) {
        String metaDescription = firstNonBlank(
                attrOrNull(doc.selectFirst("meta[name=description]"), "content"),
                attrOrNull(doc.selectFirst("meta[property=og:description]"), "content"),
                attrOrNull(doc.selectFirst("meta[name=twitter:description]"), "content")
        );

        if (metaDescription != null && !metaDescription.isBlank()) {
            return metaDescription;
        }

        String content = extractHtml(doc);
        if (content.isBlank()) {
            return null;
        }

        return summarize(content, 200);
    }

    private List<String> extractTags(Document doc) {
        List<String> tags = doc.select("div.post-tags a.post-tag.no-text-decoration")
                .stream()
                .map(Element::text)
                .toList();
        log.info("tags = {}", tags);
        return tags;
    }

    private Instant extractUpdated(Document doc) {
        if (doc == null) {
            return null;
        }
        Element meta = doc.selectFirst("meta[name=updated]");
        if (meta == null) {
            return null;
        }
        String content = meta.attr("content");
        if (content.isBlank()) {
            return null;
        }
        content = content.trim();
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss Z", Locale.ENGLISH);
        return OffsetDateTime.parse(content, formatter).toInstant();
    }

    private String toJson(List<String> values) {
        try {
            return objectMapper.writeValueAsString(values);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("리스트를 JSON으로 변환하는 데 실패했습니다.", e);
        }
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(
                    (value == null ? "" : value).getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("contentHash 생성에 실패했습니다.", e);
        }
    }

    private String summarize(String text, int maxLength) {
        String normalized = normalize(text);
        if (normalized.isBlank()) {
            return null;
        }

        if (normalized.length() <= maxLength) {
            return normalized;
        }

        return normalized.substring(0, maxLength).trim() + "...";
    }

    private String textOrNull(Element el) {
        return el == null ? null : normalize(el.text());
    }

    private String attrOrNull(Element el, String attr) {
        if (el == null) {
            return null;
        }
        String value = normalize(el.attr(attr));
        return value.isBlank() ? null : value;
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }

    private String normalize(String s) {
        return s == null ? "" : s.replace('\u00A0', ' ').trim().replaceAll("\\s+", " ");
    }

}