package com.sitebuilder.backend.service.shopee;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Crawl products via Shopee Seller Centre (banhang.shopee.vn) session cookies. */
@Component
public class ShopeeSellerClient {

  private static final Pattern SPC_CDS =
      Pattern.compile("(?:^|;\\s*)SPC_CDS=([^;]+)", Pattern.CASE_INSENSITIVE);

  private final ObjectMapper mapper;

  public ShopeeSellerClient(ObjectMapper mapper) {
    this.mapper = mapper;
  }

  public record SellerVariant(String name, String sku, long priceMinor, int stock) {}

  public record SellerProduct(
      long itemId,
      String name,
      String description,
      long priceMinor,
      int stock,
      List<String> imageRefs,
      List<SellerVariant> variants) {}

  public record SellerSessionInfo(long shopId, String shopName) {}

  public boolean hasUsableCookies(String cookieHeader) {
    return !normalizeCookie(cookieHeader).isBlank();
  }

  public SellerSessionInfo validateSession(String cookieHeader) {
    String cookies = normalizeCookie(cookieHeader);
    if (cookies.isBlank()) {
      throw new IllegalArgumentException("Thiếu cookie Seller Centre");
    }

    String spcCds = parseSpcCds(cookies).orElse("");
    String json =
        sellerGet(
            cookies,
            "https://banhang.shopee.vn/api/onboarding/local_onboard/v1/vn_onboard/shop/info"
                + (spcCds.isBlank() ? "" : "?SPC_CDS=" + urlEncode(spcCds)));
    JsonNode root = readJson(json);

    long shopId = root.path("shopid").asLong(root.path("shop_id").asLong(0));
    String shopName = root.path("shop_name").asString("");

    if (shopId <= 0 && root.path("code").asInt(-1) != 0) {
      JsonNode probe =
          readJson(
              sellerGet(
                  cookies,
                  listUrl(spcCds, 1, 1)));
      if (probe.path("code").asInt(-1) != 0) {
        String msg =
            probe.path("message").asString(probe.path("user_message").asString("Cookie không hợp lệ"));
        if (!parseSpcCds(cookies).isPresent()) {
          msg += " — thiếu SPC_CDS (lấy cookie từ banhang.shopee.vn/api/...)";
        }
        throw new IllegalArgumentException("Seller Centre: " + msg);
      }
      shopId = probe.path("data").path("shop_id").asLong(0);
    }

    return new SellerSessionInfo(shopId, shopName.isBlank() ? "Seller shop" : shopName);
  }

  public List<SellerProduct> listAllProducts(String cookieHeader) {
    String cookies = normalizeCookie(cookieHeader);
    String spcCds = parseSpcCds(cookies).orElse("");

    List<Long> productIds = new ArrayList<>();
    int page = 1;
    int totalPages = 1;
    while (page <= totalPages) {
      JsonNode root = readJson(sellerGet(cookies, listUrl(spcCds, page, 48)));
      assertSellerOk(root);
      JsonNode data = root.path("data");
      for (JsonNode row : data.path("products")) {
        long id = row.path("id").asLong(row.path("item_id").asLong(0));
        if (id > 0) {
          productIds.add(id);
        }
      }
      int total = data.path("page_info").path("total").asInt(productIds.size());
      totalPages = Math.max(1, (int) Math.ceil(total / 48.0));
      page++;
    }

    List<SellerProduct> out = new ArrayList<>();
    for (Long id : productIds) {
      getProductDetail(cookies, id).ifPresent(out::add);
    }
    return out;
  }

  public Optional<SellerProduct> getProductDetail(String cookieHeader, long productId) {
    String cookies = normalizeCookie(cookieHeader);
    String spcCds = parseSpcCds(cookies).orElse("");
    String url =
        "https://banhang.shopee.vn/api/v3/product/get_product_info?product_id="
            + productId
            + "&is_draft=false"
            + (spcCds.isBlank() ? "" : "&SPC_CDS=" + urlEncode(spcCds));
    JsonNode root = readJson(sellerGet(cookies, url));
    if (root.path("code").asInt(-1) != 0) {
      return Optional.empty();
    }
    JsonNode info = root.path("data").path("product_info");
    if (info.isMissingNode()) {
      return Optional.empty();
    }
    return Optional.of(parseProductInfo(info));
  }

  private static String listUrl(String spcCds, int page, int pageSize) {
    return "https://banhang.shopee.vn/api/v3/mpsku/list/get_product_list?SPC_CDS="
        + urlEncode(spcCds.isBlank() ? "1" : spcCds)
        + "&page_number="
        + page
        + "&page_size="
        + pageSize
        + "&list_type=live_all"
        + "&count_list_types=sold_out,banned,deboosted,deleted,unlisted,reviewing";
  }

