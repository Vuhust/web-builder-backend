package com.sitebuilder.backend.service;

import com.sitebuilder.backend.config.TikTokProperties;
import com.sitebuilder.backend.domain.Site;
import com.sitebuilder.backend.domain.TikTokConnection;
import com.sitebuilder.backend.domain.User;
import com.sitebuilder.backend.repository.SiteRepository;
import com.sitebuilder.backend.repository.TikTokConnectionRepository;
import com.sitebuilder.backend.security.AuthSupport;
import com.sitebuilder.backend.service.tiktok.TikTokOpenApiClient;
import com.sitebuilder.backend.service.tiktok.TikTokOpenApiClient.AuthorizedShop;
import com.sitebuilder.backend.service.tiktok.TikTokOpenApiClient.TokenPair;
import com.sitebuilder.backend.web.dto.Dtos.TikTokConnectionDto;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TikTokOAuthService {

  private final TikTokProperties props;
  private final TikTokOpenApiClient api;
  private final TikTokConnectionRepository connections;
  private final SiteRepository sites;
  private final AuthSupport auth;

  public TikTokOAuthService(
      TikTokProperties props,
      TikTokOpenApiClient api,
      TikTokConnectionRepository connections,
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
    if (!props.configured()) {
      throw new IllegalArgumentException(
          "Chưa cấu hình TIKTOK_APP_KEY / TIKTOK_APP_SECRET / TIKTOK_SERVICE_ID trong backend/.env");
    }
    Site site = requireOwnedSite(siteSlug);
    User user = auth.requireUser();
    String state = encodeState(site.getId(), user.getId());
    String url = api.buildAuthorizeUrl(state);
    return new AuthorizeResult(url, state);
  }

  @Transactional
  public TikTokConnectionDto completeOAuth(String siteSlug, String code, String state) {
    Site site = requireOwnedSite(siteSlug);
    decodeState(state, site.getId(), auth.requireUser().getId());

    TokenPair tokens = api.exchangeToken(code);
    if (tokens.accessToken().isBlank()) {
      throw new IllegalArgumentException("TikTok không trả access_token");
    }

    List<AuthorizedShop> shops = api.listAuthorizedShops(tokens.accessToken());
    if (shops.isEmpty()) {
      throw new IllegalArgumentException("TikTok không trả shop nào — kiểm tra quyền app");
    }
    AuthorizedShop shop = shops.get(0);

    TikTokConnection conn =
        connections.findBySiteId(site.getId()).orElseGet(
            () -> {
              TikTokConnection c = new TikTokConnection();
              c.setSite(site);
              return c;
            });
    conn.setShopId(shop.shopId());
    conn.setShopCipher(shop.shopCipher());
    conn.setShopName(shop.shopName());
    conn.setShopRegion(shop.region());
    conn.setAccessToken(tokens.accessToken());
    conn.setRefreshToken(tokens.refreshToken());
    conn.setAccessTokenExpiresAt(resolveExpiry(tokens.accessTokenExpireIn()));
    connections.save(conn);
    return toDto(conn);
  }

  @Transactional(readOnly = true)
  public TikTokConnectionDto getConnection(String siteSlug) {
    Site site = requireOwnedSite(siteSlug);
    return connections.findBySiteId(site.getId()).map(this::toDto).orElse(null);
  }

  @Transactional
  public void disconnect(String siteSlug) {
    Site site = requireOwnedSite(siteSlug);
    connections.deleteBySiteId(site.getId());
  }

  @Transactional
  public TikTokConnection requireFreshConnection(Site site) {
    TikTokConnection conn =
        connections
            .findBySiteId(site.getId())
            .orElseThrow(
                () ->
                    new IllegalArgumentException(
                        "Shop chưa kết nối TikTok Shop. Bấm Kết nối TikTok trước."));
    if (conn.getAccessTokenExpiresAt().isBefore(Instant.now().plusSeconds(120))) {
      TokenPair refreshed = api.refreshToken(conn.getRefreshToken());
      conn.setAccessToken(refreshed.accessToken());
      conn.setRefreshToken(refreshed.refreshToken());
      conn.setAccessTokenExpiresAt(resolveExpiry(refreshed.accessTokenExpireIn()));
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

  private TikTokConnectionDto toDto(TikTokConnection c) {
    return new TikTokConnectionDto(
        c.getShopId(),
        c.getShopCipher(),
        c.getShopName(),
        c.getShopRegion(),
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
