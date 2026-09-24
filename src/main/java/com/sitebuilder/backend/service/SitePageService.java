package com.sitebuilder.backend.service;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import com.sitebuilder.backend.domain.Page;
import com.sitebuilder.backend.domain.Site;
import com.sitebuilder.backend.domain.SiteStatus;
import com.sitebuilder.backend.domain.SiteTemplate;
import com.sitebuilder.backend.domain.User;
import com.sitebuilder.backend.repository.PageRepository;
import com.sitebuilder.backend.repository.SiteRepository;
import com.sitebuilder.backend.security.AuthSupport;
import com.sitebuilder.backend.web.dto.Dtos;
import com.sitebuilder.backend.web.dto.Dtos.PageDetail;
import com.sitebuilder.backend.web.dto.Dtos.PageMeta;
import com.sitebuilder.backend.web.dto.Dtos.SiteItem;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SitePageService {

  private final SiteRepository sites;
  private final PageRepository pages;
  private final AuthSupport authSupport;
  private final ObjectMapper mapper;
  private final SiteTemplateService templateService;

  public SitePageService(
      SiteRepository sites,
      PageRepository pages,
      AuthSupport authSupport,
      ObjectMapper mapper,
      SiteTemplateService templateService) {
    this.sites = sites;
    this.pages = pages;
    this.authSupport = authSupport;
    this.mapper = mapper;
    this.templateService = templateService;
  }

  @Transactional(readOnly = true)
  public List<SiteItem> listSites() {
    User user = authSupport.requireUser();
    var stream =
        authSupport.isAdmin()
            ? sites.findAll().stream()
            : sites.findByOwnerIdOrderByCreatedAtAsc(user.getId()).stream();
    return stream.sorted(Comparator.comparing(Site::getCreatedAt)).map(this::toSiteItem).toList();
  }

  @Transactional
  public SiteItem createSite(String slug, String name, String templateSlug) {
    String s = normalizeSlug(slug);
    if (s.isEmpty()) {
      throw new IllegalArgumentException("Slug không được để trống");
    }
    if (s.length() < 2) {
      throw new IllegalArgumentException("Slug tối thiểu 2 ký tự (a-z, 0-9, dấu gạch ngang)");
    }
    if (s.length() > 64 || !s.matches("^[a-z0-9]+(?:-[a-z0-9]+)*$")) {
      throw new IllegalArgumentException("Slug web không hợp lệ (a-z, 0-9, dấu gạch ngang)");
    }
    if (sites.existsBySlug(s)) {
      throw new IllegalArgumentException("Slug web đã tồn tại");
    }
    User owner = authSupport.requireUser();
    Site site = new Site();
    site.setOwner(owner);
    site.setSlug(s);
    site.setName(name == null || name.isBlank() ? s : name.trim());
    site.setStatus(SiteStatus.DRAFT);

    SiteTemplate template = null;
    if (templateSlug != null && !templateSlug.isBlank()) {
      template = templateService.requirePublished(templateSlug.trim());
      site.setTemplate(template);
      applyTemplateThemeDefaults(site, template.getSlug());
    }
    sites.save(site);

    if (template != null) {
      cloneSnapshotPages(site, template.getSnapshotPages());
    } else {
      Page home = new Page();
      home.setSite(site);
      home.setSlug("home");
      home.setTitle("Trang chủ");
      home.setMenuLabel("Trang chủ");
      home.setEnabled(true);
      home.setShowInNav(true);
      home.setSortOrder(10);
      home.setHome(true);
      home.setData(DevDataSeeder.defaultHomeData("Trang chủ"));
      copyThemeOntoPage(home, themeOf(site));
      pages.save(home);
    }

    return toSiteItem(site);
  }

  private void cloneSnapshotPages(Site site, String snapshotPages) {
    List<Map<String, Object>> items = templateService.parsePages(snapshotPages);
    Dtos.SiteTheme siteTheme = themeOf(site);
    if (items.isEmpty()) {
      Page home = new Page();
      home.setSite(site);
      home.setSlug("home");
      home.setTitle("Trang chủ");
      home.setMenuLabel("Trang chủ");
      home.setEnabled(true);
      home.setShowInNav(true);
      home.setSortOrder(10);
      home.setHome(true);
      home.setData(DevDataSeeder.defaultHomeData("Trang chủ"));
      copyThemeOntoPage(home, siteTheme);
      pages.save(home);
      return;
    }
    int order = 10;
    boolean anyHome = false;
    Page first = null;
    for (Map<String, Object> item : items) {
      Page page = new Page();
      page.setSite(site);
      String rawSlug = String.valueOf(item.getOrDefault("slug", "page-" + order));
      String pageSlug = normalizeSlug(rawSlug);
      page.setSlug(pageSlug.isEmpty() ? "page-" + order : pageSlug);
      page.setTitle(String.valueOf(item.getOrDefault("title", page.getSlug())));
      page.setMenuLabel(String.valueOf(item.getOrDefault("menuLabel", page.getTitle())));
      page.setEnabled(asBool(item.get("enabled"), true));
      page.setShowInNav(asBool(item.get("showInNav"), true));
      page.setSortOrder(asInt(item.get("sortOrder"), order));
      page.setSection(asBool(item.get("isSection"), false));
      boolean isHomeSection = asBool(item.get("isHomeSection"), false);
      page.setHomeSection(isHomeSection);
      boolean isHome = asBool(item.get("isHome"), false) && !isHomeSection;
      page.setHome(isHome);
      if (isHomeSection) {
        page.setEnabled(true);
        page.setParent(null);
      }
      if (isHome) {
        anyHome = true;
      }
      page.setData(templateService.writePageData(item.get("data")));
      // Per-page theme (own copy — editable later without affecting other pages)
      if (item.get("themePrimary") != null || item.get("themeAccent") != null || item.get("themeFont") != null) {
        applyPageThemeFromBody(page, item);
      } else {
        copyThemeOntoPage(page, siteTheme);
      }
      pages.save(page);
      if (first == null) {
        first = page;
      }
      order += 10;
    }
    if (!anyHome && first != null) {
      first.setHome(true);
      pages.save(first);
    }
  }

  private static boolean asBool(Object v, boolean fallback) {
    if (v instanceof Boolean b) {
      return b;
    }
    if (v == null) {
      return fallback;
    }
    return Boolean.parseBoolean(String.valueOf(v));
  }

  private static int asInt(Object v, int fallback) {
    if (v instanceof Number n) {
      return n.intValue();
    }
    if (v == null) {
      return fallback;
    }
    try {
      return Integer.parseInt(String.valueOf(v));
    } catch (NumberFormatException e) {
      return fallback;
    }
  }

  @Transactional
  public SiteItem updateSite(String slug, String name, String primary, String accent, String font) {
    Site site = requireSite(slug);
    assertCanManage(site);
    if (name != null && !name.isBlank()) {
      site.setName(name.trim());
    }
    if (primary != null && !primary.isBlank()) {
      site.setThemePrimary(normalizeHex(primary));
    }
    if (accent != null && !accent.isBlank()) {
      site.setThemeAccent(normalizeHex(accent));
    }
    if (font != null && !font.isBlank()) {
      site.setThemeFont(normalizeFont(font));
    }
    return toSiteItem(sites.save(site));
  }

  @Transactional(readOnly = true)
  public Dtos.SiteTheme getSiteTheme(String siteSlug) {
    Site site = requireSite(siteSlug);
    return themeOf(site);
  }

  @Transactional
  public void deleteSite(String slug) {
    if ("default".equals(slug)) {
      throw new IllegalArgumentException("Không thể xóa website mặc định");
    }
    Site site = requireSite(slug);
    assertCanManage(site);
    pages.findBySiteIdOrderBySortOrderAscTitleAsc(site.getId()).forEach(pages::delete);
    sites.delete(site);
  }

  @Transactional(readOnly = true)
  public List<Page> listPageEntities(String siteSlug) {
    Site site = requireSite(siteSlug);
    ensureHome(site);
    return pages.findBySiteIdOrderBySortOrderAscTitleAsc(site.getId());
  }

  @Transactional(readOnly = true)
  public List<PageMeta> listPageMetas(String siteSlug) {
    List<Page> all = listPageEntities(siteSlug);
    return all.stream().map(p -> toMeta(siteSlug, p, all)).toList();
  }

  @Transactional(readOnly = true)
  public PageDetail getPage(String siteSlug, String slug) {
    Site site = requireSite(siteSlug);
    if ("home".equals(slug)) {
      ensureHome(site);
    }
    Page page =
        pages
            .findBySiteIdAndSlug(site.getId(), slug)
            .orElseThrow(() -> new IllegalArgumentException("Page not found"));
    List<Page> all = pages.findBySiteIdOrderBySortOrderAscTitleAsc(site.getId());
    return toDetail(siteSlug, page, all);
  }

  @Transactional
  public PageDetail savePage(String siteSlug, String slug, Map<String, Object> body) {
    Site site = requireSite(siteSlug);
    assertCanManage(site);
    Page page =
        pages
            .findBySiteIdAndSlug(site.getId(), slug)
            .orElseThrow(() -> new IllegalArgumentException("Page not found: " + siteSlug + "/" + slug));

    Object data = body.get("data");
    if (data == null) {
      throw new IllegalArgumentException("Invalid Puck data");
    }
    try {
      String json = mapper.writeValueAsString(data);
      @SuppressWarnings("unchecked")
      Map<String, Object> parsed = mapper.readValue(json, Map.class);
      Object content = parsed.get("content");
      if (!(content instanceof List<?>)) {
        throw new IllegalArgumentException("Invalid Puck data");
      }
      page.setData(json);
    } catch (IllegalArgumentException e) {
      throw e;
    } catch (Exception e) {
      throw new IllegalArgumentException("Invalid Puck data");
    }

    if (body.get("title") instanceof String t) page.setTitle(t);
    if (body.get("menuLabel") instanceof String m) page.setMenuLabel(m);
    if (body.get("enabled") instanceof Boolean e) page.setEnabled(e);
    if (body.get("showInNav") instanceof Boolean s) page.setShowInNav(s);
    if (body.get("sortOrder") instanceof Number n) page.setSortOrder(n.intValue());
    applyPageThemeFromBody(page, body);

    pages.save(page);
    List<Page> all = pages.findBySiteIdOrderBySortOrderAscTitleAsc(site.getId());
    return toDetail(siteSlug, page, all);
  }

  @Transactional
  public PageMeta updatePageMeta(String siteSlug, String slug, Map<String, Object> body) {
    Site site = requireSite(siteSlug);
    assertCanManage(site);
    Page page =
        pages
            .findBySiteIdAndSlug(site.getId(), slug)
            .orElseThrow(() -> new IllegalArgumentException("Page not found"));

    if (body.get("title") instanceof String t) page.setTitle(t);
    if (body.get("menuLabel") instanceof String m) page.setMenuLabel(m);
    if (body.get("enabled") instanceof Boolean e) page.setEnabled(e);
    if (body.get("showInNav") instanceof Boolean s) page.setShowInNav(s);
    if (body.get("sortOrder") instanceof Number n) page.setSortOrder(n.intValue());
    if (body.containsKey("parentSlug")) {
      page.setParent(resolveParent(site, slug, (String) body.get("parentSlug")));
    }
    if (body.get("isSection") instanceof Boolean sec) {
      if (sec && page.isHomeSection()) {
        throw new IllegalArgumentException("Section one-page không thể thành nhóm menu");
      }
      page.setSection(sec);
    }
    if (body.get("isHomeSection") instanceof Boolean hs) {
      if (hs && page.isSection()) {
        throw new IllegalArgumentException("Nhóm menu không thể thành section one-page");
      }
      if (hs && page.isHome()) {
        throw new IllegalArgumentException("Trang chủ không thể là section one-page");
      }
      page.setHomeSection(hs);
      if (hs) {
        page.setParent(null);
        page.setEnabled(true);
      }
    }
    if (body.get("isHome") instanceof Boolean home && home) {
      if (page.isSection() || page.isHomeSection()) {
        throw new IllegalArgumentException("Section / nhóm menu không thể là Home");
      }
      pages.findBySiteIdOrderBySortOrderAscTitleAsc(site.getId()).stream()
          .filter(p -> p.isHome() && !p.getSlug().equals(slug))
          .forEach(
              p -> {
                p.setHome(false);
                pages.save(p);
              });
      page.setHome(true);
    }
    applyPageThemeFromBody(page, body);

    pages.save(page);
    List<Page> all = pages.findBySiteIdOrderBySortOrderAscTitleAsc(site.getId());
    return toMeta(siteSlug, page, all);
  }

  @Transactional
  public void reorder(String siteSlug, List<String> order) {
    Site site = requireSite(siteSlug);
    assertCanManage(site);
    for (int i = 0; i < order.size(); i++) {
      final int sort = (i + 1) * 10;
      pages
          .findBySiteIdAndSlug(site.getId(), order.get(i))
          .ifPresent(
              p -> {
                p.setSortOrder(sort);
                pages.save(p);
              });
    }
  }

  @Transactional
  public PageMeta createPage(String siteSlug, Map<String, Object> body) {
    Site site = requireSite(siteSlug);
    assertCanManage(site);
    String slug = String.valueOf(body.getOrDefault("slug", "")).trim().toLowerCase();
    if (!slug.matches("^[a-z0-9]+(?:-[a-z0-9]+)*$") || slug.length() < 2) {
      throw new IllegalArgumentException("Slug không hợp lệ (a-z, 0-9, dấu gạch ngang)");
    }
    if (pages.findBySiteIdAndSlug(site.getId(), slug).isPresent()) {
      throw new IllegalArgumentException("Slug đã tồn tại");
    }

    boolean isSection = Boolean.TRUE.equals(body.get("isSection"));
    boolean isHomeSection = Boolean.TRUE.equals(body.get("isHomeSection"));
    if (isSection && isHomeSection) {
      throw new IllegalArgumentException("Chọn một: nhóm menu hoặc section one-page");
    }
    String title =
        String.valueOf(
            body.getOrDefault(
                "title",
                isSection ? "Nhóm menu" : isHomeSection ? "Section" : "Trang mới"));
    String menuLabel = String.valueOf(body.getOrDefault("menuLabel", title));
    boolean enabled =
        isSection ? false : !Boolean.FALSE.equals(body.get("enabled"));
    boolean showInNav = !Boolean.FALSE.equals(body.get("showInNav"));
    String parentSlug =
        body.get("parentSlug") == null ? null : String.valueOf(body.get("parentSlug"));
    if ((isSection || isHomeSection)
        && parentSlug != null
        && !"null".equals(parentSlug)
        && !parentSlug.isBlank()) {
      throw new IllegalArgumentException(
          isHomeSection
              ? "Section one-page phải ở cấp gốc (gắn Home)"
              : "Menu section phải ở cấp gốc");
    }

    String dataJson;
    if (body.get("cloneFrom") instanceof String cloneFrom && !cloneFrom.isBlank()) {
      Page source =
          pages
              .findBySiteIdAndSlug(site.getId(), cloneFrom)
              .orElseThrow(() -> new IllegalArgumentException("Trang nguồn không tồn tại"));
      if (source.isSection()) {
        throw new IllegalArgumentException("Không clone được menu section");
      }
      dataJson = source.getData();
      if (body.get("title") == null) title = source.getTitle() + " (copy)";
      if (body.get("menuLabel") == null) menuLabel = source.getMenuLabel() + " copy";
      if (!isHomeSection && source.isHomeSection()) {
        isHomeSection = true;
      }
    } else if (isSection) {
      dataJson = "{\"root\":{\"props\":{\"title\":%s}},\"content\":[]}"
          .formatted(toJsonString(title));
    } else {
      String template = String.valueOf(body.getOrDefault("template", "default"));
      dataJson = dataForTemplate(template, title);
    }

    int nextSort =
        pages.findBySiteIdOrderBySortOrderAscTitleAsc(site.getId()).stream()
                .mapToInt(Page::getSortOrder)
                .max()
                .orElse(0)
            + 10;

    Page page = new Page();
    page.setSite(site);
    page.setSlug(slug);
    page.setTitle(title);
    page.setMenuLabel(menuLabel);
    page.setEnabled(enabled);
    page.setShowInNav(showInNav);
    page.setSortOrder(nextSort);
    page.setSection(isSection);
    page.setHomeSection(isHomeSection);
    page.setHome(false);
    page.setParent(resolveParent(site, slug, parentSlug));
    page.setData(dataJson);
    pages.save(page);

    List<Page> all = pages.findBySiteIdOrderBySortOrderAscTitleAsc(site.getId());
    return toMeta(siteSlug, page, all);
  }

  @Transactional
  public void deletePage(String siteSlug, String slug) {
    Site site = requireSite(siteSlug);
    assertCanManage(site);
    Page page =
        pages
            .findBySiteIdAndSlug(site.getId(), slug)
            .orElseThrow(() -> new IllegalArgumentException("Page not found"));
    if (page.isHome()) {
      throw new IllegalArgumentException("Không thể xóa trang chủ");
    }
    pages.findBySiteIdOrderBySortOrderAscTitleAsc(site.getId()).stream()
        .filter(p -> p.getParent() != null && slug.equals(p.getParent().getSlug()))
        .forEach(
            p -> {
              p.setParent(null);
              pages.save(p);
            });
    pages.delete(page);
  }

  @Transactional(readOnly = true)
  public List<Map<String, Object>> buildNavTree(String siteSlug, List<Page> all) {
    List<Page> nav =
        all.stream().filter(p -> p.isShowInNav() && (p.isSection() || p.isEnabled())).toList();
    Set<String> slugs = new HashSet<>();
    nav.forEach(p -> slugs.add(p.getSlug()));

    Map<String, List<Page>> childrenOf = new HashMap<>();
    List<Page> roots = new ArrayList<>();
    for (Page p : nav) {
      String parent =
          p.getParent() != null
                  && slugs.contains(p.getParent().getSlug())
                  && !p.getParent().getSlug().equals(p.getSlug())
              ? p.getParent().getSlug()
              : null;
      if (parent == null) {
        roots.add(p);
      } else {
        childrenOf.computeIfAbsent(parent, k -> new ArrayList<>()).add(p);
      }
    }
    Comparator<Page> cmp =
        Comparator.comparing(Page::isHome).reversed().thenComparingInt(Page::getSortOrder);
    roots.sort(cmp);
    childrenOf.values().forEach(list -> list.sort(cmp));

    return roots.stream().map(p -> toNavNode(siteSlug, p, all, childrenOf)).toList();
  }

  private Map<String, Object> toNavNode(
      String siteSlug, Page p, List<Page> all, Map<String, List<Page>> childrenOf) {
    Map<String, Object> node = new LinkedHashMap<>();
    node.put("slug", p.getSlug());
    node.put("menuLabel", blankTo(p.getMenuLabel(), p.getTitle(), p.getSlug()));
    node.put("publicPath", publicPath(siteSlug, p, all));
    node.put("isSection", p.isSection());
    node.put("isHomeSection", p.isHomeSection());
    List<Page> kids = childrenOf.getOrDefault(p.getSlug(), List.of());
    node.put(
        "children",
        kids.stream().map(c -> toNavNode(siteSlug, c, all, childrenOf)).toList());
    return node;
  }

  /** Original theme presets per template (not copied from third-party CSS). */
  private static void applyTemplateThemeDefaults(Site site, String templateSlug) {
    var theme = SiteTemplateService.themePresetFor(templateSlug);
    site.setThemePrimary(theme.primary());
    site.setThemeAccent(theme.accent());
    site.setThemeFont(theme.font());
  }

  private SiteItem toSiteItem(Site site) {
    long count = pages.countBySiteId(site.getId());
    return new SiteItem(
        site.getSlug(),
        site.getName(),
        site.getCreatedAt().toString(),
        count,
        "/w/" + site.getSlug(),
        "/admin/pages?site=" + site.getSlug(),
        themeOf(site));
  }

  private static Dtos.SiteTheme themeOf(Site site) {
    return Dtos.SiteTheme.from(site.getThemePrimary(), site.getThemeAccent(), site.getThemeFont());
  }

  private static String normalizeHex(String raw) {
    String v = raw.trim();
    if (!v.startsWith("#")) {
      v = "#" + v;
    }
    if (!v.matches("^#[0-9a-fA-F]{6}$")) {
      throw new IllegalArgumentException("Màu phải dạng #RRGGBB");
    }
    return v.toLowerCase();
  }

  private static String normalizeFont(String raw) {
    String v = raw.trim().toLowerCase().replaceAll("[^a-z0-9-]", "");
    return switch (v) {
      case "inter", "be-vietnam", "space-grotesk", "dm-sans", "merriweather", "playfair" -> v;
      default -> throw new IllegalArgumentException("Font không hỗ trợ: " + raw);
    };
  }

  private PageMeta toMeta(String siteSlug, Page p, List<Page> all) {
    String publicPath = publicPath(siteSlug, p, all);
    boolean menuSection = p.isSection();
    boolean homeSection = p.isHomeSection();
    String kind = menuSection ? "section" : homeSection ? "homeSection" : "site";
    return new PageMeta(
        siteSlug,
        p.getSlug(),
        p.getTitle(),
        p.getMenuLabel(),
        p.isEnabled(),
        p.isShowInNav(),
        p.getSortOrder(),
        p.getParent() == null ? null : p.getParent().getSlug(),
        menuSection,
        homeSection,
        p.isHome(),
        p.getUpdatedAt().toString(),
        kind,
        publicPath,
        menuSection ? null : "/admin/builder?site=" + siteSlug + "&page=" + p.getSlug(),
        menuSection ? null : "/admin/preview/" + p.getSlug() + "?site=" + siteSlug,
        resolvePageTheme(p));
  }

  private PageDetail toDetail(String siteSlug, Page p, List<Page> all) {
    Object dataObj;
    try {
      dataObj = mapper.readValue(p.getData(), new TypeReference<Map<String, Object>>() {});
    } catch (Exception e) {
      dataObj = Map.of();
    }
    List<Dtos.HomeSectionBlock> homeSections = List.of();
    if (p.isHome()) {
      homeSections =
          all.stream()
              .filter(s -> s.isHomeSection() && s.isEnabled())
              .sorted(Comparator.comparingInt(Page::getSortOrder).thenComparing(Page::getTitle))
              .map(
                  s -> {
                    Object sectionData;
                    try {
                      sectionData =
                          mapper.readValue(
                              s.getData(), new TypeReference<Map<String, Object>>() {});
                    } catch (Exception e) {
                      sectionData = Map.of();
                    }
                    return new Dtos.HomeSectionBlock(
                        s.getSlug(), s.getTitle(), s.getMenuLabel(), sectionData);
                  })
              .toList();
    }
    return new PageDetail(
        siteSlug,
        p.getSlug(),
        p.getTitle(),
        p.getMenuLabel(),
        p.isEnabled(),
        p.isShowInNav(),
        p.getSortOrder(),
        p.getParent() == null ? null : p.getParent().getSlug(),
        p.isSection(),
        p.isHomeSection(),
        p.isHome(),
        dataObj,
        p.getUpdatedAt().toString(),
        publicPath(siteSlug, p, all),
        resolvePageTheme(p),
        homeSections);
  }

  /** Page theme overrides site theme when set. */
  private Dtos.SiteTheme resolvePageTheme(Page page) {
    Site site = page.getSite();
    String primary =
        page.getThemePrimary() != null && !page.getThemePrimary().isBlank()
            ? page.getThemePrimary()
            : site.getThemePrimary();
    String accent =
        page.getThemeAccent() != null && !page.getThemeAccent().isBlank()
            ? page.getThemeAccent()
            : site.getThemeAccent();
    String font =
        page.getThemeFont() != null && !page.getThemeFont().isBlank()
            ? page.getThemeFont()
            : site.getThemeFont();
    return Dtos.SiteTheme.from(primary, accent, font);
  }

  private void applyPageThemeFromBody(Page page, Map<String, Object> body) {
    if (body.containsKey("themePrimary")) {
      Object v = body.get("themePrimary");
      if (v == null || String.valueOf(v).isBlank()) {
        page.setThemePrimary(null);
      } else {
        page.setThemePrimary(normalizeHex(String.valueOf(v)));
      }
    }
    if (body.containsKey("themeAccent")) {
      Object v = body.get("themeAccent");
      if (v == null || String.valueOf(v).isBlank()) {
        page.setThemeAccent(null);
      } else {
        page.setThemeAccent(normalizeHex(String.valueOf(v)));
      }
    }
    if (body.containsKey("themeFont")) {
      Object v = body.get("themeFont");
      if (v == null || String.valueOf(v).isBlank()) {
        page.setThemeFont(null);
      } else {
        page.setThemeFont(normalizeFont(String.valueOf(v)));
      }
    }
  }

  private void copyThemeOntoPage(Page page, Dtos.SiteTheme theme) {
    page.setThemePrimary(theme.primary());
    page.setThemeAccent(theme.accent());
    page.setThemeFont(theme.font());
  }

  private String publicPath(String siteSlug, Page page, List<Page> all) {
    if (page.isSection()) return null;
    if (page.isHomeSection()) return "/w/" + siteSlug + "#" + page.getSlug();
    if (page.isHome()) return "/w/" + siteSlug;
    List<String> segments = pathSegments(all, page.getSlug());
    if (segments.isEmpty()) return "/w/" + siteSlug;
    return "/w/" + siteSlug + "/p/" + String.join("/", segments);
  }

  private List<String> pathSegments(List<Page> all, String pageSlug) {
    Map<String, Page> bySlug = new HashMap<>();
    all.forEach(p -> bySlug.put(p.getSlug(), p));
    List<String> chain = new ArrayList<>();
    String cur = pageSlug;
    Set<String> seen = new HashSet<>();
    while (cur != null) {
      if (!seen.add(cur)) break;
      Page p = bySlug.get(cur);
      if (p == null) break;
      if (!p.isHome()) chain.add(0, p.getSlug());
      cur = p.getParent() == null ? null : p.getParent().getSlug();
    }
    return chain;
  }

  private Page resolveParent(Site site, String selfSlug, String parentSlug) {
    if (parentSlug == null || parentSlug.isBlank() || "null".equals(parentSlug)) {
      return null;
    }
    if (parentSlug.equals(selfSlug)) {
      throw new IllegalArgumentException("Không thể đặt trang cha là chính nó");
    }
    Page parent =
        pages
            .findBySiteIdAndSlug(site.getId(), parentSlug)
            .orElseThrow(() -> new IllegalArgumentException("Trang cha không tồn tại"));
    // cycle check
    String cur = parentSlug;
    Set<String> seen = new HashSet<>();
    while (cur != null) {
      if (cur.equals(selfSlug)) {
        throw new IllegalArgumentException("Không thể đặt trang cha là trang con của chính nó");
      }
      if (!seen.add(cur)) break;
      Page p = pages.findBySiteIdAndSlug(site.getId(), cur).orElse(null);
      cur = p == null || p.getParent() == null ? null : p.getParent().getSlug();
    }
    return parent;
  }

  private void ensureHome(Site site) {
    if (pages.findBySiteIdAndSlug(site.getId(), "home").isPresent()) return;
    Page home = new Page();
    home.setSite(site);
    home.setSlug("home");
    home.setTitle("Trang chủ");
    home.setMenuLabel("Trang chủ");
    home.setEnabled(true);
    home.setShowInNav(true);
    home.setSortOrder(10);
    home.setHome(true);
    home.setData(DevDataSeeder.defaultHomeData("Trang chủ"));
    pages.save(home);
  }

  private Site requireSite(String slug) {
    return sites
        .findBySlug(slug)
        .orElseThrow(() -> new IllegalArgumentException("Website không tồn tại"));
  }

  private void assertCanManage(Site site) {
    User user = authSupport.requireUser();
    if (authSupport.isAdmin()) {
      return;
    }
    if (site.getOwner() == null || !site.getOwner().getId().equals(user.getId())) {
      throw new IllegalArgumentException("Bạn không có quyền trên website này");
    }
  }

  /** Lowercase, spaces→dash, strip invalid chars (align with FE slugify). */
  private static String normalizeSlug(String raw) {
    if (raw == null) return "";
    return raw
        .trim()
        .toLowerCase()
        .replaceAll("[^a-z0-9]+", "-")
        .replaceAll("^-+|-+$", "");
  }

  private static String blankTo(String... vals) {
    for (String v : vals) {
      if (v != null && !v.isBlank()) return v;
    }
    return "";
  }

  private static String toJsonString(String s) {
    return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
  }

  private String dataForTemplate(String template, String title) {
    return switch (template) {
      case "blank" ->
          "{\"root\":{\"props\":{\"title\":%s}},\"content\":[]}".formatted(toJsonString(title));
      case "landing", "two-column", "default" -> DevDataSeeder.defaultHomeData(title);
      default -> DevDataSeeder.defaultHomeData(title);
    };
  }
}
