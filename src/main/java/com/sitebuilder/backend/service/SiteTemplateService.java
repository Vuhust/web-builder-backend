package com.sitebuilder.backend.service;

import com.sitebuilder.backend.domain.SiteTemplate;
import com.sitebuilder.backend.repository.SiteTemplateRepository;
import com.sitebuilder.backend.service.templates.TemplateCatalog;
import com.sitebuilder.backend.service.templates.TemplateSlugAliases;
import com.sitebuilder.backend.web.dto.Dtos.SiteTheme;
import com.sitebuilder.backend.web.dto.Dtos.SiteTemplateDetail;
import com.sitebuilder.backend.web.dto.Dtos.SiteTemplateItem;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Service
public class SiteTemplateService {

  private final SiteTemplateRepository templates;
  private final ObjectMapper mapper;

  public SiteTemplateService(SiteTemplateRepository templates, ObjectMapper mapper) {
    this.templates = templates;
    this.mapper = mapper;
  }

  @Transactional(readOnly = true)
  public List<SiteTemplateItem> listPublishedFree() {
    return templates.findByPublishedTrueAndFreeTrueOrderByPublishedAtDesc().stream()
        .map(this::toItem)
        .toList();
  }

  @Transactional(readOnly = true)
  public SiteTemplateDetail getPublished(String slug) {
    String resolved = TemplateSlugAliases.resolve(slug);
    SiteTemplate t =
        templates
            .findBySlug(resolved)
            .filter(SiteTemplate::isPublished)
            .orElseThrow(() -> new IllegalArgumentException("Template không tồn tại"));
    return toDetail(t);
  }

  @Transactional(readOnly = true)
  public SiteTemplate requirePublished(String slug) {
    String resolved = TemplateSlugAliases.resolve(slug);
    return templates
        .findBySlug(resolved)
        .filter(SiteTemplate::isPublished)
        .orElseThrow(() -> new IllegalArgumentException("Template không tồn tại hoặc chưa publish"));
  }

  /** Suggested theme for gallery preview / create-site defaults. */
  public static SiteTheme themePresetFor(String templateSlug) {
    return TemplateCatalog.themeFor(templateSlug);
  }

  private SiteTemplateItem toItem(SiteTemplate t) {
    List<Map<String, Object>> pages = parsePages(t.getSnapshotPages());
    String navMode = navMode(pages);
    return new SiteTemplateItem(
        t.getSlug(),
        t.getName(),
        t.getDescription() == null ? "" : t.getDescription(),
        t.getThumbnailUrl(),
        t.getPreviewUrl(),
        t.isFree(),
        themePresetFor(t.getSlug()),
        layoutFormKey(t.getSlug()),
        TemplateCatalog.formLabelFor(t.getSlug()),
        navMode,
        navModeLabel(navMode),
        homePreviewData(pages));
  }

  private SiteTemplateDetail toDetail(SiteTemplate t) {
    List<Map<String, Object>> pages = parsePages(t.getSnapshotPages());
    String navMode = navMode(pages);
    return new SiteTemplateDetail(
        t.getSlug(),
        t.getName(),
        t.getDescription() == null ? "" : t.getDescription(),
        t.getThumbnailUrl(),
        t.getPreviewUrl(),
        t.isFree(),
        themePresetFor(t.getSlug()),
        layoutFormKey(t.getSlug()),
        TemplateCatalog.formLabelFor(t.getSlug()),
        navMode,
        navModeLabel(navMode),
        pages);
  }

  static String navMode(List<Map<String, Object>> pages) {
    boolean anyHomeSection =
        pages.stream().anyMatch(p -> Boolean.TRUE.equals(p.get("isHomeSection")));
    if (anyHomeSection) {
      return "one-page";
    }
    long topLevel =
        pages.stream()
            .filter(
                p ->
                    !Boolean.TRUE.equals(p.get("isSection"))
                        && !Boolean.TRUE.equals(p.get("isHomeSection")))
            .count();
    if (topLevel <= 1) {
      return "single-page";
    }
    return "multi-page";
  }

  static String navModeLabel(String navMode) {
    return switch (navMode) {
      case "one-page" -> "One-page scroll";
      case "multi-page" -> "Multi-page";
      default -> "Single page";
    };
  }

  private static String layoutFormKey(String slug) {
    var form = TemplateCatalog.formFor(slug);
    return form == null ? "" : form.name();
  }

  @SuppressWarnings("unchecked")
  private Map<String, Object> homePreviewData(List<Map<String, Object>> pages) {
    for (Map<String, Object> page : pages) {
      if (Boolean.TRUE.equals(page.get("isHome"))) {
        Object data = page.get("data");
        if (data instanceof Map<?, ?> map) {
          return (Map<String, Object>) map;
        }
      }
    }
    if (!pages.isEmpty()) {
      Object data = pages.get(0).get("data");
      if (data instanceof Map<?, ?> map) {
        return (Map<String, Object>) map;
      }
    }
    return Map.of();
  }

  List<Map<String, Object>> parsePages(String snapshotPages) {
    try {
      List<Map<String, Object>> pages =
          mapper.readValue(snapshotPages, new TypeReference<List<Map<String, Object>>>() {});
      return pages == null ? List.of() : pages;
    } catch (Exception e) {
      return List.of();
    }
  }

  String writePageData(Object data) {
    if (data == null) {
      return "{}";
    }
    if (data instanceof String s) {
      return s.isBlank() ? "{}" : s;
    }
    try {
      return mapper.writeValueAsString(data);
    } catch (Exception e) {
      return "{}";
    }
  }
}
