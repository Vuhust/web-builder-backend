package com.sitebuilder.backend.service;

import com.sitebuilder.backend.domain.ImportJob;
import com.sitebuilder.backend.domain.ImportJobStatus;
import com.sitebuilder.backend.domain.ShopeeConnection;
import com.sitebuilder.backend.domain.Site;
import com.sitebuilder.backend.repository.ImportJobRepository;
import com.sitebuilder.backend.repository.SiteRepository;
import com.sitebuilder.backend.config.ShopeeProperties;
import com.sitebuilder.backend.service.shopee.ShopeeBuyerClient;
import com.sitebuilder.backend.service.shopee.ShopeeBuyerClient.BuyerProduct;
import com.sitebuilder.backend.service.shopee.ShopeeBuyerClient.BuyerShop;
import com.sitebuilder.backend.service.shopee.ShopeeBuyerClient.BuyerVariant;
import com.sitebuilder.backend.service.shopee.ShopeeOpenApiClient;
import com.sitebuilder.backend.service.shopee.ShopeeOpenApiClient.OpenProduct;
import com.sitebuilder.backend.service.shopee.ShopeeOpenApiClient.OpenVariant;
import com.sitebuilder.backend.service.shopee.ShopeeSellerClient;
import com.sitebuilder.backend.service.shopee.ShopeeSellerClient.SellerProduct;
import com.sitebuilder.backend.service.shopee.ShopeeSellerClient.SellerSessionInfo;
import com.sitebuilder.backend.service.shopee.ShopeeSellerClient.SellerVariant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class ShopeeImportRunner {

  private final ImportJobRepository jobs;
  private final SiteRepository sites;
  private final ShopeeOAuthService oauth;
  private final ShopeeOpenApiClient openApi;
  private final ShopeeBuyerClient buyer;
  private final ShopeeSellerClient seller;
  private final ShopeeProperties shopeeProps;
  private final ProductService products;

  public ShopeeImportRunner(
      ImportJobRepository jobs,
      SiteRepository sites,
      ShopeeOAuthService oauth,
      ShopeeOpenApiClient openApi,
      ShopeeBuyerClient buyer,
      ShopeeSellerClient seller,
      ShopeeProperties shopeeProps,
      ProductService products) {
    this.jobs = jobs;
    this.sites = sites;
    this.oauth = oauth;
    this.openApi = openApi;
    this.buyer = buyer;
    this.seller = seller;
    this.shopeeProps = shopeeProps;
    this.products = products;
  }

  @Async("importExecutor")
  public void runBuyerCookieSync(UUID jobId, String siteSlug, String buyerCookies, String shopUsername) {
    ImportJob job = jobs.findById(jobId).orElse(null);
    if (job == null) {
      return;
    }
    Site site =
        jobs.findSiteIdByJobId(jobId).flatMap(sites::findById).orElse(null);
    if (site == null) {
      job.setStatus(ImportJobStatus.FAILED);
      job.setMessage("Site not found");
      jobs.save(job);
      return;
    }

    job.setStatus(ImportJobStatus.RUNNING);
    job.setMessage("Đang đồng bộ qua API người mua shopee.vn…");
    jobs.save(job);

    try {
      String cookies = resolveBuyerCookies(buyerCookies);
      String username = resolveShopUsername(shopUsername);
      BuyerShop shop = buyer.resolveShop(cookies, username);
      job.appendLog("Shop @" + shop.username() + " (id=" + shop.shopId() + ")");
      jobs.save(job);

      List<BuyerProduct> catalog = buyer.listAllProducts(cookies, username);
      if (catalog.isEmpty()) {
        throw new IllegalArgumentException("Không lấy được sản phẩm — kiểm tra cookie hoặc shop username");
      }

      job.appendLog("Lấy được " + catalog.size() + " SP từ buyer API");
      job.setTotalItems(catalog.size());
      jobs.save(job);

      int imported = 0;
      int failed = 0;
      int processed = 0;
      for (BuyerProduct p : catalog) {
        processed++;
        try {
          List<ProductService.ShopeeVariantInput> variants =
              p.variants().stream().map(this::toVariant).toList();
          products.upsertFromShopee(
              site,
              shop.shopId(),
              p.itemId(),
              p.name(),
              p.description(),
              p.priceMinor(),
              p.stock(),
              p.imageRefs(),
              variants);
          imported++;
          job.appendLog("✓ " + p.itemId() + " — " + p.name());
        } catch (Exception e) {
          failed++;
          job.appendLog("✗ " + p.itemId() + " — " + e.getMessage());
        }
        job.setProcessedItems(processed);
        job.setImportedItems(imported);
        job.setFailedItems(failed);
        jobs.save(job);
      }

      job.setStatus(ImportJobStatus.COMPLETED);
      job.setMessage("Đồng bộ xong: " + imported + "/" + catalog.size() + " SP");
      jobs.save(job);
    } catch (Exception e) {
      job.setStatus(ImportJobStatus.FAILED);
      job.setMessage(e.getMessage());
      job.appendLog("FAILED: " + e.getMessage());
      jobs.save(job);
    }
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

  @Async("importExecutor")
  public void runSellerCookieSync(UUID jobId, String siteSlug, String sellerCookies) {
    ImportJob job = jobs.findById(jobId).orElse(null);
    if (job == null) {
      return;
    }
    Site site =
        jobs.findSiteIdByJobId(jobId).flatMap(sites::findById).orElse(null);
    if (site == null) {
      job.setStatus(ImportJobStatus.FAILED);
      job.setMessage("Site not found");
      jobs.save(job);
      return;
    }

    job.setStatus(ImportJobStatus.RUNNING);
    job.setMessage("Đang đồng bộ từ Seller Centre (cookie)…");
    jobs.save(job);

    try {
      String cookies = resolveSellerCookies(sellerCookies);
      SellerSessionInfo session = seller.validateSession(cookies);
      job.appendLog(
          "Seller Centre: "
              + session.shopName()
              + " (shop_id="
              + session.shopId()
              + ")");
      jobs.save(job);

      List<SellerProduct> catalog = seller.listAllProducts(cookies);
      if (catalog.isEmpty()) {
        throw new IllegalArgumentException("Seller Centre trả về 0 sản phẩm");
      }

      job.appendLog("Lấy được " + catalog.size() + " SP từ Seller Centre");
      job.setTotalItems(catalog.size());
      jobs.save(job);

      int imported = 0;
      int failed = 0;
      int processed = 0;
      for (SellerProduct p : catalog) {
        processed++;
        try {
          List<ProductService.ShopeeVariantInput> variants =
              p.variants().stream().map(this::toVariant).toList();
          products.upsertFromShopee(
              site,
              session.shopId(),
              p.itemId(),
              p.name(),
              p.description(),
              p.priceMinor(),
              p.stock(),
              p.imageRefs(),
              variants);
          imported++;
          job.appendLog("✓ " + p.itemId() + " — " + p.name());
        } catch (Exception e) {
          failed++;
          job.appendLog("✗ " + p.itemId() + " — " + e.getMessage());
        }
        job.setProcessedItems(processed);
        job.setImportedItems(imported);
        job.setFailedItems(failed);
        jobs.save(job);
      }

      job.setStatus(ImportJobStatus.COMPLETED);
      job.setMessage("Đồng bộ xong: " + imported + "/" + catalog.size() + " SP");
      jobs.save(job);
    } catch (Exception e) {
      job.setStatus(ImportJobStatus.FAILED);
      job.setMessage(e.getMessage());
      job.appendLog("FAILED: " + e.getMessage());
      jobs.save(job);
    }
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

  @Async("importExecutor")
  public void runOpenApiSync(UUID jobId, String siteSlug) {
    ImportJob job = jobs.findById(jobId).orElse(null);
    if (job == null) {
      return;
    }
    Site site =
        jobs.findSiteIdByJobId(jobId).flatMap(sites::findById).orElse(null);
    if (site == null) {
      job.setStatus(ImportJobStatus.FAILED);
      job.setMessage("Site not found");
      jobs.save(job);
      return;
    }

    job.setStatus(ImportJobStatus.RUNNING);
    job.setMessage("Đang đồng bộ từ Shopee Open Platform…");
    jobs.save(job);

    try {
      ShopeeConnection conn = oauth.requireFreshConnection(site);
      job.appendLog(
          "Shop Shopee: "
              + (conn.getShopName() != null ? conn.getShopName() : "")
              + " (id="
              + conn.getShopId()
              + ")");
      jobs.save(job);

      List<OpenProduct> catalog =
          openApi.listAllProducts(conn.getShopId(), conn.getAccessToken());
      if (catalog.isEmpty()) {
        throw new IllegalArgumentException("Shopee trả về 0 sản phẩm");
      }

      job.appendLog("Lấy được " + catalog.size() + " SP từ Open API");
      job.setTotalItems(catalog.size());
      jobs.save(job);

      int imported = 0;
      int failed = 0;
      int processed = 0;
      for (OpenProduct p : catalog) {
        processed++;
        try {
          List<ProductService.ShopeeVariantInput> variants =
              p.variants().stream().map(this::toVariant).toList();
          products.upsertFromShopee(
              site,
              conn.getShopId(),
              p.itemId(),
              p.name(),
              p.description(),
              p.priceMinor(),
              p.stock(),
              p.imageUrls(),
              variants);
          imported++;
          job.appendLog("✓ " + p.itemId() + " — " + p.name());
        } catch (Exception e) {
          failed++;
          job.appendLog("✗ " + p.itemId() + " — " + e.getMessage());
        }
        job.setProcessedItems(processed);
        job.setImportedItems(imported);
        job.setFailedItems(failed);
        jobs.save(job);
      }

      job.setStatus(ImportJobStatus.COMPLETED);
      job.setMessage("Đồng bộ xong: " + imported + "/" + catalog.size() + " SP");
      jobs.save(job);
    } catch (Exception e) {
      job.setStatus(ImportJobStatus.FAILED);
      job.setMessage(e.getMessage());
      job.appendLog("FAILED: " + e.getMessage());
      jobs.save(job);
    }
  }

  private ProductService.ShopeeVariantInput toVariant(OpenVariant v) {
    return new ProductService.ShopeeVariantInput(v.name(), v.sku(), v.priceMinor(), v.stock());
  }

  private ProductService.ShopeeVariantInput toVariant(BuyerVariant v) {
    return new ProductService.ShopeeVariantInput(v.name(), v.sku(), v.priceMinor(), v.stock());
  }

  private ProductService.ShopeeVariantInput toVariant(SellerVariant v) {
    return new ProductService.ShopeeVariantInput(v.name(), v.sku(), v.priceMinor(), v.stock());
  }
}
