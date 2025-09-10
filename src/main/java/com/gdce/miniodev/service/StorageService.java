package com.gdce.miniodev.service;

import com.gdce.miniodev.entity.UploadFile;
import com.gdce.miniodev.repo.UploadFileRepository;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.errors.MinioException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class StorageService {

    private final MinioClient minioClient;
    private final UploadFileRepository repository;

    @Value("${minio.endpoint}")
    private String endpoint;
    public StorageService(MinioClient minioClient, UploadFileRepository repository) {
        this.minioClient = minioClient;
        this.repository = repository;
    }

    @Value("${minio.bucket}")
    private String bucket;

    private String buildPublicUrl(String bucket, String object) {
        String base = endpoint.endsWith("/") ? endpoint.substring(0, endpoint.length()-1) : endpoint;
        return base + "/" + bucket + "/" + object;
    }

    public UploadFile uploadImage(MultipartFile file) throws Exception {
        if (file.isEmpty()) throw new IllegalArgumentException("Empty file");
        String contentType = file.getContentType();
        if (contentType == null) {
            throw new IllegalArgumentException("Please verify your file.");
        }

        String safeName = Path.of(file.getOriginalFilename() == null ? "unnamed" : file.getOriginalFilename())
                .getFileName().toString();
        String objectName = UUID.randomUUID() + "_" + safeName.replaceAll("\\s+", "_");

        try (InputStream is = file.getInputStream()) {
            PutObjectArgs args = PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectName)
                    .contentType(contentType)
                    .stream(is, file.getSize(), -1)
                    .build();
            minioClient.putObject(args);
        } catch (MinioException e) {
            throw new RuntimeException("MinIO error: " + e.getMessage(), e);
        }
        String url = buildPublicUrl(bucket, objectName);
        UploadFile rec = new UploadFile(
                safeName, objectName, bucket, contentType, file.getSize(), url
        );
        return repository.save(rec);
    }

    public Iterable<UploadFile> listAll() {
        return repository.findAllByOrderByCreatedAtDesc();
    }


}
