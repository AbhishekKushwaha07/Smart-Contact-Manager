package com.scm.services.impl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.scm.entities.User;
import com.scm.helper.AppConstants;
import com.scm.helper.Helper;
import com.scm.helper.ResourceNotFoundException;
import com.scm.repositories.UserRepo;
import com.scm.services.EmailService;
import com.scm.services.UserService;

@Service
public class UserServiceImpl implements UserService {

  @Autowired
  private UserRepo userRepo;

  @Autowired
  private EmailService emailService;

  @Autowired
  private PasswordEncoder passwordEncoder;

  private Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

  @Override
  public void deleteUser(String id) {
    User user2 = userRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("User Not Found"));
    userRepo.delete(user2);

  }

  @Override
  public List<User> getAllUsers() {
    return userRepo.findAll();
  }

  @Override
  public Optional<User> getUserById(String id) {
    return userRepo.findById(id);
  }

  @Override
  public boolean isUserExist(String userId) {
    User user2 = userRepo.findById(userId).orElse(null);

    return user2 != null ? true : false;
  }

  @Override
  public boolean isUserExistByEmail(String email) {
    User user = userRepo.findByEmail(email).orElse(null);
    return user != null ? true : false;
  }

  @Override
  public User saveUser(User user) {

    String userId = UUID.randomUUID().toString();
    user.setUserId(userId);

    user.setPassword(passwordEncoder.encode(user.getPassword()));

    user.setRolesList(List.of(AppConstants.ROLE_USER));
    String emailToken = UUID.randomUUID().toString();
    String emailLink = Helper.getLinkForEmailVerification(emailToken);
    user.setEmailToken(emailToken);
    User savedUser = userRepo.save(user);
    emailService.sedEmail("abhishekkushwaha5331@gmail.com", "Verify Account : Smart Contact manager", emailLink);

    return savedUser;
  }

  @Override
  public Optional<User> updateUser(User user) {
    User user2 = userRepo.findById(user.getUserId()).orElseThrow(() -> new ResourceNotFoundException("User Not Found"));

    user2.setName(user.getName());
    user2.setEmail(user.getEmail());
    user2.setPassword(user.getPassword());
    user2.setPhoneNumber(user.getPhoneNumber());
    user2.setAbout(user.getAbout());
    user2.setProfilePicture(user.getProfilePicture());

    user2.setEnabled(user.isEnabled());
    user2.setEmailVerified(user.isEmailVerified());
    user2.setPhoneVerified(user.isPhoneVerified());

    user2.setProvider(user.getProvider());
    user2.setProviderId(user.getProviderId());

    User save = userRepo.save(user2);
    return Optional.ofNullable(save);
  }

  @Override
  public User getUserByEmail(String email) {
    return userRepo.findByEmail(email).orElse(null);
  }

}
