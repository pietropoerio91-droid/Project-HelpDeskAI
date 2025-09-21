package com.example.helpdeskai.service;

import com.example.helpdeskai.ai.Router;
import com.example.helpdeskai.model.Department;
import com.example.helpdeskai.model.RouteResult;
import com.example.helpdeskai.model.Urgency;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.retriever.Retriever;
import org.springframework.stereotype.Service;

@Service
public class TriageService {

  private final Retriever<TextSegment> retriever; // se non lo usi, puoi toglierlo
  private final ChatLanguageModel chat; // se non lo usi, puoi toglierlo
  private final Router router;
  private final RoleUtils roleUtils;

  public TriageService(Retriever<TextSegment> retriever,
      ChatLanguageModel chatModel,
      Router router,
      RoleUtils roleUtils) {
    this.retriever = retriever;
    this.chat = chatModel;
    this.router = router;
    this.roleUtils = roleUtils;
  }

  /** Usa il Router per il triage (puoi tenere la tua logica RAG se vuoi) */
  public RouteResult triage(String userMessage) {
    return router.route(userMessage);
  }

  public Department toDept(String category) {
    return roleUtils.toDept(category);
  }

  public Urgency toUrgency(String urgency) {
    return roleUtils.toUrgency(urgency);
  }
}
