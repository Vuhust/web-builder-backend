package com.sitebuilder.backend.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class LocalMediaStorage {

  private final Path uploadDir;
  private final String publicBase;

  public LocalMediaStorage(
      @Value("${app.upload-dir:uploads}") String uploadDir,
      @Value("${app.public-base-url:http://localhost:8080}") String publicBase)
      throws IOException {
    this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
    this.publicBase = publicBase.replaceAll("/$", "");
    Files.createDirectories(this.uploadDir);
  }

  public String saveBytes(byte[] data, String prefix, String ext) throws IOException {
    if (data == null || data.length == 0) {
      return "";
    }
    String stored =
        prefix
            + "-"
            + System.currentTimeMillis()
            + "-"
            + UUID.randomUUID().toString().substring(0, 8)
            + "."
            + ext;
    Files.write(uploadDir.resolve(stored), data);
    return publicBase + "/uploads/" + stored;
  }

  public String saveRemoteImage(String imageUrl, String prefix) {
    if (imageUrl == null || imageUrl.isBlank()) {
      return "";
    }
    try {
      java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
      java.net.http.HttpRequest req =
          java.net.http.HttpRequest.newBuilder(java.net.URI.create(imageUrl))
              .header("User-Agent", "Mozilla/5.0")
              .GET()
              .build();
      java.net.http.HttpResponse<byte[]> res =
          client.send(req, java.net.http.HttpResponse.BodyHandlers.ofByteArray());
      if (res.statusCode() < 200 || res.statusCode() >= 300) {
        return imageUrl;
      }
      String ext = imageUrl.contains(".png") ? "png" : "jpg";
      return saveBytes(res.body(), prefix, ext);
    } catch (Exception e) {
      return imageUrl;
    }
  }
}
