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

    public StorageService(MinioClient minioClient, UploadFileRepository repository) {
        this.minioClient = minioClient;
        this.repository = repository;
    }
    @Value("${minio.bucket}")
    private String bucket;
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

        UploadFile rec = new UploadFile(
                safeName, objectName, bucket, contentType, file.getSize()
        );
        return repository.save(rec);
    }

    public Iterable<UploadFile> listAll() {
        return repository.findAllByOrderByCreatedAtDesc();
    }


}
