package com.sitebuilder.backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "pages",
    uniqueConstraints = @UniqueConstraint(name = "uq_pages_site_slug", columnNames = {"site_id", "slug"})
)
@Getter
@Setter
public class Page {

  @Id
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "site_id", nullable = false)
  private Site site;

  @Column(nullable = false, length = 64)
  private String slug;

  @Column(nullable = false, length = 255)
  private String title = "";

  @Column(name = "menu_label", nullable = false, length = 255)
  private String menuLabel = "";

  @Column(nullable = false)
  private boolean enabled = true;

  @Column(name = "show_in_nav", nullable = false)
  private boolean showInNav = true;

  @Column(name = "sort_order", nullable = false)
  private int sortOrder = 0;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "parent_id")
  private Page parent;

  @Column(name = "is_section", nullable = false)
  private boolean section = false;

  /** One-page block rendered on Home with nav link #slug. */
  @Column(name = "is_home_section", nullable = false)
  private boolean homeSection = false;

  @Column(name = "is_home", nullable = false)
  private boolean home = false;

  /** Puck JSON document (root + content blocks). */
  @Lob
  @Column(nullable = false)
  private String data = "{}";

  /** Optional page theme; null = inherit site theme. */
  @Column(name = "theme_primary", length = 32)
  private String themePrimary;

  @Column(name = "theme_accent", length = 32)
  private String themeAccent;

  @Column(name = "theme_font", length = 64)
  private String themeFont;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  @PrePersist
  void onCreate() {
    if (id == null) {
      id = UUID.randomUUID();
    }
    Instant now = Instant.now();
    createdAt = now;
    updatedAt = now;
  }

  @PreUpdate
  void onUpdate() {
    updatedAt = Instant.now();
  }
}
