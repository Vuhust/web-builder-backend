package com.sitebuilder.backend.service;

import com.sitebuilder.backend.config.ShopeeProperties;
import com.sitebuilder.backend.domain.ShopeeConnection;
import com.sitebuilder.backend.domain.Site;
import com.sitebuilder.backend.domain.User;
import com.sitebuilder.backend.repository.ShopeeConnectionRepository;
import com.sitebuilder.backend.repository.SiteRepository;
import com.sitebuilder.backend.security.AuthSupport;
import com.sitebuilder.backend.service.shopee.ShopeeOpenApiClient;
import com.sitebuilder.backend.service.shopee.ShopeeOpenApiClient.TokenPair;
import com.sitebuilder.backend.web.dto.Dtos.ShopeeConnectionDto;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShopeeOAuthService {

  private final ShopeeProperties props;
  private final ShopeeOpenApiClient api;
  private final ShopeeConnectionRepository connections;
  private final SiteRepository sites;
  private final AuthSupport auth;

  public ShopeeOAuthService(
      ShopeeProperties props,
      ShopeeOpenApiClient api,
      ShopeeConnectionRepository connections,
      SiteRepository sites,
      AuthSupport auth) {
    this.props = props;
    this.api = api;
    this.connections = connections;
    this.sites = sites;
    this.auth = auth;
  }

  public record AuthorizeResult(String url, String state) {}

  @Transactional(readOnly = true)
  public AuthorizeResult buildAuthorizeUrl(String siteSlug) {
    if (!props.openApiConfigured()) {
      throw new IllegalArgumentException(
          "Chưa cấu hình SHOPEE_PARTNER_ID / SHOPEE_PARTNER_KEY trong .env backend");
    }
    Site site = requireOwnedSite(siteSlug);
    User user = auth.requireUser();
    String state = encodeState(site.getId(), user.getId());
    String url = api.buildAuthorizeUrl(props.redirectUri(), state);
    return new AuthorizeResult(url, state);
  }

  @Transactional
  public ShopeeConnectionDto completeOAuth(String siteSlug, String code, long shopId, String state) {
    Site site = requireOwnedSite(siteSlug);
    decodeState(state, site.getId(), auth.requireUser().getId());

    TokenPair tokens = api.exchangeToken(code, shopId);
    if (tokens.accessToken().isBlank()) {
      throw new IllegalArgumentException("Shopee không trả access_token");
    }

    String shopName = api.getShopName(shopId, tokens.accessToken());
    ShopeeConnection conn =
        connections.findBySiteId(site.getId()).orElseGet(
            () -> {
              ShopeeConnection c = new ShopeeConnection();
              c.setSite(site);
              return c;
            });
    conn.setShopId(shopId);
    conn.setShopName(shopName);
    conn.setAccessToken(tokens.accessToken());
    conn.setRefreshToken(tokens.refreshToken());
    conn.setAccessTokenExpiresAt(resolveExpiry(tokens.expireIn()));
    connections.save(conn);
    return toDto(conn);
  }

  @Transactional(readOnly = true)
  public ShopeeConnectionDto getConnection(String siteSlug) {
    Site site = requireOwnedSite(siteSlug);
    return connections.findBySiteId(site.getId()).map(this::toDto).orElse(null);
  }

  @Transactional
  public void disconnect(String siteSlug) {
    Site site = requireOwnedSite(siteSlug);
    connections.deleteBySiteId(site.getId());
  }

  @Transactional
  public ShopeeConnection requireFreshConnection(Site site) {
    ShopeeConnection conn =
        connections
            .findBySiteId(site.getId())
            .orElseThrow(
                () ->
                    new IllegalArgumentException(
                        "Shop chưa kết nối Shopee Open Platform. Bấm Kết nối Shopee trước."));
    if (conn.getAccessTokenExpiresAt().isBefore(Instant.now().plusSeconds(120))) {
      TokenPair refreshed = api.refreshToken(conn.getRefreshToken(), conn.getShopId());
      conn.setAccessToken(refreshed.accessToken());
      conn.setRefreshToken(refreshed.refreshToken());
      conn.setAccessTokenExpiresAt(resolveExpiry(refreshed.expireIn()));
      connections.save(conn);
    }
    return conn;
  }

  private static Instant resolveExpiry(long expireIn) {
    if (expireIn > 1_000_000_000L) {
      return Instant.ofEpochSecond(expireIn);
    }
    return Instant.now().plusSeconds(Math.max(expireIn, 300));
  }

  private ShopeeConnectionDto toDto(ShopeeConnection c) {
    return new ShopeeConnectionDto(
        c.getShopId(),
        c.getShopName(),
        c.getAccessTokenExpiresAt().toString(),
        c.getUpdatedAt().toString());
  }

  private Site requireOwnedSite(String siteSlug) {
    Site site =
        sites
            .findBySlug(siteSlug)
            .orElseThrow(() -> new IllegalArgumentException("Website không tồn tại"));
    User user = auth.requireUser();
    if (!auth.isAdmin() && !site.getOwner().getId().equals(user.getId())) {
      throw new IllegalArgumentException("Không có quyền");
    }
    return site;
  }

  private static String encodeState(UUID siteId, UUID userId) {
    String raw = siteId + ":" + userId;
    return Base64.getUrlEncoder().withoutPadding().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
  }

  private static void decodeState(String state, UUID expectedSiteId, UUID expectedUserId) {
    if (state == null || state.isBlank()) {
      throw new IllegalArgumentException("Thiếu state OAuth");
    }
    try {
      String raw = new String(Base64.getUrlDecoder().decode(state), StandardCharsets.UTF_8);
      String[] parts = raw.split(":");
      if (parts.length != 2) {
        throw new IllegalArgumentException("State OAuth không hợp lệ");
      }
      if (!expectedSiteId.toString().equals(parts[0]) || !expectedUserId.toString().equals(parts[1])) {
        throw new IllegalArgumentException("State OAuth không khớp phiên đăng nhập");
      }
    } catch (IllegalArgumentException e) {
      throw e;
    } catch (Exception e) {
      throw new IllegalArgumentException("State OAuth không hợp lệ");
    }
  }
}
