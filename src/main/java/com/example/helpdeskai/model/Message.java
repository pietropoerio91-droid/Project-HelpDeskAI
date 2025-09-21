package com.example.helpdeskai.model;
import java.time.Instant;
public class Message {
  private String sender;
  private String text;
  private Instant timestamp = Instant.now();
  public Message() {}
  public Message(String sender, String text){ this.sender=sender; this.text=text; }
  public String getSender(){ return sender; }
  public void setSender(String sender){ this.sender=sender; }
  public String getText(){ return text; }
  public void setText(String text){ this.text=text; }
  public Instant getTimestamp(){ return timestamp; }
  public void setTimestamp(Instant t){ this.timestamp=t; }
}
