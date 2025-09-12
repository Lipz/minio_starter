package com.gdce.miniodev.dto;

public record UploadFileDto( Long id,
                             String originalName,
                             String objectName,
                             String bucket,
                             String contentType,
                             long sizeBytes,
                             String createdAt,
                             String downloadUrl) { }
