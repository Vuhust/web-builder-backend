package com.sitebuilder.backend.service.tiktok;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

final class TikTokSignUtil {

  private TikTokSignUtil() {}

  static String sign(String appSecret, String path, Map<String, String> params, String body) {
    TreeMap<String, String> sorted = new TreeMap<>();
    if (params != null) {
      for (Map.Entry<String, String> entry : params.entrySet()) {
        String key = entry.getKey();
        if ("sign".equals(key) || "access_token".equals(key)) {
          continue;
        }
        sorted.put(key, entry.getValue() == null ? "" : entry.getValue());
      }
    }
    StringBuilder paramPart = new StringBuilder();
    for (Map.Entry<String, String> entry : sorted.entrySet()) {
      paramPart.append(entry.getKey()).append(entry.getValue());
    }
    if (body != null && !body.isBlank()) {
      paramPart.append(body);
    }
    String payload = appSecret + path + paramPart + appSecret;
    return hmacSha256Hex(appSecret, payload);
  }

  private static String hmacSha256Hex(String secret, String payload) {
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
      byte[] raw = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
      StringBuilder hex = new StringBuilder(raw.length * 2);
      for (byte b : raw) {
        hex.append(String.format("%02x", b));
      }
      return hex.toString();
    } catch (Exception e) {
      throw new IllegalStateException("TikTok sign failed", e);
    }
  }
}
