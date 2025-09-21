package com.example.helpdeskai.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth")
public class AuthController {

  @GetMapping("/login")
  public String loginPage() {
    return "login"; // templates/login.html
  }

  @GetMapping("/register")
  public String showRegister(Model model) {
    // model.addAttribute("user", new RegisterForm()); // se ti serve
    return "register"; // templates/register.html
  }

  @PostMapping("/register")
  public String doRegister(/* @ModelAttribute RegisterForm form, */ Model model) {
    // TODO: logica di registrazione
    return "redirect:/auth/login";
  }
}
