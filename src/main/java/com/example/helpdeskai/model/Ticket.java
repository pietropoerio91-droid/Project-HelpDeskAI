package com.example.helpdeskai.model;
import java.time.Instant;
import java.util.*;
public class Ticket {
  private String id = UUID.randomUUID().toString();
  private String username;
  private Department department;
  private Urgency urgency;
  private String subject;
  private String reason;
  private String status = "OPEN";
  private Instant createdAt = Instant.now();
  private java.util.List<Message> messages = new ArrayList<>();
  public String getId(){ return id; }
  public String getUsername(){ return username; }
  public void setUsername(String u){ this.username=u; }
  public Department getDepartment(){ return department; }
  public void setDepartment(Department d){ this.department=d; }
  public Urgency getUrgency(){ return urgency; }
  public void setUrgency(Urgency u){ this.urgency=u; }
  public String getSubject(){ return subject; }
  public void setSubject(String s){ this.subject=s; }
  public String getReason(){ return reason; }
  public void setReason(String r){ this.reason=r; }
  public String getStatus(){ return status; }
  public void setStatus(String s){ this.status=s; }
  public Instant getCreatedAt(){ return createdAt; }
  public java.util.List<Message> getMessages(){ return messages; }
}
