package com.sitebuilder.backend.web;

import com.sitebuilder.backend.service.ShopeeImportService;
import com.sitebuilder.backend.service.TikTokImportService;
import com.sitebuilder.backend.web.dto.Dtos.ImportJobDto;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/import")
public class ImportController {

  private final ShopeeImportService importService;
  private final TikTokImportService tiktokImportService;

  public ImportController(ShopeeImportService importService, TikTokImportService tiktokImportService) {
    this.importService = importService;
    this.tiktokImportService = tiktokImportService;
  }

  /** Sync products from linked Shopee Open Platform shop. */
  @PostMapping("/shopee-sync")
  public ResponseEntity<ApiResponse<ImportJobDto>> syncShop(@RequestBody Map<String, Object> body) {
    try {
      String siteSlug = String.valueOf(body.getOrDefault("siteSlug", ""));
      ImportJobDto job = importService.startShopSync(siteSlug);
      return ResponseEntity.ok(ApiResponse.ok(job));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
    }
  }

  /** Sync products via buyer session cookies (shopee.vn). */
  @PostMapping("/shopee-buyer-sync")
  public ResponseEntity<ApiResponse<ImportJobDto>> syncBuyer(@RequestBody Map<String, Object> body) {
    try {
      String siteSlug = String.valueOf(body.getOrDefault("siteSlug", ""));
      String buyerCookies = body.get("buyerCookies") != null ? String.valueOf(body.get("buyerCookies")) : null;
      String shopUsername = body.get("shopUsername") != null ? String.valueOf(body.get("shopUsername")) : null;
      ImportJobDto job = importService.startBuyerSync(siteSlug, buyerCookies, shopUsername);
      return ResponseEntity.ok(ApiResponse.ok(job));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
    }
  }

  /** Validate buyer cookies before sync. */
  @PostMapping("/shopee-buyer-test")
  public ResponseEntity<ApiResponse<Map<String, Object>>> testBuyer(@RequestBody Map<String, Object> body) {
    try {
      String buyerCookies = body.get("buyerCookies") != null ? String.valueOf(body.get("buyerCookies")) : null;
      String shopUsername = body.get("shopUsername") != null ? String.valueOf(body.get("shopUsername")) : null;
      return ResponseEntity.ok(ApiResponse.ok(importService.testBuyerCookies(buyerCookies, shopUsername)));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
    }
  }

  /** Sync products via Seller Centre session cookies. */
  @PostMapping("/shopee-seller-sync")
  public ResponseEntity<ApiResponse<ImportJobDto>> syncSeller(@RequestBody Map<String, Object> body) {
    try {
      String siteSlug = String.valueOf(body.getOrDefault("siteSlug", ""));
      String sellerCookies = body.get("sellerCookies") != null ? String.valueOf(body.get("sellerCookies")) : null;
      ImportJobDto job = importService.startSellerSync(siteSlug, sellerCookies);
      return ResponseEntity.ok(ApiResponse.ok(job));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
    }
  }

  /** Validate seller cookies before sync. */
  @PostMapping("/shopee-seller-test")
  public ResponseEntity<ApiResponse<Map<String, Object>>> testSeller(@RequestBody Map<String, Object> body) {
    try {
      String sellerCookies = body.get("sellerCookies") != null ? String.valueOf(body.get("sellerCookies")) : null;
      return ResponseEntity.ok(ApiResponse.ok(importService.testSellerCookies(sellerCookies)));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
    }
  }

  /** Sync products from linked TikTok Shop. */
  @PostMapping("/tiktok-sync")
  public ResponseEntity<ApiResponse<ImportJobDto>> syncTikTok(@RequestBody Map<String, Object> body) {
    try {
      String siteSlug = String.valueOf(body.getOrDefault("siteSlug", ""));
      ImportJobDto job = tiktokImportService.startShopSync(siteSlug);
      return ResponseEntity.ok(ApiResponse.ok(job));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
    }
  }

  @GetMapping("/jobs/{jobId}")
  public ResponseEntity<ApiResponse<ImportJobDto>> jobStatus(@PathVariable UUID jobId) {
    try {
      return ResponseEntity.ok(ApiResponse.ok(importService.getJob(jobId)));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.notFound().build();
    }
  }
}
