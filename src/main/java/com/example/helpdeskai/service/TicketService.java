package com.example.helpdeskai.service;

import com.example.helpdeskai.model.*;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class TicketService {
  private final Map<String, Ticket> tickets = new ConcurrentHashMap<>();

  public Ticket createTicket(String username, String subject, Department dept, Urgency urgency, String reason,
      String firstMessage) {
    Ticket t = new Ticket();
    t.setUsername(username);
    t.setSubject(subject);
    t.setDepartment(dept);
    t.setUrgency(urgency);
    t.setReason(reason);
    t.getMessages().add(new Message(username, firstMessage));
    tickets.put(t.getId(), t);
    return t;
  }

  public Optional<Ticket> findById(String id) {
    return Optional.ofNullable(tickets.get(id));
  }

  public List<Ticket> forUser(String username) {
    return tickets.values().stream().filter(t -> Objects.equals(t.getUsername(), username))
        .sorted(Comparator.comparing(Ticket::getCreatedAt).reversed()).collect(Collectors.toList());
  }

  public List<Ticket> forDepartment(Department dept) {
    return tickets.values().stream().filter(t -> t.getDepartment() == dept && !"CLOSED".equalsIgnoreCase(t.getStatus()))
        .sorted(Comparator.comparing(Ticket::getCreatedAt)).collect(Collectors.toList());
  }

  public void addMessage(String ticketId, Message m) {
    Ticket t = tickets.get(ticketId);
    if (t != null)
      t.getMessages().add(m);
  }

  public void close(String ticketId) {
    Ticket t = tickets.get(ticketId);
    if (t != null)
      t.setStatus("CLOSED");
  }
}
