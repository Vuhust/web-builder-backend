package com.sitebuilder.backend.service.tiktok;

import com.sitebuilder.backend.config.TikTokProperties;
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
public class TikTokOpenApiClient {

  public record TokenPair(String accessToken, String refreshToken, long accessTokenExpireIn) {}

  public record AuthorizedShop(String shopId, String shopCipher, String shopName, String region) {}

  public record OpenProduct(
      String productId,
      String name,
      String description,
      long priceMinor,
      int stock,
      List<String> imageUrls,
      List<OpenVariant> variants) {}

  public record OpenVariant(String name, String sku, long priceMinor, int stock) {}

  private final TikTokProperties props;
  private final ObjectMapper mapper;
  private final HttpClient http =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();

  public TikTokOpenApiClient(TikTokProperties props, ObjectMapper mapper) {
    this.props = props;
    this.mapper = mapper;
  }

  public String buildAuthorizeUrl(String state) {
    String base = props.authHost();
    if (base == null || base.isBlank()) {
      base = "https://services.tiktokshop.com";
    }
    String statePart =
        state == null || state.isBlank()
            ? ""
            : "&state=" + URLEncoder.encode(state, StandardCharsets.UTF_8);
    return base
        + "/open/authorize?service_id="
        + urlEnc(props.serviceId())
        + statePart;
  }

  public TokenPair exchangeToken(String authCode) {
    Map<String, String> params = new LinkedHashMap<>();
    params.put("app_key", props.appKey());
    params.put("app_secret", props.appSecret());
    params.put("auth_code", authCode);
    params.put("grant_type", "authorized_code");
    JsonNode root = getTokenJson("/api/v2/token/get", params);
    assertOk(root);
    JsonNode data = root.path("data");
    return new TokenPair(
        data.path("access_token").asString(""),
        data.path("refresh_token").asString(""),
        data.path("access_token_expire_in").asLong(86400));
  }

  public TokenPair refreshToken(String refreshToken) {
    Map<String, String> params = new LinkedHashMap<>();
    params.put("app_key", props.appKey());
    params.put("app_secret", props.appSecret());
    params.put("refresh_token", refreshToken);
    params.put("grant_type", "refresh_token");
    JsonNode root = getTokenJson("/api/v2/token/refresh", params);
    assertOk(root);
    JsonNode data = root.path("data");
    return new TokenPair(
        data.path("access_token").asString(""),
        data.path("refresh_token").asString(""),
        data.path("access_token_expire_in").asLong(86400));
  }

  private JsonNode getTokenJson(String path, Map<String, String> params) {
    String host = props.tokenHost();
    if (host == null || host.isBlank()) {
      host = "https://auth.tiktok-shops.com";
    }
    StringBuilder sb = new StringBuilder(host).append(path).append("?");
    boolean first = true;
    for (Map.Entry<String, String> e : params.entrySet()) {
      if (!first) {
        sb.append("&");
      }
      first = false;
      sb.append(urlEnc(e.getKey())).append("=").append(urlEnc(e.getValue()));
    }
    HttpRequest req =
        HttpRequest.newBuilder(URI.create(sb.toString())).timeout(Duration.ofSeconds(30)).GET().build();
    return send(req);
  }

  public List<AuthorizedShop> listAuthorizedShops(String accessToken) {
    String path = "/authorization/202309/shops";
    long ts = System.currentTimeMillis() / 1000;
    Map<String, String> params = new LinkedHashMap<>();
    params.put("app_key", props.appKey());
    params.put("timestamp", String.valueOf(ts));
    params.put("sign", TikTokSignUtil.sign(props.appSecret(), path, params, null));
    JsonNode root = getJson(path, params, accessToken, null);
    assertOk(root);
    List<AuthorizedShop> shops = new ArrayList<>();
    for (JsonNode shop : root.path("data").path("shops")) {
      shops.add(
          new AuthorizedShop(
              shop.path("id").asString(""),
              shop.path("cipher").asString(""),
              shop.path("name").asString(""),
              shop.path("region").asString("")));
    }
    return shops;
  }

  public List<String> listAllProductIds(String accessToken, String shopCipher) {
    List<String> ids = new ArrayList<>();
    String pageToken = null;
    do {
      String path = "/product/202502/products/search";
      long ts = System.currentTimeMillis() / 1000;
      Map<String, String> params = new LinkedHashMap<>();
      params.put("app_key", props.appKey());
      params.put("page_size", "50");
      params.put("shop_cipher", shopCipher);
      params.put("timestamp", String.valueOf(ts));
      if (pageToken != null && !pageToken.isBlank()) {
        params.put("page_token", pageToken);
      }
      String body = "{\"status\":\"ALL\"}";
      params.put("sign", TikTokSignUtil.sign(props.appSecret(), path, params, body));
      JsonNode root = postJson(path, params, accessToken, body);
      assertOk(root);
      JsonNode data = root.path("data");
      for (JsonNode p : data.path("products")) {
        String id = p.path("id").asString("");
        if (!id.isBlank()) {
          ids.add(id);
        }
      }
      pageToken = data.path("next_page_token").asString(null);
      if (pageToken != null && pageToken.isBlank()) {
        pageToken = null;
      }
    } while (pageToken != null);
    return ids;
  }

