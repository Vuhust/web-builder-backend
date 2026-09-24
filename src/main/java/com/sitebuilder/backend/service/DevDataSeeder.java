package com.sitebuilder.backend.service;

import com.sitebuilder.backend.domain.Page;
import com.sitebuilder.backend.domain.Site;
import com.sitebuilder.backend.domain.SiteStatus;
import com.sitebuilder.backend.domain.SiteTemplate;
import com.sitebuilder.backend.domain.User;
import com.sitebuilder.backend.domain.UserRole;
import com.sitebuilder.backend.repository.PageRepository;
import com.sitebuilder.backend.repository.SiteRepository;
import com.sitebuilder.backend.repository.SiteTemplateRepository;
import com.sitebuilder.backend.repository.UserRepository;
import com.sitebuilder.backend.service.templates.TemplateCatalog;
import com.sitebuilder.backend.service.templates.TemplateLayouts.Def;
import java.time.Instant;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DevDataSeeder implements ApplicationRunner {

  public static final String ADMIN_EMAIL = "admin@sitebuilder.local";
  public static final String DEV_CUSTOMER_EMAIL = "customer@sitebuilder.local";

  private final UserRepository users;
  private final SiteRepository sites;
  private final PageRepository pages;
  private final SiteTemplateRepository templates;

  public DevDataSeeder(
      UserRepository users,
      SiteRepository sites,
      PageRepository pages,
      SiteTemplateRepository templates) {
    this.users = users;
    this.sites = sites;
    this.pages = pages;
    this.templates = templates;
  }

  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    User admin =
        users
            .findByEmail(ADMIN_EMAIL)
            .orElseGet(
                () -> {
                  User u = new User();
                  u.setSsoSubject("seed-admin");
                  u.setEmail(ADMIN_EMAIL);
                  u.setName("Platform Admin");
                  u.setRole(UserRole.ADMIN);
                  return users.save(u);
                });

    User customer =
        users
            .findByEmail(DEV_CUSTOMER_EMAIL)
            .orElseGet(
                () -> {
                  User u = new User();
                  u.setSsoSubject("seed-customer");
                  u.setEmail(DEV_CUSTOMER_EMAIL);
                  u.setName("Demo Customer");
                  u.setRole(UserRole.CUSTOMER);
                  return users.save(u);
                });

    seedTemplates(admin);

    if (sites.count() > 0) {
      return;
    }

    Site site = new Site();
    site.setOwner(customer);
    site.setSlug("default");
    site.setName("Website mặc định");
    site.setStatus(SiteStatus.PUBLISHED);
    sites.save(site);

    Page home = new Page();
    home.setSite(site);
    home.setSlug("home");
    home.setTitle("Trang chủ");
    home.setMenuLabel("Trang chủ");
    home.setEnabled(true);
    home.setShowInNav(true);
    home.setSortOrder(10);
    home.setHome(true);
    home.setSection(false);
    home.setData(defaultHomeData("Trang chủ"));
    pages.save(home);

    if (admin.getId() == null) {
      throw new IllegalStateException("admin seed failed");
    }
  }

  private void seedTemplates(User admin) {
    for (Def def : TemplateCatalog.all()) {
      ensureTemplate(admin, def.slug(), def.name(), def.description(), def.snapshot());
    }
  }

  private void ensureTemplate(
      User admin, String slug, String name, String description, String snapshotPages) {
    var existing = templates.findBySlug(slug);
    if (existing.isPresent()) {
      SiteTemplate t = existing.get();
      t.setName(name);
      t.setDescription(description);
      t.setSnapshotPages(snapshotPages);
      t.setPublished(true);
      t.setFree(true);
      if (t.getPublishedAt() == null) {
        t.setPublishedAt(Instant.now());
      }
      templates.save(t);
      return;
    }
    SiteTemplate t = new SiteTemplate();
    t.setSlug(slug);
    t.setName(name);
    t.setDescription(description);
    t.setThumbnailUrl(null);
    t.setPreviewUrl(null);
    t.setFree(true);
    t.setPublished(true);
    t.setPublishedAt(Instant.now());
    t.setSnapshotPages(snapshotPages);
    t.setCreatedBy(admin);
    templates.save(t);
  }

  static String defaultHomeData(String title) {
    return """
        {"root":{"props":{"title":"%s"}},"content":[{"type":"Hero","props":{"id":"hero-1","title":"Website của bạn","subtitle":"Tạo bằng Site Builder","description":"Kéo thả block, preview, rồi publish.","align":"center","ctaLabel":"Bắt đầu","ctaHref":"/admin/pages","padding":"64px"}},{"type":"Text","props":{"id":"text-1","text":"Chỉnh sửa nội dung trong Admin → Builder.","align":"center","size":"m","padding":"24px"}}]}
        """
        .formatted(title.replace("\"", "\\\""));
  }
}
