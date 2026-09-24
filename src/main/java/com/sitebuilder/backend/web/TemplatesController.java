package com.sitebuilder.backend.web;

import com.sitebuilder.backend.service.SiteTemplateService;
import com.sitebuilder.backend.web.dto.Dtos.SiteTemplateDetail;
import com.sitebuilder.backend.web.dto.Dtos.SiteTemplateItem;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/templates")
public class TemplatesController {

  private final SiteTemplateService templates;

  public TemplatesController(SiteTemplateService templates) {
    this.templates = templates;
  }

  @GetMapping
  public ApiResponse<List<SiteTemplateItem>> list() {
    return ApiResponse.ok(templates.listPublishedFree());
  }

  @GetMapping("/{slug}")
  public ResponseEntity<ApiResponse<SiteTemplateDetail>> get(@PathVariable String slug) {
    try {
      return ResponseEntity.ok(ApiResponse.ok(templates.getPublished(slug)));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.fail(e.getMessage()));
    }
  }
}
