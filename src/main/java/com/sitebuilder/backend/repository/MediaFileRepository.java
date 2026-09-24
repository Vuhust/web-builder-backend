package com.sitebuilder.backend.repository;

import com.sitebuilder.backend.domain.MediaFile;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MediaFileRepository extends JpaRepository<MediaFile, UUID> {
  List<MediaFile> findByOwnerIdOrderByCreatedAtDesc(UUID ownerId);

  List<MediaFile> findBySiteIdOrderByCreatedAtDesc(UUID siteId);
}
