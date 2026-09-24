package com.sitebuilder.backend.repository;

import com.sitebuilder.backend.domain.Product;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, UUID> {

  List<Product> findBySiteIdOrderBySortOrderAscNameAsc(UUID siteId);

  Optional<Product> findBySiteIdAndSlug(UUID siteId, String slug);

  Optional<Product> findBySiteIdAndShopeeItemId(UUID siteId, Long shopeeItemId);

  Optional<Product> findBySiteIdAndTiktokProductId(UUID siteId, String tiktokProductId);

  long countBySiteId(UUID siteId);
}
