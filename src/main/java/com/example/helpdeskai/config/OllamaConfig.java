package com.example.helpdeskai.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import dev.langchain4j.data.segment.TextSegment;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OllamaConfig {

  @Bean
  public ChatLanguageModel chatModel(
      @Value("${ollama.base-url:http://localhost:11434}") String baseUrl,
      @Value("${ollama.chat-model:gemma3:4b}") String modelName) {
    return OllamaChatModel.builder()
        .baseUrl(baseUrl)
        .modelName(modelName) // <-- usa gemma3:4b dalle properties
        .temperature(0.2)
        .build();
  }

  @Bean
  public EmbeddingModel embeddingModel(
      @Value("${ollama.base-url:http://localhost:11434}") String baseUrl,
      @Value("${ollama.embedding-model:all-minilm}") String embName) {
    return OllamaEmbeddingModel.builder()
        .baseUrl(baseUrl)
        .modelName(embName) // <-- usa all-minilm (o quello che hai pullato)
        .build();
  }

  @Bean
  public EmbeddingStore<TextSegment> embeddingStore() {
    return new InMemoryEmbeddingStore<>();
  }
}
