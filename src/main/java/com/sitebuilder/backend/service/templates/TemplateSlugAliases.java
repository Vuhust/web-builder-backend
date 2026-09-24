package com.sitebuilder.backend.service.templates;

import java.util.Map;

/** Maps retired template slugs to their canonical replacement (1 form = 1 template). */
public final class TemplateSlugAliases {

  private TemplateSlugAliases() {}

  private static final Map<String, String> ALIASES =
      Map.ofEntries(
          Map.entry("landing-studio", "agency-creative"),
          Map.entry("saas-hr", "saas-b2b"),
          Map.entry("fintech-wallet", "saas-b2b"),
          Map.entry("coworking-space", "saas-b2b"),
          Map.entry("cleaning-service", "saas-b2b"),
          Map.entry("insurance-agency", "saas-b2b"),
          Map.entry("shop-gadget", "two-column-shop"),
          Map.entry("shop-kids", "two-column-shop"),
          Map.entry("shop-organic", "two-column-shop"),
          Map.entry("pet-care", "two-column-shop"),
          Map.entry("bakery-shop", "two-column-shop"),
          Map.entry("shop-jewelry", "shop-beauty"),
          Map.entry("shop-coffee", "shop-beauty"),
          Map.entry("architecture-studio", "business-corp"),
          Map.entry("consulting-biz", "business-corp"),
          Map.entry("realestate-agency", "business-corp"),
          Map.entry("education-school", "business-corp"),
          Map.entry("construction-build", "business-corp"),
          Map.entry("accounting-firm", "agency-marketing"),
          Map.entry("logistics-freight", "agency-marketing"),
          Map.entry("interior-design", "portfolio-designer"),
          Map.entry("music-artist", "portfolio-designer"),
          Map.entry("clinic-medical", "clinic-dental"),
          Map.entry("yoga-studio", "fitness-gym"),
          Map.entry("salon-hair", "spa-wellness"));

  public static String resolve(String slug) {
    if (slug == null || slug.isBlank()) {
      return slug;
    }
    return ALIASES.getOrDefault(slug.trim(), slug.trim());
  }

  public static boolean isAlias(String slug) {
    return slug != null && ALIASES.containsKey(slug.trim());
  }
}
