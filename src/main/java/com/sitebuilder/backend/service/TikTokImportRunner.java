package com.sitebuilder.backend.service;

import com.sitebuilder.backend.domain.ImportJob;
import com.sitebuilder.backend.domain.ImportJobStatus;
import com.sitebuilder.backend.domain.Site;
import com.sitebuilder.backend.domain.TikTokConnection;
import com.sitebuilder.backend.repository.ImportJobRepository;
import com.sitebuilder.backend.repository.SiteRepository;
import com.sitebuilder.backend.service.tiktok.TikTokOpenApiClient;
import com.sitebuilder.backend.service.tiktok.TikTokOpenApiClient.OpenProduct;
import com.sitebuilder.backend.service.tiktok.TikTokOpenApiClient.OpenVariant;
import java.util.List;
import java.util.UUID;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class TikTokImportRunner {

  private final ImportJobRepository jobs;
  private final SiteRepository sites;
  private final TikTokOAuthService oauth;
  private final TikTokOpenApiClient api;
  private final ProductService products;

  public TikTokImportRunner(
      ImportJobRepository jobs,
      SiteRepository sites,
      TikTokOAuthService oauth,
      TikTokOpenApiClient api,
      ProductService products) {
    this.jobs = jobs;
    this.sites = sites;
    this.oauth = oauth;
    this.api = api;
    this.products = products;
  }

  @Async("importExecutor")
  public void runOpenApiSync(UUID jobId, String siteSlug) {
    ImportJob job = jobs.findById(jobId).orElse(null);
    if (job == null) {
      return;
    }
    Site site = jobs.findSiteIdByJobId(jobId).flatMap(sites::findById).orElse(null);
    if (site == null) {
      job.setStatus(ImportJobStatus.FAILED);
      job.setMessage("Site not found");
      jobs.save(job);
      return;
    }

    job.setStatus(ImportJobStatus.RUNNING);
    job.setMessage("Đang đồng bộ từ TikTok Shop…");
    jobs.save(job);

    try {
      TikTokConnection conn = oauth.requireFreshConnection(site);
      job.appendLog(
          "Shop TikTok: "
              + (conn.getShopName() != null ? conn.getShopName() : "")
              + " (cipher="
              + conn.getShopCipher()
              + ")");
      jobs.save(job);

      List<String> productIds = api.listAllProductIds(conn.getAccessToken(), conn.getShopCipher());
      if (productIds.isEmpty()) {
        throw new IllegalArgumentException("TikTok trả về 0 sản phẩm");
      }

      job.appendLog("Lấy được " + productIds.size() + " SP từ TikTok API");
      job.setTotalItems(productIds.size());
      jobs.save(job);

      int imported = 0;
      int failed = 0;
      int processed = 0;
      for (String productId : productIds) {
        processed++;
        try {
          OpenProduct p = api.getProduct(conn.getAccessToken(), conn.getShopCipher(), productId);
          List<ProductService.TikTokVariantInput> variants =
              p.variants().stream().map(this::toVariant).toList();
          products.upsertFromTikTok(
              site,
              p.productId(),
              p.name(),
              p.description(),
              p.priceMinor(),
              p.stock(),
              p.imageUrls(),
              variants);
          imported++;
          job.appendLog("✓ " + p.productId() + " — " + p.name());
        } catch (Exception e) {
          failed++;
          job.appendLog("✗ " + productId + " — " + e.getMessage());
        }
        job.setProcessedItems(processed);
        job.setImportedItems(imported);
        job.setFailedItems(failed);
        jobs.save(job);
      }

      job.setStatus(ImportJobStatus.COMPLETED);
      job.setMessage("Đồng bộ xong: " + imported + "/" + productIds.size() + " SP");
      jobs.save(job);
    } catch (Exception e) {
      job.setStatus(ImportJobStatus.FAILED);
      job.setMessage(e.getMessage());
      job.appendLog("FAILED: " + e.getMessage());
      jobs.save(job);
    }
  }

  private ProductService.TikTokVariantInput toVariant(OpenVariant v) {
    return new ProductService.TikTokVariantInput(v.name(), v.sku(), v.priceMinor(), v.stock());
  }
}
