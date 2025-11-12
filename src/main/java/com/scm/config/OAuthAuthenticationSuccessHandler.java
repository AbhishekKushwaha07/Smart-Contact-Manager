package com.scm.config;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.scm.entities.Providers;
import com.scm.entities.User;
import com.scm.helper.AppConstants;
import com.scm.repositories.UserRepo;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class OAuthAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

  Logger logger = LoggerFactory.getLogger(OAuthAuthenticationSuccessHandler.class);

  @Autowired
  private UserRepo userRepo;

  @Override
  public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
      Authentication authentication) throws IOException, ServletException {

    logger.info("OAuthAuthenticationSuccessHandler");
    // response.sendRedirect("/home");

    // identify the provider

    var oauth2AuthenicationToken = (OAuth2AuthenticationToken) authentication;

    String authorizedClientRegistrationId = oauth2AuthenicationToken.getAuthorizedClientRegistrationId();

    DefaultOAuth2User oauthuser = (DefaultOAuth2User) authentication.getPrincipal();

    oauthuser.getAttributes().forEach((key, value) -> {
      logger.info(key + " : " + value);
    });

    logger.info(oauthuser.getAuthorities().toString());

    // Create blank user
    User user = new User();
    user.setUserId(UUID.randomUUID().toString());
    user.setRolesList(List.of(AppConstants.ROLE_USER));
    user.setEmailVerified(true);
    user.setEnabled(true);
    user.setPassword("dummyPassword");

    if (authorizedClientRegistrationId.equals("google")) {
      // Handle Google OAuth2 login

      String name = oauthuser.getAttribute("name").toString();
      String email = oauthuser.getAttribute("email").toString();
      String picture = oauthuser.getAttribute("picture") != null ? oauthuser.getAttribute("picture").toString()
          : "NO Profile Picture";

      user.setName(name);
      user.setEmail(email);
      user.setProfilePicture(picture);
      user.setProvider(Providers.GOOGLE);
      user.setProviderId(oauthuser.getName());
      user.setAbout("This account is linked to Google.");

    } else if (authorizedClientRegistrationId.equals("github")) {
      // Handle GitHub OAuth2 login

      String email = oauthuser.getAttribute("email") != null ? oauthuser.getAttribute("email").toString()
          : oauthuser.getAttribute("login").toString() + "@gmail.com";

      String picture = oauthuser.getAttribute("avatar_url") != null ? oauthuser.getAttribute("avatar_url").toString()
          : null;

      String name = oauthuser.getAttribute("name") != null ? oauthuser.getAttribute("name").toString() : null;

      user.setName(name);
      user.setEmail(email);
      user.setProfilePicture(picture);
      user.setProvider(Providers.GITHUB);
      user.setProviderId(oauthuser.getName());
      user.setAbout("This account is linked to GitHub.");

    } else if (authorizedClientRegistrationId.equals("linkedin")) {
      // Handle LinkedIn OAuth2 login
    } else {
      // Handle other OAuth2 logins
    }

    // save the user

    User existingUser = userRepo.findByEmail(user.getEmail()).orElse(null);
    if (existingUser == null) {
      userRepo.save(user);
      logger.info("New user created: " + user.getEmail());
    } else {
      logger.info("User already exists: " + existingUser.getEmail());
    }

    new DefaultRedirectStrategy().sendRedirect(request, response, "/user/profile");
  }

}
