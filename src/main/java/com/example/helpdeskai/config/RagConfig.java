package com.example.helpdeskai.config;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.retriever.Retriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Configuration
public class RagConfig {

  private final EmbeddingStore<TextSegment> store;
  private final EmbeddingModel embeddingModel;

  public RagConfig(EmbeddingStore<TextSegment> store,
      EmbeddingModel embeddingModel) {
    this.store = store;
    this.embeddingModel = embeddingModel;
  }

  /**
   * Retriever semplice: embedda la query e chiede allo store i segmenti più
   * simili.
   * (in 0.35.0 non usiamo più withMaxResults/withMinScore builder)
   */
  @Bean
  public Retriever<TextSegment> ragRetriever() {
    final int MAX_RESULTS = 5;
    final double MIN_SCORE = 0.6;

    return (String query) -> {
      Embedding emb = embeddingModel.embed(query).content();
      var matches = store.findRelevant(emb, MAX_RESULTS);
      return matches.stream()
          .filter(m -> m.score() == null || m.score() >= MIN_SCORE)
          .map(m -> m.embedded())
          .toList();
    };
  }

  /**
   * Ingestione KB all'avvio (metodo senza argomenti).
   * Legge file da classpath (src/main/resources/kb) o, in fallback, da cartella
   * kb/ del filesystem.
   */
  @PostConstruct
  public void ingestKb() {
    var splitter = DocumentSplitters.recursive(800, 120);

    List<String> files = List.of(
        "kb/routing_guide.md",
        "kb/faq_it.md",
        "kb/faq_hr.md",
        "kb/faq_finance.md",
        "kb/faq_facilities.md");

    for (String file : files) {
      try {
        String text = loadText(file);
        Document doc = Document.from(text, Metadata.from("source", file));

        for (TextSegment seg : splitter.split(doc)) {
          Embedding emb = embeddingModel.embed(seg.text()).content();
          store.add(emb, seg);
        }
      } catch (Exception e) {
        System.err.println("KB ingestion error (" + file + "): " + e.getMessage());
      }
    }
  }

  private String loadText(String path) throws IOException {
    try (InputStream is = getClass().getClassLoader().getResourceAsStream(path)) {
      if (is != null) {
        return new String(is.readAllBytes(), StandardCharsets.UTF_8);
      }
    }
    return Files.readString(Path.of(path), StandardCharsets.UTF_8);
  }
}