  private SellerProduct parseProductInfo(JsonNode info) {
    long itemId = info.path("id").asLong(info.path("item_id").asLong(0));
    String name = info.path("name").asString("");
    String description =
        info.path("description").asString(info.path("description_info").path("description").asString(""));

    List<String> images = new ArrayList<>();
    JsonNode imgs = info.path("images");
    if (imgs.isArray()) {
      for (JsonNode img : imgs) {
        addImageRef(images, img);
      }
    }

    List<SellerVariant> variants = new ArrayList<>();
    JsonNode models = info.path("model_list");
    long minPrice = 0;
    int totalStock = 0;
    if (models.isArray() && !models.isEmpty()) {
      for (JsonNode model : models) {
        long price = parsePrice(model);
        int stock = parseStock(model);
        if (minPrice == 0 || (price > 0 && price < minPrice)) {
          minPrice = price;
        }
        totalStock += stock;
        variants.add(
            new SellerVariant(
                buildVariantName(info, model),
                model.path("sku").asString(model.path("model_sku").asString("")),
                price,
                stock));
      }
    } else {
      minPrice = parsePrice(info);
      totalStock = parseStock(info);
    }

    return new SellerProduct(itemId, name, description, minPrice, totalStock, images, variants);
  }

  private static String buildVariantName(JsonNode info, JsonNode model) {
    JsonNode tierIndex = model.path("tier_index");
    if (!tierIndex.isArray() || tierIndex.isEmpty()) {
      return model.path("name").asString(model.path("model_sku").asString("Mặc định"));
    }
    List<String> parts = new ArrayList<>();
    JsonNode tiers = info.path("tier_variation");
    if (tiers.isArray()) {
      for (int t = 0; t < tiers.size(); t++) {
        JsonNode tier = tiers.get(t);
        int idx = tierIndex.get(t).asInt(0);
        JsonNode options = tier.path("option_list");
        if (options.isArray() && idx < options.size()) {
          parts.add(options.get(idx).path("option").asString(""));
        }
      }
    }
    String joined = String.join(" / ", parts.stream().filter(s -> !s.isBlank()).toList());
    return joined.isBlank() ? model.path("model_sku").asString("Mặc định") : joined;
  }

  private static long parsePrice(JsonNode node) {
    JsonNode priceInfo = node.path("price_info");
    if (priceInfo.isObject()) {
      String normal = priceInfo.path("normal_price").asString("");
      if (!normal.isBlank()) {
        return parsePriceString(normal);
      }
    }
    return node.path("price").asLong(0);
  }

  private static long parsePriceString(String raw) {
    String digits = raw.split("\\.")[0].replaceAll("[^0-9]", "");
    return digits.isBlank() ? 0 : Long.parseLong(digits);
  }

  private static int parseStock(JsonNode node) {
    JsonNode detail = node.path("stock_detail");
    if (detail.isObject()) {
      return detail.path("total_available_stock").asInt(0);
    }
    return node.path("stock").asInt(0);
  }

  private static void addImageRef(List<String> images, JsonNode img) {
    if (img.isTextual()) {
      String s = img.asString("");
      if (!s.isBlank()) {
        images.add(s);
      }
    }
  }

  private void assertSellerOk(JsonNode root) {
    if (root.path("code").asInt(-1) != 0) {
      throw new IllegalArgumentException(
          "Seller API: " + root.path("message").asString(root.path("user_message").asString("unknown")));
    }
  }

  private String sellerGet(String cookieHeader, String url) {
    try {
      ProcessBuilder pb =
          new ProcessBuilder(
              "curl",
              "-sS",
              "--max-time",
              "45",
              "-H",
              "User-Agent: Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 Chrome/120.0.0.0 Safari/537.36",
              "-H",
              "Accept: application/json",
              "-H",
              "Referer: https://banhang.shopee.vn/",
              "-H",
              "Cookie: " + cookieHeader,
              url);
      Process p = pb.start();
      String body = new String(p.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
      p.waitFor();
      return body;
    } catch (Exception e) {
      return "{\"code\":-1,\"message\":\"" + e.getMessage() + "\"}";
    }
  }

  private JsonNode readJson(String json) {
    try {
      return mapper.readTree(json);
    } catch (Exception e) {
      return mapper.createObjectNode().put("code", -1).put("message", e.getMessage());
    }
  }

  public static Optional<String> parseSpcCds(String cookieHeader) {
    if (cookieHeader == null || cookieHeader.isBlank()) {
      return Optional.empty();
    }
    Matcher m = SPC_CDS.matcher(cookieHeader.trim());
    if (m.find()) {
      return Optional.of(m.group(1).trim());
    }
    return Optional.empty();
  }

  public static String normalizeCookie(String raw) {
    if (raw == null) {
      return "";
    }
    return raw.trim().replaceAll("\\s+", " ");
  }

  private static String urlEncode(String s) {
    return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
  }
}
