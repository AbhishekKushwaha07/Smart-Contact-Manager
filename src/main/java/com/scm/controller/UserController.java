package com.scm.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

import com.scm.entities.User;
import com.scm.helper.Helper;
import com.scm.services.UserService;

@Controller
@RequestMapping("/user")
public class UserController {

  @Autowired
  private UserService userService;

  Logger logger = LoggerFactory.getLogger(UserController.class);

  // user dashboard page

  @GetMapping("/dashboard")
  public String dashboard() {
    return "user/dashboard";
  }

  // user profile page
  @GetMapping("/profile")
  public String profile(Authentication authentication, Model model) {

    return "user/profile";
  }
}
