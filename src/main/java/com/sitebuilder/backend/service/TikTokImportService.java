package com.sitebuilder.backend.service;

import com.sitebuilder.backend.domain.ImportJob;
import com.sitebuilder.backend.domain.ImportJobStatus;
import com.sitebuilder.backend.domain.ImportSourceType;
import com.sitebuilder.backend.domain.Site;
import com.sitebuilder.backend.domain.User;
import com.sitebuilder.backend.repository.ImportJobRepository;
import com.sitebuilder.backend.repository.SiteRepository;
import com.sitebuilder.backend.security.AuthSupport;
import com.sitebuilder.backend.web.dto.Dtos.ImportJobDto;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class TikTokImportService {

  private final ImportJobRepository jobs;
  private final SiteRepository sites;
  private final AuthSupport auth;
  private final TikTokImportRunner runner;

  public TikTokImportService(
      ImportJobRepository jobs,
      SiteRepository sites,
      AuthSupport auth,
      TikTokImportRunner runner) {
    this.jobs = jobs;
    this.sites = sites;
    this.auth = auth;
    this.runner = runner;
  }

  @Transactional
  public ImportJobDto startShopSync(String siteSlug) {
    Site site = requireOwnedSite(siteSlug);
    User owner = auth.requireUser();
    ImportJob job = new ImportJob();
    job.setSite(site);
    job.setOwner(owner);
    job.setSourceType(ImportSourceType.TIKTOK_SHOP);
    job.setSourceUrl("tiktok-open-api");
    job.setStatus(ImportJobStatus.PENDING);
    jobs.save(job);
    UUID jobId = job.getId();
    runAfterCommit(() -> runner.runOpenApiSync(jobId, siteSlug));
    return toDto(job);
  }

  private Site requireOwnedSite(String siteSlug) {
    Site site =
        sites
            .findBySlug(siteSlug)
            .orElseThrow(() -> new IllegalArgumentException("Website không tồn tại"));
    User user = auth.requireUser();
    if (!auth.isAdmin() && !site.getOwner().getId().equals(user.getId())) {
      throw new IllegalArgumentException("Không có quyền");
    }
    return site;
  }

  private ImportJobDto toDto(ImportJob job) {
    return new ImportJobDto(
        job.getId().toString(),
        job.getSourceType().name(),
        job.getSourceUrl(),
        job.getStatus().name(),
        job.getTotalItems(),
        job.getProcessedItems(),
        job.getImportedItems(),
        job.getFailedItems(),
        job.getMessage(),
        sanitizeLog(job.getLogText()),
        job.getCreatedAt().toString(),
        job.getUpdatedAt().toString());
  }

  private void runAfterCommit(Runnable task) {
    if (TransactionSynchronizationManager.isSynchronizationActive()) {
      TransactionSynchronizationManager.registerSynchronization(
          new TransactionSynchronization() {
            @Override
            public void afterCommit() {
              task.run();
            }
          });
    } else {
      task.run();
    }
  }

  private static String sanitizeLog(String log) {
    if (log == null) {
      return null;
    }
    return log.replaceAll("[\\x00-\\x1F]", " ");
  }
}
