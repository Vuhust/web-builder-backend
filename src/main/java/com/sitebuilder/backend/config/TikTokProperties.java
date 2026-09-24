package com.sitebuilder.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.tiktok")
public record TikTokProperties(
    String appKey,
    String appSecret,
    String serviceId,
    String redirectUri,
    String apiHost,
    String authHost,
    String tokenHost) {

  public boolean configured() {
    return appKey != null
        && !appKey.isBlank()
        && appSecret != null
        && !appSecret.isBlank()
        && serviceId != null
        && !serviceId.isBlank();
  }
}
