package com.example.helpdeskai.controller;

import com.example.helpdeskai.model.Department;
import com.example.helpdeskai.model.Ticket;
import com.example.helpdeskai.model.Urgency;
import com.example.helpdeskai.model.RouteResult;
import com.example.helpdeskai.service.RoleUtils;
import com.example.helpdeskai.service.TicketService;
import com.example.helpdeskai.service.TriageService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
public class ApiController {

  private final TicketService tickets;
  private final TriageService triage;
  private final RoleUtils roleUtils;
  private final SimpMessagingTemplate broker;

  public ApiController(TicketService tickets,
      TriageService triage,
      RoleUtils roleUtils,
      SimpMessagingTemplate broker) {
    this.tickets = tickets;
    this.triage = triage;
    this.roleUtils = roleUtils;
    this.broker = broker;
  }

  /** Triage + creazione ticket */
  @PostMapping("/triage")
  public Ticket triage(@RequestBody Map<String, String> body, Principal principal) {
    String subject = body.getOrDefault("subject", "Richiesta utente");
    String text = body.getOrDefault("text", "");

    // 1) LLM/router -> RouteResult (category, urgency, reason)
    RouteResult rr = triage.triage(text);

    // 2) Mapping string -> enum
    Department dept = roleUtils.toDept(rr.category());
    Urgency urg = roleUtils.toUrgency(rr.urgency());

    // 3) Crea ticket
    Ticket t = tickets.createTicket(
        principal.getName(), // requester
        subject,
        dept,
        urg,
        rr.reason(),
        text);

    // 4) Notifica via WS (se hai il frontend con /topic/queue/{DEPT})
    try {
      broker.convertAndSend(
          "/topic/queue/" + dept.name(),
          Map.of("event", "NEW_TICKET", "ticketId", t.getId()));
    } catch (Exception ignore) {
    }

    return t;
  }

  /** Ticket del proprio utente */
  @GetMapping("/my-tickets")
  public List<Ticket> myTickets(Principal principal) {
    return tickets.forUser(principal.getName());
  }

  /** Ticket del proprio reparto (ricavato dal ruolo dell'utente) */
  @GetMapping("/dept-tickets")
  public List<Ticket> deptTickets(Authentication auth) {
    Department d = roleUtils.departmentFromAuth(auth);
    return tickets.forDepartment(d);
  }

  /** Chiudi un ticket */
  @PostMapping("/ticket/{id}/close")
  public void close(@PathVariable String id) {
    tickets.close(id);
  }
}
