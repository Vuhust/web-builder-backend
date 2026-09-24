package com.sitebuilder.backend.web.dto;

import java.util.List;
import java.util.Map;

public final class Dtos {
  private Dtos() {}

  public record SiteItem(
      String slug,
      String name,
      String createdAt,
      long pageCount,
      String homePath,
      String pagesAdminPath,
      SiteTheme theme) {}

  public record SiteTheme(String primary, String accent, String font) {
    public static SiteTheme defaults() {
      return new SiteTheme("#ec4899", "#2563eb", "inter");
    }

    public static SiteTheme from(String primary, String accent, String font) {
      return new SiteTheme(
          blank(primary, "#ec4899"),
          blank(accent, "#2563eb"),
          blank(font, "inter"));
    }

    private static String blank(String v, String fallback) {
      return v == null || v.isBlank() ? fallback : v.trim();
    }
  }

  public record PageMeta(
      String siteSlug,
      String slug,
      String title,
      String menuLabel,
      boolean enabled,
      boolean showInNav,
      int sortOrder,
      String parentSlug,
      boolean isSection,
      boolean isHomeSection,
      boolean isHome,
      String updatedAt,
      String kind,
      String publicPath,
      String editPath,
      String previewPath,
      SiteTheme theme) {}

  /** Content block on Home for one-page sites. */
  public record HomeSectionBlock(
      String slug, String title, String menuLabel, Object data) {}

  public record PageDetail(
      String siteSlug,
      String slug,
      String title,
      String menuLabel,
      boolean enabled,
      boolean showInNav,
      int sortOrder,
      String parentSlug,
      boolean isSection,
      boolean isHomeSection,
      boolean isHome,
      Object data,
      String updatedAt,
      String publicPath,
      SiteTheme theme,
      List<HomeSectionBlock> homeSections) {}

  public record TemplateOpt(String id, String label, String description) {}

  /** Public gallery card for a site template. */
  public record SiteTemplateItem(
      String slug,
      String name,
      String description,
      String thumbnailUrl,
      String previewUrl,
      boolean free,
      SiteTheme theme,
      String layoutForm,
      String layoutFormLabel,
      String navMode,
      String navModeLabel,
      Map<String, Object> homePreview) {}

  /** Public template detail including pages for preview render. */
  public record SiteTemplateDetail(
      String slug,
      String name,
      String description,
      String thumbnailUrl,
      String previewUrl,
      boolean free,
      SiteTheme theme,
      String layoutForm,
      String layoutFormLabel,
      String navMode,
      String navModeLabel,
      List<Map<String, Object>> pages) {}

  public record PagesListResponse(
      List<PageMeta> data,
      String siteSlug,
      List<Map<String, Object>> navTree,
      List<TemplateOpt> templates,
      SiteTheme theme,
      boolean success) {
    public static PagesListResponse of(
        String siteSlug,
        List<PageMeta> pages,
        List<Map<String, Object>> navTree,
        SiteTheme theme) {
      return new PagesListResponse(
          pages,
          siteSlug,
          navTree,
          List.of(
              new TemplateOpt("blank", "Trống", "Canvas trống"),
              new TemplateOpt("default", "Mặc định", "Hero + Text + CTA"),
              new TemplateOpt("landing", "Landing", "Hero + TextBox + CTA"),
              new TemplateOpt("two-column", "2 cột", "Heading + Columns")),
          theme == null ? SiteTheme.defaults() : theme,
          true);
    }
  }

  public record ProductListItemDto(
      String slug,
      String name,
      long priceMinor,
      String currency,
      int stock,
      String thumbnailUrl,
      String shopeeUrl,
      String status) {}

  public record ProductImageDto(String url, int sortOrder) {}

  public record ProductVariantDto(
      String id, String name, String sku, long priceMinor, int stock, int sortOrder) {}

  public record ProductDetailDto(
      String slug,
      String name,
      String description,
      long priceMinor,
      String currency,
      int stock,
      List<ProductImageDto> images,
      List<ProductVariantDto> variants,
      String shopeeUrl,
      Long shopeeItemId,
      String updatedAt) {}

  public record ImportJobDto(
      String id,
      String sourceType,
      String sourceUrl,
      String status,
      int totalItems,
      int processedItems,
      int importedItems,
      int failedItems,
      String message,
      String logText,
      String createdAt,
      String updatedAt) {}

  public record ShopeeConnectionDto(
      long shopId, String shopName, String accessTokenExpiresAt, String updatedAt) {}

  public record ShopeeOAuthCompleteRequest(
      String siteSlug, String code, long shopId, String state) {}

  public record TikTokConnectionDto(
      String shopId,
      String shopCipher,
      String shopName,
      String shopRegion,
      String accessTokenExpiresAt,
      String updatedAt) {}

  public record TikTokOAuthCompleteRequest(String siteSlug, String code, String state) {}
}
