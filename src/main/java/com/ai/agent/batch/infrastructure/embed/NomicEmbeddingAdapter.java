package com.ai.agent.batch.infrastructure.embed;

import com.ai.agent.batch.application.port.out.EmbeddingPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Slf4j
@Service
public class NomicEmbeddingAdapter implements EmbeddingPort {

    private final RestClient restClient;
    private final String model;
    private final String KEEP_ALIVE = "5m";

    @Autowired
    public NomicEmbeddingAdapter(
            @Value("${ollama.base-url:http://localhost:11434}") String baseUrl,
            @Value("${ollama.embedding-model:nomic-embed-text-v2-moe:latest}") String model
    ) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
        this.model = model;
    }

    @Override
    public List<Float> embed(String text) {
        OllamaEmbedRequest request = new OllamaEmbedRequest(
                model,
                text,
                true,
                null,
                KEEP_ALIVE
        );
        OllamaEmbedResponse response = restClient.post()
                .uri("/api/embed")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(OllamaEmbedResponse.class);
        if (response == null || response.embeddings() == null || response.embeddings().isEmpty()) {
            throw new IllegalStateException("Ollama embedding response is empty");
        }
        return response.embeddings().get(0);
    }

    public record OllamaEmbedRequest(
            String model,
            String input,
            Boolean truncate,
            Integer dimensions,
            String keep_alive
    ) {
    }

    public record OllamaEmbedResponse(
            String model,
            List<List<Float>> embeddings,
            Long total_duration,
            Long load_duration,
            Integer prompt_eval_count
    ) {
    }

}
