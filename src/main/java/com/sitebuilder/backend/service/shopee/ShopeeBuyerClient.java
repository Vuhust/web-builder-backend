package com.sitebuilder.backend.service.shopee;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Fetch shop products via Shopee buyer APIs (shopee.vn) using buyer session cookies. */
@Component
public class ShopeeBuyerClient {

  private static final String UA =
      "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 "
          + "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";

  private final ObjectMapper mapper;
  private final HttpClient http =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).followRedirects(HttpClient.Redirect.NORMAL).build();

  public ShopeeBuyerClient(ObjectMapper mapper) {
    this.mapper = mapper;
  }

  public record BuyerVariant(String name, String sku, long priceMinor, int stock) {}

  public record BuyerProduct(
      long itemId,
      long shopId,
      String name,
      String description,
      long priceMinor,
      int stock,
      List<String> imageRefs,
      List<BuyerVariant> variants) {}

  public record BuyerShop(long shopId, String username, String name) {}

  public static String normalizeCookie(String raw) {
    if (raw == null) {
      return "";
    }
    return raw.trim().replaceAll("\\s+", " ");
  }

  public BuyerShop resolveShop(String cookieHeader, String username) {
    String cookies = normalizeCookie(cookieHeader);
    if (cookies.isBlank()) {
      throw new IllegalArgumentException("Thiếu cookie người mua shopee.vn");
    }
    String user = username == null ? "" : username.trim().toLowerCase();
    if (user.isBlank()) {
      throw new IllegalArgumentException("Thiếu shop username (vd: kiliggifts)");
    }

    JsonNode root =
        readJson(
            get(
                cookies,
                "https://shopee.vn/api/v4/shop/get_shop_detail?username=" + urlEncode(user),
                "https://shopee.vn/" + user));
    assertOk(root, "get_shop_detail");

    JsonNode data = root.path("data");
    long shopId = data.path("shopid").asLong(data.path("shop_id").asLong(0));
    String shopName = data.path("name").asString(data.path("account").path("username").asString(user));
    if (shopId <= 0) {
      throw new IllegalArgumentException("Không lấy được shop_id cho @" + user);
    }
    return new BuyerShop(shopId, user, shopName);
  }

  public Map<String, Object> testSession(String cookieHeader, String username) {
    BuyerShop shop = resolveShop(cookieHeader, username);
    JsonNode probe =
        readJson(
            get(
                cookieHeader,
                listUrl(shop.shopId(), 0, 1),
                "https://shopee.vn/" + shop.username()));
    return Map.of(
        "shopId", shop.shopId(),
        "shopName", shop.name(),
        "shopUsername", shop.username(),
        "apiOk", probe.path("error").asInt(-1) == 0,
        "apiError", probe.path("error").asInt(-1));
  }

  public List<BuyerProduct> listAllProducts(String cookieHeader, String username) {
    BuyerShop shop = resolveShop(cookieHeader, username);
    String cookies = normalizeCookie(cookieHeader);

    List<Long> itemIds = new ArrayList<>();
    int offset = 0;
    int pageSize = 30;
    boolean nomore = false;
    while (!nomore) {
      JsonNode root = readJson(get(cookies, listUrl(shop.shopId(), offset, pageSize), shopReferer(shop)));
      assertOk(root, "search_items");
      JsonNode items = root.path("items");
      if (!items.isArray() || items.isEmpty()) {
        break;
      }
      for (JsonNode row : items) {
        JsonNode basic = row.path("item_basic");
        long id = basic.path("itemid").asLong(basic.path("item_id").asLong(0));
        if (id > 0) {
          itemIds.add(id);
        }
      }
      nomore = root.path("nomore").asBoolean(false);
      offset += pageSize;
      if (offset > 500) {
        break;
      }
    }

    if (itemIds.isEmpty()) {
      return List.of();
    }

    List<BuyerProduct> out = new ArrayList<>();
    for (Long itemId : itemIds) {
      getProduct(cookies, shop.shopId(), itemId)
          .or(() -> getProductFromListRow(cookies, shop, itemId))
          .ifPresent(out::add);
    }
    return out;
  }

  public Optional<BuyerProduct> getProduct(String cookieHeader, long shopId, long itemId) {
    String cookies = normalizeCookie(cookieHeader);
    JsonNode root =
        readJson(
            get(
                cookies,
                "https://shopee.vn/api/v4/pdp/get_pc?item_id="
                    + itemId
                    + "&shop_id="
                    + shopId
                    + "&tz_offset_minutes=420",
                "https://shopee.vn/product/" + shopId + "/" + itemId));
    if (root.path("error").asInt(-1) != 0) {
      return Optional.empty();
    }
    JsonNode item = root.path("data").path("item");
    if (item.isMissingNode() || item.isEmpty()) {
      item = root.path("item");
    }
    if (item.isMissingNode() || item.isEmpty()) {
      return Optional.empty();
    }
    return Optional.of(parsePdpItem(item, shopId));
  }

  private Optional<BuyerProduct> getProductFromListRow(String cookies, BuyerShop shop, long itemId) {
    JsonNode root = readJson(get(cookies, listUrl(shop.shopId(), 0, 50), shopReferer(shop)));
    if (root.path("error").asInt(-1) != 0) {
      return Optional.empty();
    }
    for (JsonNode row : root.path("items")) {
      JsonNode basic = row.path("item_basic");
      if (basic.path("itemid").asLong(0) == itemId) {
        return Optional.of(parseItemBasic(basic, shop.shopId()));
      }
    }
    return Optional.empty();
  }

  private BuyerProduct parsePdpItem(JsonNode item, long shopId) {
    long itemId = item.path("item_id").asLong(item.path("itemid").asLong(0));
    String name = item.path("title").asString(item.path("name").asString(""));
    String description =
        item.path("description").asString(item.path("rich_text_description").path("paragraph_list").asString(""));

    List<String> images = new ArrayList<>();
    JsonNode productImages = item.path("images");
    if (productImages.isArray()) {
      for (JsonNode img : productImages) {
        addImageRef(images, img);
      }
    }
    JsonNode imageInfo = item.path("image");
    if (imageInfo.isTextual()) {
      addImageRef(images, imageInfo);
    }

    List<BuyerVariant> variants = new ArrayList<>();
    JsonNode models = item.path("models");
    long minPrice = 0;
    int totalStock = 0;
    if (models.isArray() && !models.isEmpty()) {
      for (JsonNode model : models) {
        long price = shopeePriceToMinor(model.path("price").asLong(0));
        if (price == 0) {
          price = shopeePriceToMinor(model.path("price_before_discount").asLong(0));
        }
        int stock = model.path("stock").asInt(model.path("normal_stock").asInt(0));
        if (minPrice == 0 || (price > 0 && price < minPrice)) {
          minPrice = price;
        }
        totalStock += stock;
        variants.add(
            new BuyerVariant(
                buildVariantName(item, model),
                model.path("sku").asString(""),
                price,
                stock));
      }
    } else {
      minPrice = shopeePriceToMinor(item.path("price").asLong(0));
      totalStock = item.path("stock").asInt(0);
    }

    return new BuyerProduct(itemId, shopId, name, description, minPrice, totalStock, images, variants);
  }

  private BuyerProduct parseItemBasic(JsonNode basic, long shopId) {
    long itemId = basic.path("itemid").asLong(basic.path("item_id").asLong(0));
    String name = basic.path("name").asString("");
    long price = shopeePriceToMinor(basic.path("price").asLong(0));
    int stock = basic.path("stock").asInt(0);
    List<String> images = new ArrayList<>();
    addImageRef(images, basic.path("image"));
    JsonNode imgs = basic.path("images");
    if (imgs.isArray()) {
      for (JsonNode img : imgs) {
        addImageRef(images, img);
      }
    }
    return new BuyerProduct(itemId, shopId, name, "", price, stock, images, List.of());
  }

  private static String buildVariantName(JsonNode item, JsonNode model) {
    JsonNode tierIndex = model.path("extinfo").path("tier_index");
    if (!tierIndex.isArray() || tierIndex.isEmpty()) {
      return model.path("name").asString("Mặc định");
    }
    List<String> parts = new ArrayList<>();
    JsonNode tiers = item.path("tier_variations");
    if (tiers.isArray()) {
      for (int t = 0; t < tiers.size(); t++) {
        JsonNode tier = tiers.get(t);
        int idx = tierIndex.get(t).asInt(0);
        JsonNode options = tier.path("options");
        if (options.isArray() && idx < options.size()) {
          parts.add(options.get(idx).asString(""));
        }
      }
    }
    String joined = String.join(" / ", parts.stream().filter(s -> !s.isBlank()).toList());
    return joined.isBlank() ? "Mặc định" : joined;
  }

  private static long shopeePriceToMinor(long raw) {
    if (raw <= 0) {
      return 0;
    }
    // Shopee encodes VND as price * 100000 (e.g. 9900000 -> 99000 dong)
    return raw >= 100_000 ? raw / 100_000 : raw;
  }

  private static void addImageRef(List<String> images, JsonNode img) {
    if (img == null || img.isMissingNode()) {
      return;
    }
    if (img.isTextual()) {
      String s = img.asString("");
      if (!s.isBlank()) {
        images.add(s);
      }
    }
  }

  private static String listUrl(long shopId, int offset, int limit) {
    return "https://shopee.vn/api/v4/shop/search_items?"
        + "filter_sold_out=1&limit="
        + limit
        + "&offset="
        + offset
        + "&order=desc&shopid="
        + shopId
        + "&sort_by=pop&use_case=1";
  }

  private static String shopReferer(BuyerShop shop) {
    return "https://shopee.vn/" + shop.username();
  }

  private void assertOk(JsonNode root, String api) {
    int err = root.path("error").asInt(-1);
    if (err != 0) {
      String msg =
          root.path("error_msg").asString(
              root.path("message").asString("Shopee error " + err));
      if (err == 90309999) {
        msg +=
            " — cookie/anti-bot: cần cookie shopee.vn còn hạn (SPC_EC, SPC_SI…) và gọi như trình duyệt";
      }
      throw new IllegalArgumentException(api + ": " + msg);
    }
  }

  private String get(String cookieHeader, String url, String referer) {
    try {
      HttpRequest request =
          HttpRequest.newBuilder(URI.create(url))
              .timeout(Duration.ofSeconds(45))
              .header("User-Agent", UA)
              .header("Accept", "application/json")
              .header("Accept-Language", "vi-VN,vi;q=0.9,en-US;q=0.8,en;q=0.7")
              .header("Referer", referer)
              .header("x-api-source", "pc")
              .header("x-shopee-language", "vi")
              .header("x-requested-with", "XMLHttpRequest")
              .header("Cookie", cookieHeader)
              .GET()
              .build();
      HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
      return response.body();
    } catch (Exception e) {
      return "{\"error\":-1,\"error_msg\":\"" + e.getMessage() + "\"}";
    }
  }

  private JsonNode readJson(String json) {
    try {
      return mapper.readTree(json);
    } catch (Exception e) {
      return mapper.createObjectNode().put("error", -1).put("error_msg", e.getMessage());
    }
  }

  private static String urlEncode(String s) {
    return URLEncoder.encode(s, StandardCharsets.UTF_8);
  }
}
