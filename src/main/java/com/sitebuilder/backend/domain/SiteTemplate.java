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
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "site_templates")
@Getter
@Setter
public class SiteTemplate {

  @Id
  private UUID id;

  @Column(nullable = false, unique = true, length = 64)
  private String slug;

  @Column(nullable = false, length = 255)
  private String name;

  @Lob
  @Column
  private String description;

  @Column(name = "preview_url", length = 512)
  private String previewUrl;

  @Column(name = "thumbnail_url", length = 512)
  private String thumbnailUrl;

  @Column(name = "is_free", nullable = false)
  private boolean free = true;

  @Column(name = "is_published", nullable = false)
  private boolean published = false;

  /** JSON array of pages snapshot used when a customer clones this template. */
  @Lob
  @Column(name = "snapshot_pages", nullable = false)
  private String snapshotPages = "[]";

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "created_by", nullable = false)
  private User createdBy;

  @Column(name = "published_at")
  private Instant publishedAt;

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
