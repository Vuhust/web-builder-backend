package com.sitebuilder.backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "import_jobs")
@Getter
@Setter
public class ImportJob {

  @Id private UUID id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "site_id", nullable = false)
  private Site site;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "owner_id", nullable = false)
  private User owner;

  @Enumerated(EnumType.STRING)
  @Column(name = "source_type", nullable = false, length = 32)
  private ImportSourceType sourceType;

  @Column(name = "source_url", length = 512)
  private String sourceUrl;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 32)
  private ImportJobStatus status = ImportJobStatus.PENDING;

  @Column(name = "total_items", nullable = false)
  private int totalItems;

  @Column(name = "processed_items", nullable = false)
  private int processedItems;

  @Column(name = "imported_items", nullable = false)
  private int importedItems;

  @Column(name = "failed_items", nullable = false)
  private int failedItems;

  @Column(columnDefinition = "clob")
  private String message;

  @Column(name = "log_text", columnDefinition = "clob")
  private String logText;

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

  public void appendLog(String line) {
    if (line == null || line.isBlank()) {
      return;
    }
    logText = logText == null ? line : logText + "\n" + line;
  }
}
