package com.gdce.miniodev.controller;

import com.gdce.miniodev.dto.UploadBase64Request;
import com.gdce.miniodev.dto.UploadFileDto;
import com.gdce.miniodev.entity.UploadFile;
import com.gdce.miniodev.service.StorageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/upload")
public class UploadController {
    private final StorageService storageService;
    public UploadController(StorageService storageService) {
        this.storageService = storageService;
    }

    @PostMapping(consumes = "application/json")
    public ResponseEntity<UploadFile> upload(@RequestBody UploadBase64Request req) throws Exception {
        UploadFile saved = storageService.uploadImage(
                req.getData(),
                req.getFilename(),
                req.getContentType()
        );
        return ResponseEntity.created(URI.create("/api/upload")).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<UploadFile>> list() {
        return ResponseEntity.ok((List<UploadFile>) storageService.listAll());
    }
//    @GetMapping
//    public List<UploadFileDto> list(){
//        int ttl = 15*60; // 15mins
//        return storageService.listAll().stream().map(
//                rec->{
//                    try{
//                        String url = storageService.presignedGetUrl(rec.getObjectName(), ttl);
//
//                    }catch (Exception e) { return e.getMessage(); }
//                }
//        ).toList();
//    }


}
