package com.bank.creditrisk.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class OllamaTestController {

    private final ChatClient chatClient;
    private final EmbeddingModel embeddingModel;

    /**
     * Test du chat avec Ollama
     * GET http://localhost:8080/api/test/chat?message=Bonjour
     */
    @GetMapping("/chat")
    public ChatTestResponse testChat(@RequestParam(defaultValue = "Bonjour") String message) {
        String response = chatClient.prompt()
                .user(message)
                .call()
                .content();

        return new ChatTestResponse(message, response);
    }

    /**
     * Test des embeddings
     * GET http://localhost:8080/api/test/embedding?text=Test
     */
    @GetMapping("/embedding")
    public EmbeddingTestResponse testEmbedding(
            @RequestParam(defaultValue = "Test d'embedding") String text) {

        float[] embedding = embeddingModel.embed(text);

        List<Float> preview = new ArrayList<>();
        int previewSize = Math.min(5, embedding.length);
        for (int i = 0; i < previewSize; i++) {
            preview.add(embedding[i]);
        }

        return new EmbeddingTestResponse(
                text,
                embedding.length,
                preview,
                "Vecteur généré avec succès"
        );
    }

    /**
     * Test complet : Chat + Embedding
     * GET http://localhost:8080/api/test/full?text=Analyser la Tunisie
     */
    @GetMapping("/full")
    public FullTestResponse testFull(@RequestParam String text) {
        String chatResponse = chatClient.prompt()
                .user(text)
                .call()
                .content();

        float[] embedding = embeddingModel.embed(text);

        return new FullTestResponse(
                text,
                chatResponse,
                embedding.length,
                "Chat et Embedding OK"
        );
    }

    /**
     * Health check
     * GET http://localhost:8080/api/test/health
     */
    @GetMapping("/health")
    public HealthResponse health() {
        try {
            String chatTest = chatClient.prompt()
                    .user("test")
                    .call()
                    .content();

            float[] embeddingTest = embeddingModel.embed("test");

            return new HealthResponse(
                    "OK",
                    "Chat et Embedding fonctionnels",
                    true,
                    true,
                    embeddingTest.length
            );
        } catch (Exception e) {
            return new HealthResponse(
                    "ERROR",
                    e.getMessage(),
                    false,
                    false,
                    0
            );
        }
    }

    // Records pour les réponses
    record ChatTestResponse(String input, String output) {}

    record EmbeddingTestResponse(
            String text,
            int dimension,
            List<Float> preview,
            String status
    ) {}

    record FullTestResponse(
            String input,
            String chatResponse,
            int embeddingDimension,
            String status
    ) {}

    record HealthResponse(
            String status,
            String message,
            boolean chatAvailable,
            boolean embeddingAvailable,
            int embeddingDimension
    ) {}
}