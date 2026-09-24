package com.sitebuilder.backend.repository;

import com.sitebuilder.backend.domain.TikTokConnection;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TikTokConnectionRepository extends JpaRepository<TikTokConnection, UUID> {

  Optional<TikTokConnection> findBySiteId(UUID siteId);

  void deleteBySiteId(UUID siteId);
}
