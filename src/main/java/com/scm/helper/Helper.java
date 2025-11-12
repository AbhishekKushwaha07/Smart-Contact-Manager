package com.scm.helper;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;

public class Helper {

  public static String getEmailOfLoggedinUser(Authentication authentication) {

    if (authentication instanceof OAuth2AuthenticationToken) {

      var Oauth2AuthenticationTocken = (OAuth2AuthenticationToken) authentication;

      var clientId = Oauth2AuthenticationTocken.getAuthorizedClientRegistrationId();

      var oauth2User = (OAuth2User) authentication.getPrincipal();

      System.out.println("mai andar hu");
      String username = "";
      if (clientId.equalsIgnoreCase("google")) {
        // sign with google
        System.out.println("getting email from google");
        username = oauth2User.getAttribute("email").toString();

      } else if (clientId.equalsIgnoreCase("github")) {
        // sign with github
        System.out.println("Getting email with github");
        username = oauth2User.getAttribute("email") != null ? oauth2User.getAttribute("email").toString()
            : oauth2User.getAttribute("login").toString() + "@gmail.com";

      }

      return username;

    } else {
      // sign with username and password
      System.out.println("getting email from local database");
      return authentication.getName();
    }
  }

  public static String getLinkForEmailVerification(String emailToken) {

    String link = "http://localhost:8080/auth/verify-email?token=" + emailToken;

    return link;
  }

}
