package com.groupf.towerdefense.backend.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.groupf.towerdefense.backend.security.JwtService;
import com.groupf.towerdefense.backend.user.UserAccount;
import com.groupf.towerdefense.backend.user.UserRepository;

@Service
public class AuthService {
  private static final Logger log = LoggerFactory.getLogger(AuthService.class);

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final AuthenticationManager authenticationManager;
  private final JwtService jwtService;

  public AuthService(
      UserRepository userRepository,
      PasswordEncoder passwordEncoder,
      AuthenticationManager authenticationManager,
      JwtService jwtService) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.authenticationManager = authenticationManager;
    this.jwtService = jwtService;
  }

  @Transactional
  public void register(String username, String password) {
    log.info("Register attempt username={}", username);
    if (userRepository.existsByUsername(username)) {
      log.warn("Register failed usernameTaken username={}", username);
      throw new IllegalArgumentException("Username already taken");
    }

    String hash = passwordEncoder.encode(password);
    userRepository.save(new UserAccount(username, hash));
    log.info("Register success username={}", username);
  }

  public String loginAndIssueToken(String username, String password) {
    log.info("Login attempt username={}", username);
    try {
      authenticationManager.authenticate(
          new UsernamePasswordAuthenticationToken(username, password));
    } catch (AuthenticationException ex) {
      log.warn("Login failed invalidCredentials username={}", username);
      throw new IllegalArgumentException("Invalid username or password");
    }

    String token = jwtService.generateToken(username);
    log.info("Login success username={}", username);
    return token;
  }
}
