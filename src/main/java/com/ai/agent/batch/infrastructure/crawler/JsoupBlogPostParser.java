package com.ai.agent.batch.infrastructure.crawler;

import com.ai.agent.batch.domain.exception.BlogPostBatchDomainException;
import com.ai.agent.batch.domain.model.BlogPost;
import com.ai.agent.batch.domain.model.BlogPostId;
import com.ai.agent.batch.application.port.out.ParserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@RequiredArgsConstructor
@Component("jsoupBlogPostParser")
public class JsoupBlogPostParser implements ParserService<BlogPost> {

    private final ObjectMapper objectMapper;
    private final JekyllSitemapClient jekyllSitemapClient;

    public List<BlogPost> extract() {
        List<BlogPost> blogPostList = new ArrayList<>();

        List<String> blogUrl = jekyllSitemapClient.extractLocs();

        blogUrl.forEach(url -> {
            Document doc = null;
            try {
                doc = Jsoup.connect(url)
                        .userAgent("Mozilla/5.0")
                        .timeout(10000)
                        .get();
            } catch (IOException e) {
                log.error("블로그 글을 가져오지 못하였습니다 URL 정보를 확인해 주세요.", e);
                throw new BlogPostBatchDomainException("블로그 글을 가져오지 못하였습니다 URL 정보를 확인해 주세요.");
            }
            blogPostList.add(extract(doc, url));
        });

        return blogPostList;
    }

    private BlogPost extract(Document doc, String sourcePath) {
        String title = extractTitle(doc);
        String description = extractDescription(doc);
        String content = extractContent(doc);
        Instant updated = extractUpdated(doc);
        List<String> tags = extractTags(doc);

        Instant now = Instant.now();

        return BlogPost.Builder.builder(now, now)
                .id(new BlogPostId(UUID.randomUUID()))
                .title(title)
                .description(description)
                .sourcePath(sourcePath)
                .content(content)
                .tagsJson(toJson(tags))
                .contentHash(sha256(content))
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

        String content = extractContent(doc);
        if (content.isBlank()) {
            return null;
        }

        return summarize(content, 200);
    }

    private String extractContent(Document doc) {
        Element contentRoot = firstNonNull(
                doc.selectFirst("article .post-content"),
                doc.selectFirst("article"),
                doc.selectFirst("main"),
                doc.body()
        );

        if (contentRoot == null) {
            return "";
        }

        // 불필요한 영역 제거
        contentRoot.select("script, style, nav, footer, .toc, .sidebar, .post-tail-wrapper").remove();

        return normalize(contentRoot.text());
    }

    private List<String> extractTags(Document doc) {
        Set<String> result = new LinkedHashSet<>();

        Elements candidates = doc.select("a[href*='/tags/'], a[href*='tags']");
        for (Element a : candidates) {
            String text = normalize(a.text());
            if (!text.isBlank()) {
                result.add(text);
            }
        }

        if (result.isEmpty()) {
            Elements links = doc.select("article a, main a");
            for (Element a : links) {
                String href = a.attr("href");
                String text = normalize(a.text());
                if (!text.isBlank() && !href.isBlank() && href.contains("/tags/")) {
                    result.add(text);
                }
            }
        }

        return new ArrayList<>(result);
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

    @SafeVarargs
    private <T> T firstNonNull(T... values) {
        if (values == null) {
            return null;
        }
        for (T value : values) {
            if (value != null) {
                return value;
            }
        }
        return null;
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