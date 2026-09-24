package com.sitebuilder.backend.web;

import com.sitebuilder.backend.service.ShopeeOAuthService;
import com.sitebuilder.backend.service.ShopeeOAuthService.AuthorizeResult;
import com.sitebuilder.backend.web.dto.Dtos.ShopeeConnectionDto;
import com.sitebuilder.backend.web.dto.Dtos.ShopeeOAuthCompleteRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shopee")
public class ShopeeOAuthController {

  private final ShopeeOAuthService oauth;

  public ShopeeOAuthController(ShopeeOAuthService oauth) {
    this.oauth = oauth;
  }

  @GetMapping("/oauth/url")
  public ResponseEntity<ApiResponse<AuthorizeResult>> authorizeUrl(@RequestParam String siteSlug) {
    try {
      return ResponseEntity.ok(ApiResponse.ok(oauth.buildAuthorizeUrl(siteSlug)));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
    }
  }

  @PostMapping("/oauth/complete")
  public ResponseEntity<ApiResponse<ShopeeConnectionDto>> complete(
      @RequestBody ShopeeOAuthCompleteRequest body) {
    try {
      ShopeeConnectionDto conn =
          oauth.completeOAuth(body.siteSlug(), body.code(), body.shopId(), body.state());
      return ResponseEntity.ok(ApiResponse.ok(conn));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
    }
  }

  @GetMapping("/connection")
  public ResponseEntity<ApiResponse<ShopeeConnectionDto>> connection(@RequestParam String siteSlug) {
    try {
      ShopeeConnectionDto conn = oauth.getConnection(siteSlug);
      return ResponseEntity.ok(ApiResponse.ok(conn));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
    }
  }

  @DeleteMapping("/connection")
  public ResponseEntity<ApiResponse<Void>> disconnect(@RequestParam String siteSlug) {
    try {
      oauth.disconnect(siteSlug);
      return ResponseEntity.ok(ApiResponse.ok(null));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
    }
  }
}
