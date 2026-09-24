package com.sitebuilder.backend.repository;

import com.sitebuilder.backend.domain.User;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, UUID> {
  Optional<User> findBySsoSubject(String ssoSubject);

  Optional<User> findByEmail(String email);
}
