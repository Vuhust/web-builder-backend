package com.sitebuilder.backend.service;

import com.sitebuilder.backend.config.ShopeeProperties;
import com.sitebuilder.backend.domain.ImportJob;
import com.sitebuilder.backend.domain.ImportJobStatus;
import com.sitebuilder.backend.domain.ImportSourceType;
import com.sitebuilder.backend.domain.ShopeeConnection;
import com.sitebuilder.backend.domain.Site;
import com.sitebuilder.backend.domain.User;
import com.sitebuilder.backend.repository.ImportJobRepository;
import com.sitebuilder.backend.repository.SiteRepository;
import com.sitebuilder.backend.security.AuthSupport;
import com.sitebuilder.backend.service.shopee.ShopeeBuyerClient;
import com.sitebuilder.backend.service.shopee.ShopeeSellerClient;
import com.sitebuilder.backend.web.dto.Dtos.ImportJobDto;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class ShopeeImportService {

  private final ImportJobRepository jobs;
  private final SiteRepository sites;
  private final AuthSupport auth;
  private final ShopeeImportRunner runner;
  private final ShopeeProperties shopeeProps;
  private final ShopeeBuyerClient buyer;
  private final ShopeeSellerClient seller;

  public ShopeeImportService(
      ImportJobRepository jobs,
      SiteRepository sites,
      AuthSupport auth,
      ShopeeImportRunner runner,
      ShopeeProperties shopeeProps,
      ShopeeBuyerClient buyer,
      ShopeeSellerClient seller) {
    this.jobs = jobs;
    this.sites = sites;
    this.auth = auth;
    this.runner = runner;
    this.shopeeProps = shopeeProps;
    this.buyer = buyer;
    this.seller = seller;
  }

  @Transactional
  public ImportJobDto startBuyerSync(String siteSlug, String buyerCookies, String shopUsername) {
    Site site = requireOwnedSite(siteSlug);
    String cookies = resolveBuyerCookies(buyerCookies);
    String username = resolveShopUsername(shopUsername);
    buyer.testSession(cookies, username);

    User owner = auth.requireUser();
    ImportJob job = new ImportJob();
    job.setSite(site);
    job.setOwner(owner);
    job.setSourceType(ImportSourceType.SHOPEE_SHOP);
    job.setSourceUrl("shopee-buyer-cookie:" + username);
    job.setStatus(ImportJobStatus.PENDING);
    jobs.save(job);
    UUID jobId = job.getId();
    runAfterCommit(() -> runner.runBuyerCookieSync(jobId, siteSlug, cookies, username));
    return toDto(job);
  }

  @Transactional(readOnly = true)
  public Map<String, Object> testBuyerCookies(String buyerCookies, String shopUsername) {
    auth.requireUser();
    String cookies = resolveBuyerCookies(buyerCookies);
    String username = resolveShopUsername(shopUsername);
    return buyer.testSession(cookies, username);
  }

  private String resolveBuyerCookies(String override) {
    if (override != null && !override.isBlank()) {
      return ShopeeBuyerClient.normalizeCookie(override);
    }
    if (shopeeProps.buyerCookiesConfigured()) {
      return ShopeeBuyerClient.normalizeCookie(shopeeProps.buyerCookies());
    }
    throw new IllegalArgumentException(
        "Thiếu cookie người mua — dán cookie shopee.vn hoặc set SHOPEE_BUYER_COOKIES");
  }

  private String resolveShopUsername(String override) {
    if (override != null && !override.isBlank()) {
      return override.trim().toLowerCase();
    }
    return shopeeProps.defaultShopUsername();
  }

  @Transactional
  public ImportJobDto startSellerSync(String siteSlug, String sellerCookies) {
    Site site = requireOwnedSite(siteSlug);
    String cookies = resolveSellerCookies(sellerCookies);
    seller.validateSession(cookies);

    User owner = auth.requireUser();
    ImportJob job = new ImportJob();
    job.setSite(site);
    job.setOwner(owner);
    job.setSourceType(ImportSourceType.SHOPEE_SHOP);
    job.setSourceUrl("shopee-seller-cookie");
    job.setStatus(ImportJobStatus.PENDING);
    jobs.save(job);
    UUID jobId = job.getId();
    runAfterCommit(() -> runner.runSellerCookieSync(jobId, siteSlug, cookies));
    return toDto(job);
  }

  @Transactional(readOnly = true)
  public Map<String, Object> testSellerCookies(String sellerCookies) {
    auth.requireUser();
    String cookies = resolveSellerCookies(sellerCookies);
    var session = seller.validateSession(cookies);
    return Map.of(
        "shopId", session.shopId(),
        "shopName", session.shopName(),
        "hasSpcCds", ShopeeSellerClient.parseSpcCds(cookies).isPresent());
  }

  private String resolveSellerCookies(String override) {
    if (override != null && !override.isBlank()) {
      return ShopeeSellerClient.normalizeCookie(override);
    }
    if (shopeeProps.sellerCookiesConfigured()) {
      return ShopeeSellerClient.normalizeCookie(shopeeProps.sellerCookies());
    }
    throw new IllegalArgumentException(
        "Thiếu cookie Seller Centre — dán cookie hoặc set SHOPEE_SELLER_COOKIES");
  }

  @Transactional
  public ImportJobDto startShopSync(String siteSlug) {
    Site site = requireOwnedSite(siteSlug);
    User owner = auth.requireUser();
    ImportJob job = new ImportJob();
    job.setSite(site);
    job.setOwner(owner);
    job.setSourceType(ImportSourceType.SHOPEE_SHOP);
    job.setSourceUrl("shopee-open-api");
    job.setStatus(ImportJobStatus.PENDING);
    jobs.save(job);
    UUID jobId = job.getId();
    runAfterCommit(() -> runner.runOpenApiSync(jobId, siteSlug));
    return toDto(job);
  }

  @Transactional(readOnly = true)
  public ImportJobDto getJob(UUID jobId) {
    User owner = auth.requireUser();
    ImportJob job =
        jobs.findByIdAndOwnerId(jobId, owner.getId())
            .orElseThrow(() -> new IllegalArgumentException("Job không tồn tại"));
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
