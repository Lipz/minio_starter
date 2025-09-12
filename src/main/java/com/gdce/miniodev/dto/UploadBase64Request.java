package com.gdce.miniodev.dto;

public class UploadBase64Request {
    private String data;
    // Optional original filename (used for extension if present)
    private String filename;
    // Optional content type if not using data URL
    private String contentType;

    public String getData() { return data; }
    public void setData(String data) { this.data = data; }

    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }

    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
}
