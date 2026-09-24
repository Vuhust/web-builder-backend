package com.sitebuilder.backend.repository;

import com.sitebuilder.backend.domain.ImportJob;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ImportJobRepository extends JpaRepository<ImportJob, UUID> {

  Optional<ImportJob> findByIdAndOwnerId(UUID id, UUID ownerId);

  @Query("select j.site.id from ImportJob j where j.id = :id")
  Optional<UUID> findSiteIdByJobId(UUID id);
}
