package com.sitebuilder.backend.web;

import com.sitebuilder.backend.domain.User;
import com.sitebuilder.backend.security.AuthSupport;
import com.sitebuilder.backend.service.AuthService;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private final AuthService authService;
  private final AuthSupport authSupport;

  public AuthController(AuthService authService, AuthSupport authSupport) {
    this.authService = authService;
    this.authSupport = authSupport;
  }

  @GetMapping("/options")
  public ApiResponse<Map<String, Object>> options() {
    return ApiResponse.ok(authService.authOptions());
  }

  /** Local/dev SSO: first login registers as CUSTOMER (admin is seeded). */
  @PostMapping("/sso/dev")
  public ResponseEntity<ApiResponse<Map<String, Object>>> devSso(
      @RequestBody Map<String, Object> body) {
    try {
      String email = String.valueOf(body.getOrDefault("email", ""));
      String name = String.valueOf(body.getOrDefault("name", ""));
      return ResponseEntity.ok(ApiResponse.ok(authService.loginDev(email, name)));
    } catch (Exception e) {
      return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
    }
  }

  /** Customer register/login via Google Identity (id_token). */
  @PostMapping("/sso/google")
  public ResponseEntity<ApiResponse<Map<String, Object>>> googleSso(
      @RequestBody Map<String, Object> body) {
    try {
      String idToken = String.valueOf(body.getOrDefault("idToken", ""));
      return ResponseEntity.ok(ApiResponse.ok(authService.loginGoogle(idToken)));
    } catch (Exception e) {
      return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
    }
  }

  @GetMapping("/me")
  public ResponseEntity<ApiResponse<Map<String, Object>>> me() {
    try {
      User u = authSupport.requireUser();
      return ResponseEntity.ok(
          ApiResponse.ok(
              Map.of(
                  "id", u.getId().toString(),
                  "email", u.getEmail(),
                  "name", u.getName(),
                  "role", u.getRole().name())));
    } catch (Exception e) {
      return ResponseEntity.status(401).body(ApiResponse.fail("Unauthorized"));
    }
  }
}
