package com.sitebuilder.backend.repository;

import com.sitebuilder.backend.domain.Page;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PageRepository extends JpaRepository<Page, UUID> {
  List<Page> findBySiteIdOrderBySortOrderAscTitleAsc(UUID siteId);

  Optional<Page> findBySiteIdAndSlug(UUID siteId, String slug);

  Optional<Page> findBySiteIdAndHomeTrue(UUID siteId);

  long countBySiteId(UUID siteId);
}
