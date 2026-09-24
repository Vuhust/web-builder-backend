package com.sitebuilder.backend.web;

import com.sitebuilder.backend.domain.Page;
import com.sitebuilder.backend.service.SitePageService;
import com.sitebuilder.backend.web.dto.Dtos;
import com.sitebuilder.backend.web.dto.Dtos.PageDetail;
import com.sitebuilder.backend.web.dto.Dtos.PageMeta;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pages")
public class PagesController {

  private final SitePageService service;

  public PagesController(SitePageService service) {
    this.service = service;
  }

  @GetMapping
  public ResponseEntity<?> list(@RequestParam(required = false) String site) {
    if (site == null || site.isBlank()) {
      return ResponseEntity.badRequest().body(ApiResponse.fail("Missing ?site="));
    }
    try {
      List<Page> entities = service.listPageEntities(site);
      List<PageMeta> metas = service.listPageMetas(site);
      return ResponseEntity.ok(
          Dtos.PagesListResponse.of(
              site,
              metas,
              service.buildNavTree(site, entities),
              service.getSiteTheme(site)));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.fail(e.getMessage()));
    }
  }

  @PostMapping
  public ResponseEntity<ApiResponse<PageMeta>> create(
      @RequestParam String site, @RequestBody Map<String, Object> body) {
    try {
      return ResponseEntity.ok(ApiResponse.ok(service.createPage(site, body)));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
    }
  }

  @PatchMapping
  public ResponseEntity<ApiResponse<?>> reorder(
      @RequestParam String site, @RequestBody Map<String, Object> body) {
    try {
      Object order = body.get("order");
      if (!(order instanceof List<?> list)) {
        return ResponseEntity.badRequest().body(ApiResponse.fail("order must be string[]"));
      }
      service.reorder(site, list.stream().map(String::valueOf).toList());
      return ResponseEntity.ok(ApiResponse.ok(service.listPageMetas(site)));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
    }
  }

  @GetMapping("/{slug}")
  public ResponseEntity<ApiResponse<PageDetail>> get(
      @PathVariable String slug, @RequestParam String site) {
    try {
      return ResponseEntity.ok(ApiResponse.ok(service.getPage(site, slug)));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.fail(e.getMessage()));
    }
  }

  @PutMapping("/{slug}")
  public ResponseEntity<ApiResponse<PageDetail>> put(
      @PathVariable String slug, @RequestParam String site, @RequestBody Map<String, Object> body) {
    try {
      return ResponseEntity.ok(ApiResponse.ok(service.savePage(site, slug, body)));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.fail(e.getMessage()));
    }
  }

  @PatchMapping("/{slug}")
  public ResponseEntity<ApiResponse<PageMeta>> patch(
      @PathVariable String slug, @RequestParam String site, @RequestBody Map<String, Object> body) {
    try {
      return ResponseEntity.ok(ApiResponse.ok(service.updatePageMeta(site, slug, body)));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.fail(e.getMessage()));
    }
  }

  @DeleteMapping("/{slug}")
  public ResponseEntity<ApiResponse<Void>> delete(
      @PathVariable String slug, @RequestParam String site) {
    try {
      service.deletePage(site, slug);
      return ResponseEntity.ok(ApiResponse.ok(null));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(ApiResponse.fail(e.getMessage()));
    }
  }
}
