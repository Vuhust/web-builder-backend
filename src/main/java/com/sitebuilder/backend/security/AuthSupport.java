package com.sitebuilder.backend.security;

import com.sitebuilder.backend.domain.User;
import com.sitebuilder.backend.domain.UserRole;
import com.sitebuilder.backend.repository.UserRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AuthSupport {

  private final UserRepository users;

  public AuthSupport(UserRepository users) {
    this.users = users;
  }

  public Optional<UserPrincipal> currentPrincipal() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal p)) {
      return Optional.empty();
    }
    return Optional.of(p);
  }

  public User requireUser() {
    UserPrincipal p =
        currentPrincipal()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized"));
    return users
        .findById(p.id())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
  }

  public User requireAdmin() {
    User u = requireUser();
    if (u.getRole() != UserRole.ADMIN) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin only");
    }
    return u;
  }

  public boolean isAdmin() {
    return currentPrincipal().map(p -> p.role() == UserRole.ADMIN).orElse(false);
  }

  public UUID currentUserId() {
    return requireUser().getId();
  }
}
