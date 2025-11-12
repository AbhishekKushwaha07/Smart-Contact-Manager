package com.scm.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.scm.entities.User;
import com.scm.forms.UserForm;
import com.scm.helper.Message;
import com.scm.helper.MessageType;
import com.scm.services.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class RegController {

  @Autowired
  private UserService userService;

  @PostMapping("/do-register")
  public String doRegister(@Valid @ModelAttribute UserForm userForm, BindingResult result, HttpSession session) {

    // Validate userForm fields

    if (result.hasErrors()) {
      // Handle validation errors
      return "register";
    }

    // save to database

    // User user = User.builder()
    // .name(userForm.getName())
    // .email(userForm.getEmail())
    // .password(userForm.getPassword())
    // .phoneNumber(userForm.getPhoneNumber())
    // .about(userForm.getAbout())
    // .profilePicture("https://images.pexels.com/photos/14653174/pexels-photo-14653174.jpeg")
    // .build();

    User user = new User();
    user.setName(userForm.getName());
    user.setEmail(userForm.getEmail());
    user.setPassword(userForm.getPassword());
    user.setPhoneNumber(userForm.getPhoneNumber());
    user.setAbout(userForm.getAbout());
    user.setProfilePicture("https://images.pexels.com/photos/14653174/pexels-photo-14653174.jpeg");
    user.setEnabled(false);// User is disabled by default, pending email verification
    User savedUser = userService.saveUser(user);
    System.out.println("Saved User: " + savedUser);

    Message message = Message.builder().content("Registration successful!").type(MessageType.blue).build();
    session.setAttribute("message", message);
    return "redirect:/register";
  }
}
