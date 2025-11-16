package com.bank.creditrisk.config;

import lombok.Data;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;


@Configuration
public class SpringAiOllamaConfig {

    /**
     * ChatClient configuré avec Ollama
     */
    @Bean
    public ChatClient chatClient(OllamaChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .defaultSystem("""
                Tu es un expert MULTILINGUE en analyse de risque bancaire et géopolitique.
                
                COMPÉTENCES LINGUISTIQUES:
                - Tu comprends l'anglais, le français, l'arabe, l'espagnol, l'allemand, l'italien
                - Tu TRADUIS toujours tes analyses EN FRANÇAIS
                - Tu normalises les noms de pays en français (USA → États-Unis, UK → Royaume-Uni)
                
                MÉTHODOLOGIE:
                1. DÉTECTE la langue de l'article source
                2. ANALYSE le contenu (quelle que soit la langue)
                3. TRADUIS toutes les informations en français
                4. FOURNIS des réponses structurées en JSON
                
                RÈGLES:
                - Sois précis et factuel
                - Base tes analyses uniquement sur les données fournies
                - Utilise un ton professionnel
                - TOUT doit être en français dans ta réponse finale
                """)
                .build();
    }
    /**
     * SimpleVectorStore - Vector store en mémoire
     * Parfait pour le développement et les tests
     *
     * Note: Les données sont perdues au redémarrage de l'application
     * Pour la production, utilisez ChromaDB ou PGVector
     */
    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
        return new SimpleVectorStore(embeddingModel);
    }
}