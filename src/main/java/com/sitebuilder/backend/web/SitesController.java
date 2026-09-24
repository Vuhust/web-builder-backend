package com.sitebuilder.backend.web;

import com.sitebuilder.backend.service.SitePageService;
import com.sitebuilder.backend.web.dto.Dtos.SiteItem;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sites")
public class SitesController {

  private final SitePageService service;

  public SitesController(SitePageService service) {
    this.service = service;
  }

  @GetMapping
  public ApiResponse<List<SiteItem>> list() {
    return ApiResponse.ok(service.listSites());
  }

  @PostMapping
  public ResponseEntity<ApiResponse<SiteItem>> create(@RequestBody Map<String, Object> body) {
    try {
      SiteItem item =
          service.createSite(
              String.valueOf(body.getOrDefault("slug", "")),
              String.valueOf(body.getOrDefault("name", "")),
              body.get("templateSlug") == null
                  ? null
                  : String.valueOf(body.get("templateSlug")));
      return ResponseEntity.ok(ApiResponse.ok(item));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
    }
  }

  @PatchMapping("/{slug}")
  public ResponseEntity<ApiResponse<SiteItem>> update(
      @PathVariable String slug, @RequestBody Map<String, Object> body) {
    try {
      Object name = body.get("name");
      Object primary = body.get("themePrimary");
      Object accent = body.get("themeAccent");
      Object font = body.get("themeFont");
      SiteItem item =
          service.updateSite(
              slug,
              name == null ? null : String.valueOf(name),
              primary == null ? null : String.valueOf(primary),
              accent == null ? null : String.valueOf(accent),
              font == null ? null : String.valueOf(font));
      return ResponseEntity.ok(ApiResponse.ok(item));
    } catch (IllegalArgumentException e) {
      String msg = e.getMessage() == null ? "" : e.getMessage();
      if (msg.contains("không tồn tại") || msg.contains("Website")) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.fail(msg));
      }
      return ResponseEntity.badRequest().body(ApiResponse.fail(msg));
    }
  }

  @DeleteMapping("/{slug}")
  public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String slug) {
    try {
      service.deleteSite(slug);
      return ResponseEntity.ok(ApiResponse.ok(null));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
    }
  }
}
