package com.sitebuilder.backend.repository;

import com.sitebuilder.backend.domain.SiteTemplate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SiteTemplateRepository extends JpaRepository<SiteTemplate, UUID> {
  Optional<SiteTemplate> findBySlug(String slug);

  List<SiteTemplate> findByPublishedTrueAndFreeTrueOrderByPublishedAtDesc();
}
