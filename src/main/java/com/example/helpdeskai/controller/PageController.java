package com.example.helpdeskai.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

  @GetMapping("/")
  public String home() {
    return "index";
  }

  @GetMapping("/chat")
  public String chat() {
    return "chat";
  }

  // RIMOSSO: @GetMapping("/register")
}
