package com.scm.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.scm.entities.User;
import com.scm.helper.Helper;
import com.scm.services.UserService;

@ControllerAdvice
public class RootController {

  @Autowired
  private UserService userService;

  @ModelAttribute
  public void addLoggedInUserInformation(Authentication authentication, Model model) {

    if (authentication == null || !authentication.isAuthenticated()) {
      return;
    }
    String username = Helper.getEmailOfLoggedinUser(authentication);
    System.out.println("User logged in : " + username);
    User user = userService.getUserByEmail(username);

    model.addAttribute("loggedinUser", user);
  }

}
