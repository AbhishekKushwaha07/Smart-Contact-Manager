package com.scm.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.scm.entities.User;
import com.scm.repositories.UserRepo;
import com.scm.services.UserService;

@Controller
@RequestMapping("/auth")
public class AuthController {

  @Autowired
  private UserRepo userRepo;

  @GetMapping("/verify-email")
  public String emailVerify(
      @RequestParam("token") String token) {

    User byToken = userRepo.findByEmailToken(token).orElse(null);

    if (byToken == null) {
      return "error_page";
    }

    byToken.setEmailVerified(true);

    byToken.setEnabled(true);

    userRepo.save(byToken);
    return "redirect:/login";
  }
}
