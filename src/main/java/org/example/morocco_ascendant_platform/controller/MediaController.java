package org.example.morocco_ascendant_platform.controller;

import org.example.morocco_ascendant_platform.model.Media;
import org.example.morocco_ascendant_platform.service.AuditService;
import org.example.morocco_ascendant_platform.service.FileStorageService;
import org.example.morocco_ascendant_platform.service.MediaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/api/media")
public class MediaController {

    @Autowired
    private MediaService mediaService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private AuditService auditService;

    @PostMapping("/upload")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'EDITOR')")
    public ResponseEntity<Media> uploadFile(@RequestParam("file") MultipartFile file) {
        Media media = mediaService.uploadFile(file);
        auditService.logAction("UPLOAD_MEDIA", "Media", media.getId(), "Media uploaded: " + media.getFileName());
        return new ResponseEntity<>(media, HttpStatus.CREATED);
    }

    @GetMapping("/download/{fileName:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileName, HttpServletRequest request) {
        Path filePath = fileStorageService.loadFileAsResource(fileName);
        Resource resource;
        try {
            resource = new org.springframework.core.io.UrlResource(filePath.toUri());
        } catch (IOException e) {
            throw new RuntimeException("File not found " + fileName, e);
        }

        String contentType = null;
        try {
            contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
        } catch (IOException ex) {
        }

        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'EDITOR', 'MEMBER')")
    public ResponseEntity<List<Media>> getAllMedia() {
        List<Media> mediaList = mediaService.getAllFiles();
        return ResponseEntity.ok(mediaList);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'EDITOR', 'MEMBER')")
    public ResponseEntity<Media> getMediaById(@PathVariable Long id) {
        Media media = mediaService.getFile(id);
        return ResponseEntity.ok(media);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> deleteMedia(@PathVariable Long id) {
        mediaService.deleteFile(id);
        auditService.logAction("DELETE_MEDIA", "Media", id, "Media with ID " + id + " deleted.");
        return ResponseEntity.noContent().build();
    }
}