  public OpenProduct getProduct(String accessToken, String shopCipher, String productId) {
    String path = "/product/202309/products/" + productId;
    long ts = System.currentTimeMillis() / 1000;
    Map<String, String> params = new LinkedHashMap<>();
    params.put("app_key", props.appKey());
    params.put("shop_cipher", shopCipher);
    params.put("timestamp", String.valueOf(ts));
    params.put("sign", TikTokSignUtil.sign(props.appSecret(), path, params, null));
    JsonNode root = getJson(path, params, accessToken, null);
    assertOk(root);
    return parseProduct(root.path("data"));
  }

  private OpenProduct parseProduct(JsonNode data) {
    String productId = data.path("id").asString("");
    String name = data.path("title").asString("");
    if (name.isBlank()) {
      name = data.path("product_name").asString("TikTok product " + productId);
    }
    String description = data.path("description").asString("");
    List<String> images = new ArrayList<>();
    for (JsonNode img : data.path("main_images")) {
      JsonNode urls = img.path("urls");
      if (urls.isArray() && !urls.isEmpty()) {
        images.add(urls.get(0).asString(""));
      } else if (img.has("uri")) {
        String uri = img.path("uri").asString("");
        if (!uri.isBlank()) {
          images.add(uri.startsWith("http") ? uri : "https://p16-oec-va.tiktokcdn.com/" + uri);
        }
      }
    }
    List<OpenVariant> variants = new ArrayList<>();
    long minPrice = 0;
    int totalStock = 0;
    for (JsonNode sku : data.path("skus")) {
      String skuName = sku.path("sales_attributes").isArray() && !sku.path("sales_attributes").isEmpty()
          ? sku.path("sales_attributes").get(0).path("value_name").asString("")
          : sku.path("seller_sku").asString("Default");
      if (skuName.isBlank()) {
        skuName = "Default";
      }
      long price = parsePriceMinor(sku.path("price"));
      int stock = 0;
      for (JsonNode inv : sku.path("inventory")) {
        stock += inv.path("quantity").asInt(0);
      }
      variants.add(new OpenVariant(skuName, sku.path("seller_sku").asString(""), price, stock));
      if (price > 0 && (minPrice == 0 || price < minPrice)) {
        minPrice = price;
      }
      totalStock += stock;
    }
    if (minPrice == 0 && !variants.isEmpty()) {
      minPrice = variants.get(0).priceMinor();
    }
    return new OpenProduct(productId, name, description, minPrice, totalStock, images, variants);
  }

  private static long parsePriceMinor(JsonNode priceNode) {
    if (priceNode.isMissingNode()) {
      return 0;
    }
    String sale = priceNode.path("sale_price").asString("");
    if (sale.isBlank()) {
      sale = priceNode.path("tax_exclusive_price").asString("");
    }
    if (sale.isBlank()) {
      return priceNode.path("amount").asLong(0);
    }
    try {
      if (sale.contains(".")) {
        return Math.round(Double.parseDouble(sale) * 100);
      }
      return Long.parseLong(sale.replaceAll("[^0-9]", ""));
    } catch (NumberFormatException e) {
      return 0;
    }
  }

  private JsonNode getJson(
      String path, Map<String, String> params, String accessToken, String body) {
    String url = buildUrl(path, params);
    HttpRequest.Builder req =
        HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(30)).GET();
    if (accessToken != null && !accessToken.isBlank()) {
      req.header("x-tts-access-token", accessToken);
    }
    if (body != null) {
      req.header("Content-Type", "application/json");
    }
    return send(req.build());
  }

  private JsonNode postJson(String path, Map<String, String> params, String accessToken, String body) {
    String url = buildUrl(path, params);
    HttpRequest.Builder req =
        HttpRequest.newBuilder(URI.create(url))
            .timeout(Duration.ofSeconds(30))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body == null ? "{}" : body));
    if (accessToken != null && !accessToken.isBlank()) {
      req.header("x-tts-access-token", accessToken);
    }
    return send(req.build());
  }

  private JsonNode send(HttpRequest request) {
    try {
      HttpResponse<String> res = http.send(request, HttpResponse.BodyHandlers.ofString());
      JsonNode root = mapper.readTree(res.body());
      if (res.statusCode() >= 400) {
        throw new IllegalArgumentException(
            "TikTok HTTP "
                + res.statusCode()
                + ": "
                + root.path("message").asString(res.body()));
      }
      return root;
    } catch (IllegalArgumentException e) {
      throw e;
    } catch (Exception e) {
      throw new IllegalArgumentException("TikTok request failed: " + e.getMessage(), e);
    }
  }

  private String buildUrl(String path, Map<String, String> params) {
    String host = props.apiHost();
    if (host == null || host.isBlank()) {
      host = "https://open-api.tiktokglobalshop.com";
    }
    StringBuilder sb = new StringBuilder(host).append(path).append("?");
    boolean first = true;
    for (Map.Entry<String, String> e : params.entrySet()) {
      if (!first) {
        sb.append("&");
      }
      first = false;
      sb.append(urlEnc(e.getKey())).append("=").append(urlEnc(e.getValue()));
    }
    return sb.toString();
  }

  private static void assertOk(JsonNode root) {
    int code = root.path("code").asInt(-1);
    if (code != 0) {
      throw new IllegalArgumentException(
          "TikTok API error " + code + ": " + root.path("message").asString("unknown"));
    }
  }

  private static String urlEnc(String v) {
    return URLEncoder.encode(v == null ? "" : v, StandardCharsets.UTF_8);
  }
}
