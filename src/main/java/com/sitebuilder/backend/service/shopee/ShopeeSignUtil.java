package com.sitebuilder.backend.service.shopee;

import java.nio.charset.StandardCharsets;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

final class ShopeeSignUtil {

  private ShopeeSignUtil() {}

  static String sign(String partnerKey, String baseString) {
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(partnerKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
      byte[] raw = mac.doFinal(baseString.getBytes(StandardCharsets.UTF_8));
      StringBuilder sb = new StringBuilder(raw.length * 2);
      for (byte b : raw) {
        sb.append(String.format("%02x", b));
      }
      return sb.toString();
    } catch (Exception e) {
      throw new IllegalStateException("Shopee sign failed", e);
    }
  }

  static String signAuth(long partnerId, String path, long timestamp, String partnerKey) {
    return sign(partnerKey, partnerId + path + timestamp);
  }

  static String signShopApi(
      long partnerId, String path, long timestamp, String accessToken, long shopId, String partnerKey) {
    return sign(partnerKey, partnerId + path + timestamp + accessToken + shopId);
  }
}
