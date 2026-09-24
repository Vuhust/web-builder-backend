package com.sitebuilder.backend.service;

import com.sitebuilder.backend.domain.User;
import com.sitebuilder.backend.domain.UserRole;
import com.sitebuilder.backend.repository.UserRepository;
import com.sitebuilder.backend.security.JwtService;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class AuthService {

  private final UserRepository users;
  private final JwtService jwtService;
  private final ObjectMapper mapper;
  private final boolean devLoginEnabled;
  private final String googleClientId;

  public AuthService(
      UserRepository users,
      JwtService jwtService,
      ObjectMapper mapper,
      @Value("${app.auth.dev-login-enabled:true}") boolean devLoginEnabled,
      @Value("${app.auth.google-client-id:}") String googleClientId) {
    this.users = users;
    this.jwtService = jwtService;
    this.mapper = mapper;
    this.devLoginEnabled = devLoginEnabled;
    this.googleClientId = googleClientId == null ? "" : googleClientId.trim();
  }

  public Map<String, Object> authOptions() {
    return Map.of(
        "devLoginEnabled",
        devLoginEnabled,
        "googleEnabled",
        !googleClientId.isBlank(),
        "googleClientId",
        googleClientId);
  }

  @Transactional
  public Map<String, Object> loginDev(String email, String name) {
    if (!devLoginEnabled) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Dev login disabled");
    }
    String em = email == null ? "" : email.trim().toLowerCase();
    if (em.isBlank() || !em.contains("@")) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email không hợp lệ");
    }
    String display = name == null || name.isBlank() ? em.split("@")[0] : name.trim();
    // First SSO-style signup is always CUSTOMER; seeded ADMIN keeps role.
    User user =
        users
            .findByEmail(em)
            .orElseGet(() -> createSsoUser("dev:" + em, em, display, UserRole.CUSTOMER));
    touchLogin(user);
    return tokenResponse(user);
  }

  @Transactional
  public Map<String, Object> loginGoogle(String idToken) {
    if (googleClientId.isBlank()) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Google SSO chưa cấu hình");
    }
    if (idToken == null || idToken.isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing idToken");
    }
    JsonNode payload = verifyGoogleIdToken(idToken);
    String aud = text(payload, "aud");
    if (!googleClientId.equals(aud)) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Google audience");
    }
    String email = text(payload, "email").toLowerCase();
    String sub = text(payload, "sub");
    String name = text(payload, "name");
    if (email.isBlank() || sub.isBlank()) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Google token thiếu email/sub");
    }
    User user =
        users
            .findBySsoSubject(sub)
            .or(() -> users.findByEmail(email))
            .orElseGet(
                () ->
                    createSsoUser(
                        sub, email, name.isBlank() ? email.split("@")[0] : name, UserRole.CUSTOMER));
    if (user.getSsoSubject() == null || user.getSsoSubject().isBlank()) {
      user.setSsoSubject(sub);
    }
    if (name != null && !name.isBlank()) {
      user.setName(name);
    }
    touchLogin(user);
    return tokenResponse(users.save(user));
  }

  private User createSsoUser(String subject, String email, String name, UserRole role) {
    User u = new User();
    u.setSsoSubject(subject);
    u.setEmail(email.toLowerCase());
    u.setName(name);
    u.setRole(role);
    return users.save(u);
  }

  private void touchLogin(User user) {
    user.setLastLoginAt(Instant.now());
    users.save(user);
  }

  private Map<String, Object> tokenResponse(User user) {
    return Map.of(
        "accessToken",
        jwtService.issue(user),
        "user",
        Map.of(
            "id", user.getId().toString(),
            "email", user.getEmail(),
            "name", user.getName(),
            "role", user.getRole().name()));
  }

  private JsonNode verifyGoogleIdToken(String idToken) {
    try {
      HttpRequest req =
          HttpRequest.newBuilder()
              .uri(URI.create("https://oauth2.googleapis.com/tokeninfo?id_token=" + idToken))
              .GET()
              .build();
      HttpResponse<String> res =
          HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
      if (res.statusCode() >= 400) {
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Google token không hợp lệ");
      }
      return mapper.readTree(res.body());
    } catch (ResponseStatusException e) {
      throw e;
    } catch (Exception e) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Không verify được Google token");
    }
  }

  private static String text(JsonNode node, String field) {
    JsonNode v = node.get(field);
    return v == null || v.isNull() ? "" : v.asString();
  }
}
