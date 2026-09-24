package com.sitebuilder.backend.repository;

import com.sitebuilder.backend.domain.ShopeeConnection;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShopeeConnectionRepository extends JpaRepository<ShopeeConnection, UUID> {

  Optional<ShopeeConnection> findBySiteId(UUID siteId);

  void deleteBySiteId(UUID siteId);
}
