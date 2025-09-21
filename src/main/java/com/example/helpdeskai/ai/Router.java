package com.example.helpdeskai.ai;

import com.example.helpdeskai.model.RouteResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.model.chat.ChatLanguageModel;
import org.springframework.stereotype.Component;

@Component
public class Router {

  private final ChatLanguageModel chat;
  private final ObjectMapper om = new ObjectMapper();

  public Router(ChatLanguageModel chat) {
    this.chat = chat;
  }

  /** Ritorna sempre un RouteResult (LLM + fallback euristico) */
  public RouteResult route(String userMessage) {
    String system = """
        Sei un router di ticket HelpDesk.
        Classifica il messaggio utente in:
        - "category" ∈ {IT_SUPPORT, HR, FINANCE, FACILITIES, GENERAL}
        - "urgency"  ∈ {LOW, MEDIUM, HIGH}
        - "reason"   stringa breve (max 10 parole)
        Rispondi SOLO con JSON, esattamente così:
        {"category":"IT_SUPPORT","urgency":"HIGH","reason":"password scaduta"}
        """;

    try {
      String raw = chat.generate(system + "\nMESSAGGIO:\n" + userMessage + "\nJSON:");
      String json = extractJson(raw == null ? "" : raw);

      JsonNode n = om.readTree(json);
      String category = n.path("category").asText("GENERAL");
      String urgency = n.path("urgency").asText("LOW");
      String reason = n.path("reason").asText("router");
      return new RouteResult(category, urgency, reason);

    } catch (Exception e) {
      // Fallback affidabile se il modello non risponde o il JSON non è valido
      String cat = heuristicCategory(userMessage);
      String urg = heuristicUrgency(userMessage);
      return new RouteResult(cat, urg, "router_fallback");
    }
  }

  private static String extractJson(String s) {
    int a = s.indexOf('{');
    int b = s.lastIndexOf('}');
    return (a >= 0 && b > a) ? s.substring(a, b + 1) : s;
  }

  private static String heuristicCategory(String t) {
    String s = t.toLowerCase();
    if (s.matches(".*(pc|computer|password|email|vpn|software|rete|stampante|server|login|accesso).*"))
      return "IT_SUPPORT";
    if (s.matches(".*(stipend|busta paga|ferie|contratto|assunzione).*"))
      return "HR";
    if (s.matches(".*(fattur|pagament|rimborso|nota spese|ordine|fornitore|budget).*"))
      return "FINANCE";
    if (s.matches(".*(badge|ufficio|scrivania|chiave|impianto|aria condizionata|pulizie|sede).*"))
      return "FACILITIES";
    return "GENERAL";
  }

  private static String heuristicUrgency(String t) {
    String s = t.toLowerCase();
    if (s.matches(".*(bloccato|non funziona|down|impossibile|subito|urgent|urgente|critico|produzione).*"))
      return "HIGH";
    if (s.matches(".*(quando puoi|appena possibile|non urgente).*"))
      return "LOW";
    return "MEDIUM";
  }
}
