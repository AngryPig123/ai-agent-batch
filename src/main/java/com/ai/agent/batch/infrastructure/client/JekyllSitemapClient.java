package com.ai.agent.batch.infrastructure.client;

import com.ai.agent.batch.application.port.out.BlogSourceClient;
import com.ai.agent.batch.domain.exception.BlogPostBatchDomainException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JekyllSitemapClient implements BlogSourceClient {

    @Value("${blog.sitemap-url}")
    private String BLOG_SITEMAP_URL;

    private static final String SITEMAP_NS = "http://www.sitemaps.org/schemas/sitemap/0.9";
    private final ResourceLoader resourceLoader;

    public List<String> extractLocs() {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);

        Document document;

        try (InputStream inputStream = openInputStream(BLOG_SITEMAP_URL)) {
            DocumentBuilder builder = factory.newDocumentBuilder();
            document = builder.parse(inputStream);
        } catch (Exception e) {
            log.error("블로그 사이트맵 URL을 다시 확인해 주세요. = {}", BLOG_SITEMAP_URL);
            throw new BlogPostBatchDomainException("블로그 사이트맵 URL을 다시 확인해 주세요.");
        }


        NodeList locNodes = document.getElementsByTagNameNS(SITEMAP_NS, "loc");

        List<String> locs = new ArrayList<>();
        for (int i = 0; i < locNodes.getLength(); i++) {
            String url = locNodes.item(i).getTextContent().trim();
            if (!url.isBlank()) {
                locs.add(url);
            }
        }

        return locs;
    }

    private InputStream openInputStream(String path) throws Exception {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("crawler.sitemap-xml-path 값이 비어 있습니다.");
        }

        if (path.startsWith("http://") || path.startsWith("https://")) {
            return new URL(path).openStream();
        }

        Resource resource = resourceLoader.getResource(path);
        if (!resource.exists()) {
            throw new IllegalArgumentException("XML 리소스를 찾을 수 없습니다. path=" + path);
        }

        return resource.getInputStream();

    }

}
