package com.sitebuilder.backend.service.shopee;

import java.io.InputStream;
import java.util.Map;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/** Loads curated Shopee buyer API URL templates from classpath. */
@Component
public class ShopeeBuyerApiCatalog {

  private final Map<String, Object> catalog;

  public ShopeeBuyerApiCatalog(ObjectMapper mapper) {
    try (InputStream in = new ClassPathResource("shopee/buyer-api-endpoints.json").getInputStream()) {
      catalog = mapper.readValue(in, Map.class);
    } catch (Exception e) {
      throw new IllegalStateException("Missing shopee/buyer-api-endpoints.json", e);
    }
  }

  public Map<String, Object> catalog() {
    return catalog;
  }

  public String expand(String template, long shopId, String shopUsername, long itemId, int offset, int limit) {
    return template
        .replace("{shop_id}", String.valueOf(shopId))
        .replace("{shop_username}", shopUsername)
        .replace("{item_id}", String.valueOf(itemId))
        .replace("{offset}", String.valueOf(offset))
        .replace("{limit}", String.valueOf(limit))
        .replace("{newest}", String.valueOf(offset));
  }
}
