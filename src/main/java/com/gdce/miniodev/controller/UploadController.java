package com.gdce.miniodev.controller;

import com.gdce.miniodev.entity.UploadFile;
import com.gdce.miniodev.service.StorageService;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/upload")
public class UploadController {
    private final StorageService storageService;
    public UploadController(StorageService storageService) {
        this.storageService = storageService;
    }

    @PostMapping(consumes = {"multipart/form-data"}) //consumes = {"multipart/form-data"}
    public ResponseEntity<UploadFile> upload(@RequestPart("file") @NotNull MultipartFile file) throws Exception {
        UploadFile saved = storageService.uploadImage(file);
        // Location header is the resource URI (we don't have GET by id here, so point to index)
        return ResponseEntity.created(URI.create("/api/upload")).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<UploadFile>> list() {
        return ResponseEntity.ok((List<UploadFile>) storageService.listAll());
    }
}
