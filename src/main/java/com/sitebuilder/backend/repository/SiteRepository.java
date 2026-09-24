package com.sitebuilder.backend.repository;

import com.sitebuilder.backend.domain.Site;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SiteRepository extends JpaRepository<Site, UUID> {
  Optional<Site> findBySlug(String slug);

  List<Site> findByOwnerIdOrderByCreatedAtAsc(UUID ownerId);

  boolean existsBySlug(String slug);
}
