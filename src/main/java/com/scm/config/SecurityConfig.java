package com.scm.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
// import org.springframework.security.core.userdetails.User;
// import org.springframework.security.core.userdetails.UserDetails;
// import org.springframework.security.core.userdetails.UserDetailsService;
// import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.scm.services.impl.SecurityUserDetailsService;

@Configuration
public class SecurityConfig {

  // user create and login using java code with in memory service

  // public UserDetailsService userDetailsService() {

  // UserDetails user = User
  // .withDefaultPasswordEncoder()
  // .username("admin123")
  // .password("admin123")
  // .roles("ADMIN", "USER")
  // .build();

  // UserDetails user2 = User
  // .withDefaultPasswordEncoder()
  // .username("user123")
  // .password("user123")
  // .roles("USER")
  // .build();

  // var inMemoryUserDetailsManager = new InMemoryUserDetailsManager(user, user2);
  // return inMemoryUserDetailsManager;
  // }

  @Autowired
  private SecurityUserDetailsService userdetailsService;

  @Autowired
  private OAuthAuthenticationSuccessHandler oAuthAuthenticationSuccessHandler;

  @Autowired
  private AuthFailurerHandler authFailurerHandler;

  @Bean
  public DaoAuthenticationProvider authenticationProvider() {
    DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider();
    daoAuthenticationProvider.setUserDetailsService(userdetailsService);
    daoAuthenticationProvider.setPasswordEncoder(passwordEncoder());
    return daoAuthenticationProvider;
  }

  @Bean
  public SecurityFilterChain securityFilterChainchain(HttpSecurity httpSecurity) throws Exception {

    httpSecurity.authorizeHttpRequests(authorize -> {
      // authorize.requestMatchers("/", "/register", "/login").permitAll();
      authorize.requestMatchers("/user/**").authenticated();
      authorize.anyRequest().permitAll();
    });

    httpSecurity.formLogin(formLogin -> {
      formLogin.loginPage("/login")
          .loginProcessingUrl("/authenticate")
          .defaultSuccessUrl("/user/dashboard", true)
          .failureUrl("/login?error=true")
          .usernameParameter("email")
          .passwordParameter("password");

      formLogin.failureHandler(authFailurerHandler);
    });

    httpSecurity.csrf(AbstractHttpConfigurer::disable);
    httpSecurity.logout(logoutForm -> {

      logoutForm.logoutUrl("/logout")
          .logoutSuccessUrl("/login?logout=true");
    });

    httpSecurity.oauth2Login(oauth -> {
      oauth.loginPage("/login");
      oauth.successHandler(oAuthAuthenticationSuccessHandler);
    });

    return httpSecurity.build();
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

}
