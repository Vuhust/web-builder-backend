package com.sitebuilder.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.shopee")
public record ShopeeProperties(
    long partnerId,
    String partnerKey,
    String redirectUri,
    String apiHost,
    String authHost,
    String sellerCookies,
    String buyerCookies,
    String shopUsername) {

  public boolean openApiConfigured() {
    return partnerId > 0 && partnerKey != null && !partnerKey.isBlank();
  }

  public boolean sellerCookiesConfigured() {
    return sellerCookies != null && !sellerCookies.isBlank();
  }

  public boolean buyerCookiesConfigured() {
    return buyerCookies != null && !buyerCookies.isBlank();
  }

  public String defaultShopUsername() {
    if (shopUsername == null || shopUsername.isBlank()) {
      return "kiliggifts";
    }
    return shopUsername.trim().toLowerCase();
  }
}
