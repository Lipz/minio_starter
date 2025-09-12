package com.gdce.miniodev.service;

import com.gdce.miniodev.entity.UploadFile;
import com.gdce.miniodev.repo.UploadFileRepository;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.MinioException;
import io.minio.http.Method;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.time.LocalDate;

@Service
public class StorageService {

    private final MinioClient minioClient;
    private final UploadFileRepository repository;
    private static final ZoneId KH_ZONE = ZoneId.of("Asia/Phnom_Penh");

    @Value("${minio.endpoint}")
    private String endpoint;
    public StorageService(MinioClient minioClient, UploadFileRepository repository) {
        this.minioClient = minioClient;
        this.repository = repository;
    }

    @Value("${minio.bucket}")
    private String bucket;

    @NotNull
    private String buildPublicUrl(String bucket, String object) {
        String base = endpoint.endsWith("/") ? endpoint.substring(0, endpoint.length()-1) : endpoint;
        return base + "/" + bucket + "/" + object;
    }


    // Get Url in expiry in secs
    public String presignedGetUrl(String objectName, int expirySeconds) throws Exception {
        // expiry: 1..604800 (MinIO/SDK limit is up to 7 days)
        return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .bucket(bucket)
                        .object(objectName)
                        .method(Method.GET)
                        .expiry(expirySeconds)
                        .build()
        );
    }

    // Download
    public String presignedDownloadUrl(String objectName, int expirySeconds, String downloadName) throws Exception {
        return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .bucket(bucket)
                        .object(objectName)
                        .method(Method.GET)
                        .expiry(expirySeconds)
                        .extraQueryParams(Map.of("response-content-disposition",
                                "attachment; filename=\"" + downloadName.replace("\"","") + "\""))
                        .build()
        );
    }

    public UploadFile uploadImage(String base64OrDataUrl, String originalFilename, String explicitContentType) throws Exception {
        if (base64OrDataUrl == null || base64OrDataUrl.isBlank()) {
            throw new IllegalArgumentException("Empty base64 data");
        }

        String contentType = explicitContentType;
        String base64 = base64OrDataUrl.trim();

        if (base64.startsWith("data:")) {
            int comma = base64.indexOf(',');
            if (comma <= 0) throw new IllegalArgumentException("Invalid data URL");
            String meta = base64.substring(5, comma); // after "data:"
            // meta looks like: "image/png;base64" or "image/jpeg;name=...;base64"
            for (String part : meta.split(";")) {
                if (part.contains("/")) contentType = part; // first mime we see
            }
            base64 = base64.substring(comma + 1);
        }

        byte[] bytes = Base64.getMimeDecoder().decode(base64.getBytes(StandardCharsets.UTF_8));
        if (bytes.length == 0) throw new IllegalArgumentException("Decoded data is empty");

        String provided = (originalFilename == null || originalFilename.isBlank()) ? "image" : originalFilename;
        String safeName = sanitize(Path.of(provided).getFileName().toString());
        String objectName = buildObjectPath(safeName, contentType);

        if (contentType == null || contentType.isBlank()) contentType = "application/octet-stream";

        try (ByteArrayInputStream bais = new ByteArrayInputStream(bytes)) {
            PutObjectArgs args = PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectName)
                    .stream(bais, bytes.length, -1)
                    .contentType(contentType)
                    .build();
            minioClient.putObject(args);
        } catch (MinioException e) {
            throw new RuntimeException("MinIO error: " + e.getMessage(), e);
        }

        UploadFile rec = new UploadFile(
                safeName, objectName, bucket, contentType, bytes.length
        );
        return repository.save(rec);
    }

    private static String extFromContentType(String ct) {
        if (ct == null) return "";
        ct = ct.toLowerCase();
        return switch (ct) {
            case "image/jpeg", "image/jpg" -> "jpg";
            case "image/png" -> "png";
            case "image/gif" -> "gif";
            case "image/webp" -> "webp";
            case "image/bmp" -> "bmp";
            case "image/svg+xml" -> "svg";
            case "image/tiff" -> "tif";
            default -> "";
        };
    }

    public Iterable<UploadFile> listAll() {
        return repository.findAllByOrderByCreatedAtDesc();
    }


    private static String sanitize(String name) {
        // keep letters, numbers, dot, dash, underscore; replace others with _
        String sanitized = name.replaceAll("[^A-Za-z0-9._-]", "_");
        // avoid empty
        return sanitized.isBlank() ? "file" : sanitized;
    }
    private String buildObjectPath(String originalFilename, String contentType) {
        LocalDate today = LocalDate.now(KH_ZONE);
        String year = String.format("%04d", today.getYear());
        String monthDay = String.format("%02d-%02d", today.getMonthValue(), today.getDayOfMonth());

        // decide base name + extension
        String base = (originalFilename == null || originalFilename.isBlank()) ? "file" : originalFilename;
        base = sanitize(Path.of(base).getFileName().toString());

        // if no extension and we know contentType, append one
        if (!base.contains(".") && contentType != null && !contentType.isBlank()) {
            String ext = extFromContentType(contentType);
            if (!ext.isBlank()) base = base + "." + ext;
        }

        String uuid = UUID.randomUUID().toString();
        return year + "/" + monthDay + "/" + uuid + "_" + base;
    }
}
