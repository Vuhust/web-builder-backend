package com.sitebuilder.backend.service;

import com.sitebuilder.backend.domain.Product;
import com.sitebuilder.backend.domain.ProductImage;
import com.sitebuilder.backend.domain.ProductStatus;
import com.sitebuilder.backend.domain.ProductVariant;
import com.sitebuilder.backend.domain.Site;
import com.sitebuilder.backend.repository.ProductRepository;
import com.sitebuilder.backend.repository.SiteRepository;
import com.sitebuilder.backend.security.AuthSupport;
import com.sitebuilder.backend.web.dto.Dtos.ProductDetailDto;
import com.sitebuilder.backend.web.dto.Dtos.ProductImageDto;
import com.sitebuilder.backend.web.dto.Dtos.ProductListItemDto;
import com.sitebuilder.backend.web.dto.Dtos.ProductVariantDto;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

  private final ProductRepository products;
  private final SiteRepository sites;
  private final AuthSupport auth;

  public ProductService(ProductRepository products, SiteRepository sites, AuthSupport auth) {
    this.products = products;
    this.sites = sites;
    this.auth = auth;
  }

  @Transactional(readOnly = true)
  public List<ProductListItemDto> listPublic(String siteSlug) {
    Site site = requireSite(siteSlug);
    return products.findBySiteIdOrderBySortOrderAscNameAsc(site.getId()).stream()
        .filter(p -> p.getStatus() == ProductStatus.ACTIVE)
        .map(this::toListItem)
        .toList();
  }

  @Transactional(readOnly = true)
  public List<ProductListItemDto> listAdmin(String siteSlug) {
    Site site = requireOwnedSite(siteSlug);
    return products.findBySiteIdOrderBySortOrderAscNameAsc(site.getId()).stream()
        .map(this::toListItem)
        .toList();
  }

  @Transactional(readOnly = true)
  public ProductDetailDto getPublic(String siteSlug, String productSlug) {
    Site site = requireSite(siteSlug);
    Product p =
        products
            .findBySiteIdAndSlug(site.getId(), productSlug)
            .filter(x -> x.getStatus() == ProductStatus.ACTIVE)
            .orElseThrow(() -> new IllegalArgumentException("Sản phẩm không tồn tại"));
    return toDetail(p);
  }

  @Transactional(readOnly = true)
  public ProductDetailDto getAdmin(String siteSlug, String productSlug) {
    Site site = requireOwnedSite(siteSlug);
    Product p =
        products
            .findBySiteIdAndSlug(site.getId(), productSlug)
            .orElseThrow(() -> new IllegalArgumentException("Sản phẩm không tồn tại"));
    return toDetail(p);
  }

  @Transactional
  public Product upsertFromShopee(
      Site site,
      long shopId,
      long itemId,
      String name,
      String description,
      long priceMinor,
      int stock,
      List<String> imageHashesOrUrls,
      List<ShopeeVariantInput> variants) {
    Product product =
        products
            .findBySiteIdAndShopeeItemId(site.getId(), itemId)
            .orElseGet(
                () -> {
                  Product p = new Product();
                  p.setSite(site);
                  p.setShopeeItemId(itemId);
                  p.setShopeeShopId(shopId);
                  p.setSortOrder((int) products.countBySiteId(site.getId()));
                  return p;
                });
    if (name != null && !name.isBlank()) {
      product.setName(name.trim());
    } else if (product.getName() == null || product.getName().isBlank()) {
      product.setName("Shopee item " + itemId);
    }
    if (description != null && !description.isBlank()) {
      product.setDescription(description.trim());
    }
    if (priceMinor > 0) {
      product.setPriceMinor(priceMinor);
    }
    if (stock >= 0) {
      product.setStock(stock);
    }
    product.setShopeeShopId(shopId);
    product.setShopeeUrl("https://shopee.vn/product/" + shopId + "/" + itemId);
    if (product.getSlug() == null || product.getSlug().isBlank()) {
      product.setSlug(uniqueSlug(site.getId(), slugify(product.getName()), product.getId()));
    }
    product.setStatus(ProductStatus.ACTIVE);
    products.save(product);

    if (imageHashesOrUrls != null && !imageHashesOrUrls.isEmpty()) {
      product.getImages().clear();
      int i = 0;
      for (String img : imageHashesOrUrls) {
        if (img == null || img.isBlank()) {
          continue;
        }
        ProductImage pi = new ProductImage();
        pi.setProduct(product);
        pi.setSortOrder(i++);
        if (img.startsWith("http")) {
          pi.setUrl(img);
        } else {
          pi.setShopeeImageId(img);
          pi.setUrl("https://down-vn.img.susercontent.com/file/" + img);
        }
        product.getImages().add(pi);
      }
    }

    if (variants != null && !variants.isEmpty()) {
      product.getVariants().clear();
      int i = 0;
      for (ShopeeVariantInput v : variants) {
        ProductVariant pv = new ProductVariant();
        pv.setProduct(product);
        pv.setName(v.name());
        pv.setSku(v.sku());
        pv.setPriceMinor(v.priceMinor() > 0 ? v.priceMinor() : null);
        pv.setStock(v.stock());
        pv.setSortOrder(i++);
        product.getVariants().add(pv);
      }
    }

    return products.save(product);
  }

  @Transactional
  public Product upsertFromTikTok(
      Site site,
      String productId,
      String name,
      String description,
      long priceMinor,
      int stock,
      List<String> imageUrls,
      List<TikTokVariantInput> variants) {
    Product product =
        products
            .findBySiteIdAndTiktokProductId(site.getId(), productId)
            .orElseGet(
                () -> {
                  Product p = new Product();
                  p.setSite(site);
                  p.setTiktokProductId(productId);
                  p.setSortOrder((int) products.countBySiteId(site.getId()));
                  return p;
                });
    if (name != null && !name.isBlank()) {
      product.setName(name.trim());
    } else if (product.getName() == null || product.getName().isBlank()) {
      product.setName("TikTok product " + productId);
    }
    if (description != null && !description.isBlank()) {
      product.setDescription(description.trim());
    }
    if (priceMinor > 0) {
      product.setPriceMinor(priceMinor);
    }
    if (stock >= 0) {
      product.setStock(stock);
    }
    product.setTiktokUrl("https://www.tiktok.com/view/product/" + productId);
    if (product.getSlug() == null || product.getSlug().isBlank()) {
      product.setSlug(uniqueSlug(site.getId(), slugify(product.getName()), product.getId()));
    }
    product.setStatus(ProductStatus.ACTIVE);
    products.save(product);

    if (imageUrls != null && !imageUrls.isEmpty()) {
      product.getImages().clear();
      int i = 0;
      for (String img : imageUrls) {
        if (img == null || img.isBlank()) {
          continue;
        }
        ProductImage pi = new ProductImage();
        pi.setProduct(product);
        pi.setSortOrder(i++);
        pi.setUrl(img.startsWith("http") ? img : "https://" + img);
        product.getImages().add(pi);
      }
    }

    if (variants != null && !variants.isEmpty()) {
      product.getVariants().clear();
      int i = 0;
      for (TikTokVariantInput v : variants) {
        ProductVariant pv = new ProductVariant();
        pv.setProduct(product);
        pv.setName(v.name());
        pv.setSku(v.sku());
        pv.setPriceMinor(v.priceMinor() > 0 ? v.priceMinor() : null);
        pv.setStock(v.stock());
        pv.setSortOrder(i++);
        product.getVariants().add(pv);
      }
    }

    return products.save(product);
  }

  public record ShopeeVariantInput(String name, String sku, long priceMinor, int stock) {}

  public record TikTokVariantInput(String name, String sku, long priceMinor, int stock) {}

  public String slugify(String input) {
    if (input == null || input.isBlank()) {
      return "product";
    }
    String n =
        Normalizer.normalize(input, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9\\s-]", "")
            .trim()
            .replaceAll("\\s+", "-")
            .replaceAll("-+", "-");
    if (n.length() < 2) {
      return "product";
    }
    return n.length() > 96 ? n.substring(0, 96) : n;
  }

  private String uniqueSlug(UUID siteId, String base, UUID selfId) {
    String slug = base;
    int n = 1;
    while (true) {
      var existing = products.findBySiteIdAndSlug(siteId, slug);
      if (existing.isEmpty() || (selfId != null && existing.get().getId().equals(selfId))) {
        return slug;
      }
      n++;
      slug = base + "-" + n;
    }
  }

  private Site requireSite(String siteSlug) {
    return sites
        .findBySlug(siteSlug)
        .orElseThrow(() -> new IllegalArgumentException("Website không tồn tại"));
  }

  private Site requireOwnedSite(String siteSlug) {
    Site site = requireSite(siteSlug);
    var user = auth.requireUser();
    if (!auth.isAdmin() && !site.getOwner().getId().equals(user.getId())) {
      throw new IllegalArgumentException("Không có quyền truy cập website này");
    }
    return site;
  }

  private ProductListItemDto toListItem(Product p) {
    String thumb = p.getImages().isEmpty() ? "" : p.getImages().getFirst().getUrl();
    return new ProductListItemDto(
        p.getSlug(),
        p.getName(),
        p.getPriceMinor(),
        p.getCurrency(),
        p.getStock(),
        thumb,
        p.getShopeeUrl(),
        p.getStatus().name());
  }

  private ProductDetailDto toDetail(Product p) {
    List<ProductImageDto> images =
        p.getImages().stream().map(i -> new ProductImageDto(i.getUrl(), i.getSortOrder())).toList();
    List<ProductVariantDto> variants =
        p.getVariants().stream()
            .map(
                v ->
                    new ProductVariantDto(
                        v.getId().toString(),
                        v.getName(),
                        v.getSku(),
                        v.getPriceMinor() == null ? p.getPriceMinor() : v.getPriceMinor(),
                        v.getStock(),
                        v.getSortOrder()))
            .toList();
    return new ProductDetailDto(
        p.getSlug(),
        p.getName(),
        p.getDescription(),
        p.getPriceMinor(),
        p.getCurrency(),
        p.getStock(),
        images,
        variants,
        p.getShopeeUrl(),
        p.getShopeeItemId(),
        p.getUpdatedAt().toString());
  }
}
