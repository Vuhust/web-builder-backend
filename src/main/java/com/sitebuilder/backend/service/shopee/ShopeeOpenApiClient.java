package com.sitebuilder.backend.service.shopee;

import com.sitebuilder.backend.config.ShopeeProperties;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class ShopeeOpenApiClient {

  public record TokenPair(String accessToken, String refreshToken, long expireIn) {}

  public record OpenProduct(
      long itemId,
      String name,
      String description,
      long priceMinor,
      int stock,
      List<String> imageUrls,
      List<OpenVariant> variants) {}

  public record OpenVariant(String name, String sku, long priceMinor, int stock) {}

  private final ShopeeProperties props;
  private final ObjectMapper mapper;
  private final HttpClient http =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();

  public ShopeeOpenApiClient(ShopeeProperties props, ObjectMapper mapper) {
    this.props = props;
    this.mapper = mapper;
  }

  public String buildAuthorizeUrl(String redirectUri, String state) {
    long ts = System.currentTimeMillis() / 1000;
    String path = "/api/v2/shop/auth_partner";
    String sign = ShopeeSignUtil.signAuth(props.partnerId(), path, ts, props.partnerKey());
    String redirect = URLEncoder.encode(redirectUri, StandardCharsets.UTF_8);
    String stateEnc = state == null || state.isBlank() ? "" : "&state=" + urlEnc(state);
    return props.authHost()
        + path
        + "?partner_id="
        + props.partnerId()
        + "&timestamp="
        + ts
        + "&sign="
        + sign
        + "&redirect="
        + redirect
        + stateEnc;
  }

  public TokenPair exchangeToken(String code, long shopId) {
    long ts = System.currentTimeMillis() / 1000;
    String path = "/api/v2/auth/token/get";
    String sign = ShopeeSignUtil.signAuth(props.partnerId(), path, ts, props.partnerKey());
    String url =
        props.apiHost()
            + path
            + "?partner_id="
            + props.partnerId()
            + "&timestamp="
            + ts
            + "&sign="
            + sign;
    String body =
        mapper
            .createObjectNode()
            .put("code", code)
            .put("shop_id", shopId)
            .put("partner_id", props.partnerId())
            .toString();
    JsonNode root = postJson(url, body);
    assertOk(root);
    return new TokenPair(
        root.path("access_token").asString(""),
        root.path("refresh_token").asString(""),
        root.path("expire_in").asLong(14400));
  }

  public TokenPair refreshToken(String refreshToken, long shopId) {
    long ts = System.currentTimeMillis() / 1000;
    String path = "/api/v2/auth/access_token/get";
    String sign = ShopeeSignUtil.signAuth(props.partnerId(), path, ts, props.partnerKey());
    String url =
        props.apiHost()
            + path
            + "?partner_id="
            + props.partnerId()
            + "&timestamp="
            + ts
            + "&sign="
            + sign;
    String body =
        mapper
            .createObjectNode()
            .put("refresh_token", refreshToken)
            .put("shop_id", shopId)
            .put("partner_id", props.partnerId())
            .toString();
    JsonNode root = postJson(url, body);
    assertOk(root);
    return new TokenPair(
        root.path("access_token").asString(""),
        root.path("refresh_token").asString(""),
        root.path("expire_in").asLong(14400));
  }

  public String getShopName(long shopId, String accessToken) {
    long ts = System.currentTimeMillis() / 1000;
    String path = "/api/v2/shop/get_shop_info";
    String sign =
        ShopeeSignUtil.signShopApi(
            props.partnerId(), path, ts, accessToken, shopId, props.partnerKey());
    String url =
        props.apiHost()
            + path
            + "?partner_id="
            + props.partnerId()
            + "&timestamp="
            + ts
            + "&sign="
            + sign
            + "&access_token="
            + urlEnc(accessToken)
            + "&shop_id="
            + shopId;
    JsonNode root = getJson(url);
    if (root.path("error").asText("").isBlank() && root.has("response")) {
      return root.path("response").path("shop_name").asString("");
    }
    return "";
  }

  public List<OpenProduct> listAllProducts(long shopId, String accessToken) {
    List<Long> itemIds = new ArrayList<>();
    int offset = 0;
    int pageSize = 50;
    boolean hasMore = true;
    while (hasMore) {
      JsonNode page = fetchItemListPage(shopId, accessToken, offset, pageSize);
      JsonNode list = page.path("response").path("item");
      if (!list.isArray() || list.isEmpty()) {
        break;
      }
      for (JsonNode row : list) {
        itemIds.add(row.path("item_id").asLong());
      }
      hasMore = page.path("response").path("has_next_page").asBoolean(false);
      offset += pageSize;
      if (itemIds.size() > 5000) {
        break;
      }
    }

    List<OpenProduct> out = new ArrayList<>();
    for (int i = 0; i < itemIds.size(); i += 50) {
      List<Long> batch = itemIds.subList(i, Math.min(i + 50, itemIds.size()));
      out.addAll(fetchItemDetails(shopId, accessToken, batch));
    }
    return out;
  }

  private JsonNode fetchItemListPage(long shopId, String accessToken, int offset, int pageSize) {
    long ts = System.currentTimeMillis() / 1000;
    String path = "/api/v2/product/get_item_list";
    String sign =
        ShopeeSignUtil.signShopApi(
            props.partnerId(), path, ts, accessToken, shopId, props.partnerKey());
    String url =
        props.apiHost()
            + path
            + "?partner_id="
            + props.partnerId()
            + "&timestamp="
            + ts
            + "&sign="
            + sign
            + "&access_token="
            + urlEnc(accessToken)
            + "&shop_id="
            + shopId
            + "&offset="
            + offset
            + "&page_size="
            + pageSize
            + "&item_status=NORMAL";
    JsonNode root = getJson(url);
    assertOk(root);
    return root;
  }

  private List<OpenProduct> fetchItemDetails(long shopId, String accessToken, List<Long> itemIds) {
    long ts = System.currentTimeMillis() / 1000;
    String path = "/api/v2/product/get_item_base_info";
    String sign =
        ShopeeSignUtil.signShopApi(
            props.partnerId(), path, ts, accessToken, shopId, props.partnerKey());
    String idList = itemIds.stream().map(String::valueOf).reduce((a, b) -> a + "," + b).orElse("");
    String url =
        props.apiHost()
            + path
            + "?partner_id="
            + props.partnerId()
            + "&timestamp="
            + ts
            + "&sign="
            + sign
            + "&access_token="
            + urlEnc(accessToken)
            + "&shop_id="
            + shopId
            + "&item_id_list="
            + idList;
    JsonNode root = getJson(url);
    assertOk(root);

    Map<Long, OpenProduct> map = new LinkedHashMap<>();
    for (JsonNode item : root.path("response").path("item_list")) {
      long itemId = item.path("item_id").asLong();
      String name = item.path("item_name").asString("");
      String desc = item.path("description").asString("");
      long price = parsePrice(item);
      int stock = item.path("stock_info_v2").path("summary_info").path("total_available_stock").asInt(0);
      List<String> images = new ArrayList<>();
      for (JsonNode img : item.path("image").path("image_url_list")) {
        images.add(img.asString());
      }
      map.put(
          itemId,
          new OpenProduct(itemId, name, desc, price, stock, images, List.of()));

      if (item.path("has_model").asBoolean(false)) {
        map.put(itemId, fetchModels(shopId, accessToken, itemId, map.get(itemId)));
      }
    }
    return new ArrayList<>(map.values());
  }

  private OpenProduct fetchModels(long shopId, String accessToken, long itemId, OpenProduct base) {
    long ts = System.currentTimeMillis() / 1000;
    String path = "/api/v2/product/get_model_list";
    String sign =
        ShopeeSignUtil.signShopApi(
            props.partnerId(), path, ts, accessToken, shopId, props.partnerKey());
    String url =
        props.apiHost()
            + path
            + "?partner_id="
            + props.partnerId()
            + "&timestamp="
            + ts
            + "&sign="
            + sign
            + "&access_token="
            + urlEnc(accessToken)
            + "&shop_id="
            + shopId
            + "&item_id="
            + itemId;
    JsonNode root = getJson(url);
    if (!root.path("error").asText("").isBlank()) {
      return base;
    }
    List<OpenVariant> variants = new ArrayList<>();
    int totalStock = 0;
    long minPrice = base.priceMinor();
    JsonNode tierVar = root.path("response").path("tier_variation");
    for (JsonNode model : root.path("response").path("model")) {
      String sku = model.path("model_sku").asString("");
      long price = parseModelPrice(model);
      if (price > 0 && (minPrice == 0 || price < minPrice)) {
        minPrice = price;
      }
      int stock =
          model.path("stock_info_v2").path("summary_info").path("total_available_stock").asInt(0);
      totalStock += stock;
      String variantName = buildVariantName(tierVar, model.path("tier_index"));
      variants.add(new OpenVariant(variantName, sku, price, stock));
    }
    return new OpenProduct(
        base.itemId(),
        base.name(),
        base.description(),
        minPrice > 0 ? minPrice : base.priceMinor(),
        totalStock > 0 ? totalStock : base.stock(),
        base.imageUrls(),
        variants);
  }

  private static String buildVariantName(JsonNode tierVar, JsonNode tierIndex) {
    if (!tierVar.isArray() || !tierIndex.isArray()) {
      return "Mặc định";
    }
    List<String> parts = new ArrayList<>();
    for (int i = 0; i < tierIndex.size() && i < tierVar.size(); i++) {
      int idx = tierIndex.get(i).asInt(0);
      JsonNode options = tierVar.get(i).path("option_list");
      if (options.isArray() && idx < options.size()) {
        parts.add(options.get(idx).path("option").asString(""));
      }
    }
    String joined = String.join(" / ", parts.stream().filter(s -> !s.isBlank()).toList());
    return joined.isBlank() ? "Mặc định" : joined;
  }

  private static long parsePrice(JsonNode item) {
    JsonNode infos = item.path("price_info");
    if (infos.isArray() && !infos.isEmpty()) {
      JsonNode p = infos.get(0);
      long current = p.path("current_price").asLong(0);
      if (current > 0) {
        return current;
      }
      return p.path("original_price").asLong(0);
    }
    return 0;
  }

  private static long parseModelPrice(JsonNode model) {
    JsonNode infos = model.path("price_info");
    if (infos.isArray() && !infos.isEmpty()) {
      return infos.get(0).path("current_price").asLong(0);
    }
    return 0;
  }

  private JsonNode getJson(String url) {
    try {
      HttpRequest req =
          HttpRequest.newBuilder(URI.create(url))
              .timeout(Duration.ofSeconds(30))
              .GET()
              .header("Content-Type", "application/json")
              .build();
      HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
      return mapper.readTree(res.body());
    } catch (Exception e) {
      return mapper.createObjectNode().put("error", e.getMessage());
    }
  }

  private JsonNode postJson(String url, String body) {
    try {
      HttpRequest req =
          HttpRequest.newBuilder(URI.create(url))
              .timeout(Duration.ofSeconds(30))
              .POST(HttpRequest.BodyPublishers.ofString(body))
              .header("Content-Type", "application/json")
              .build();
      HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
      return mapper.readTree(res.body());
    } catch (Exception e) {
      return mapper.createObjectNode().put("error", e.getMessage());
    }
  }

  private void assertOk(JsonNode root) {
    if (!root.has("error")) {
      return;
    }
    JsonNode errNode = root.get("error");
    if (errNode.isNumber() && errNode.asInt() != 0) {
      throw apiError(root);
    }
    if (errNode.isTextual()) {
      String err = errNode.asString("");
      if (!err.isBlank() && !"0".equals(err)) {
        throw apiError(root);
      }
    }
  }

  private IllegalArgumentException apiError(JsonNode root) {
    return new IllegalArgumentException(
        "Shopee API: " + root.path("error").asString("") + " — " + root.path("message").asString(""));
  }

  private static String urlEnc(String s) {
    return URLEncoder.encode(s, StandardCharsets.UTF_8);
  }
}
