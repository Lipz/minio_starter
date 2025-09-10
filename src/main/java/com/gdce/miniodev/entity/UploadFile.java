package com.gdce.miniodev.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name= "upload_files")
public class UploadFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String originalName;

    @Column(nullable = false , unique = true)
    private String objectName;

    @Column(nullable = false)
    private String bucket;

    @Column(nullable = false)
    private String contentType;

    @Column(nullable = false)
    private long sizeBytes;

    @Column(nullable = true)
    private String url;

    private Instant createdAt = Instant.now();

    public UploadFile() {
    }

    public UploadFile(String originalName, String objectName, String bucket, String contentType, long sizeBytes, String url) {
        this.originalName = originalName;
        this.objectName = objectName;
        this.bucket = bucket;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.url = url;
    }

    public Long getId() {
        return id;
    }

    public String getOriginalName() {
        return originalName;
    }

    public void setOriginalName(String originalName) {
        this.originalName = originalName;
    }

    public String getObjectName() {
        return objectName;
    }

    public void setObjectName(String objectName) {
        this.objectName = objectName;
    }

    public String getBucket() {
        return bucket;
    }

    public void setBucket(String bucket) {
        this.bucket = bucket;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public void setSizeBytes(long sizeBytes) {
        this.sizeBytes = sizeBytes;
    }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
