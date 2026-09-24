package com.sitebuilder.backend.web;

import com.sitebuilder.backend.domain.MediaFile;
import com.sitebuilder.backend.domain.MediaKind;
import com.sitebuilder.backend.domain.User;
import com.sitebuilder.backend.repository.MediaFileRepository;
import com.sitebuilder.backend.security.AuthSupport;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

  private final MediaFileRepository media;
  private final AuthSupport authSupport;
  private final Path uploadDir;
  private final String publicBase;

  public UploadController(
      MediaFileRepository media,
      AuthSupport authSupport,
      @Value("${app.upload-dir:uploads}") String uploadDir,
      @Value("${app.public-base-url:http://localhost:8080}") String publicBase)
      throws IOException {
    this.media = media;
    this.authSupport = authSupport;
    this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
    this.publicBase = publicBase.replaceAll("/$", "");
    Files.createDirectories(this.uploadDir);
  }

  @GetMapping
  public ApiResponse<List<Map<String, Object>>> list() {
    User owner = authSupport.requireUser();
    List<Map<String, Object>> items =
        media.findByOwnerIdOrderByCreatedAtDesc(owner.getId()).stream()
            .map(
                m ->
                    Map.<String, Object>of(
                        "name",
                        m.getFilename(),
                        "url",
                        m.getUrl(),
                        "size",
                        m.getSizeBytes(),
                        "updatedAt",
                        m.getCreatedAt().toString(),
                        "type",
                        m.getKind() == MediaKind.VIDEO ? "video" : "image"))
            .toList();
    return ApiResponse.ok(items);
  }

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<ApiResponse<Map<String, Object>>> upload(
      @RequestParam("file") MultipartFile file) throws IOException {
    if (file.isEmpty()) {
      return ResponseEntity.badRequest().body(ApiResponse.fail("Missing file"));
    }
    String contentType = file.getContentType() == null ? "" : file.getContentType();
    MediaKind kind =
        contentType.startsWith("video/")
            ? MediaKind.VIDEO
            : contentType.startsWith("image/") ? MediaKind.IMAGE : MediaKind.OTHER;
    if (kind == MediaKind.OTHER) {
      return ResponseEntity.badRequest().body(ApiResponse.fail("Unsupported file type"));
    }

    String original = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
    String safe = original.replaceAll("[^a-zA-Z0-9._-]", "_");
    String stored =
        System.currentTimeMillis()
            + "-"
            + UUID.randomUUID().toString().substring(0, 8)
            + "-"
            + safe;
    Path dest = uploadDir.resolve(stored);
    Files.copy(file.getInputStream(), dest);

    String url = publicBase + "/uploads/" + stored;
    MediaFile row = new MediaFile();
    row.setOwner(authSupport.requireUser());
    row.setS3Bucket("local");
    row.setS3Key(stored);
    row.setUrl(url);
    row.setFilename(stored);
    row.setMimeType(contentType);
    row.setSizeBytes(file.getSize());
    row.setKind(kind);
    media.save(row);

    return ResponseEntity.ok(
        ApiResponse.ok(
            Map.of(
                "name", stored,
                "url", url,
                "size", file.getSize(),
                "type", kind == MediaKind.VIDEO ? "video" : "image")));
  }

  @DeleteMapping
  public ResponseEntity<ApiResponse<Void>> delete(@RequestParam String name) throws IOException {
    User owner = authSupport.requireUser();
    var list = media.findByOwnerIdOrderByCreatedAtDesc(owner.getId());
    MediaFile found =
        list.stream().filter(m -> m.getFilename().equals(name)).findFirst().orElse(null);
    if (found == null) {
      return ResponseEntity.badRequest().body(ApiResponse.fail("Not found"));
    }
    Files.deleteIfExists(uploadDir.resolve(found.getS3Key()));
    media.delete(found);
    return ResponseEntity.ok(ApiResponse.ok(null));
  }
}
