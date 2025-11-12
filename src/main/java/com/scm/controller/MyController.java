package com.scm.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.scm.forms.UserForm;

@Controller
public class MyController {

  // Add your request mapping methods here
  @GetMapping("/")
  public String sayHello(Model model) {
    model.addAttribute("message", "mera land !!!");
    model.addAttribute("name", "John Doe");
    return "home";
  }

  // About page
  @GetMapping("/about")
  public String aboutPAGE() {
    return "about";
  }

  // Services page
  @GetMapping("/services")
  public String servicesPAGE() {
    return "services";
  }

  // Contact page
  @GetMapping("/contact")
  public String contactPAGE() {
    return "contact";
  }

  // Login page
  @PostMapping("/login")
  public String loginPage() {
    return "login";
  }

  // Login page
  @GetMapping("/login")
  public String loginPAGE() {
    return "login";
  }

  // Register page
  @GetMapping("/register")
  public String registerPAGE(Model model) {
    model.addAttribute("userForm", new UserForm());
    return "register";
  }

}
