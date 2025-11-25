package org.example.morocco_ascendant_platform.service;

import org.example.morocco_ascendant_platform.model.Media;
import org.example.morocco_ascendant_platform.repository.MediaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@Service
public class MediaService {

    @Autowired
    private MediaRepository mediaRepository;

    @Autowired
    private FileStorageService fileStorageService;

    public Media uploadFile(MultipartFile file) {
        String fileName = fileStorageService.storeFile(file);
        String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/media/download/")
                .path(fileName)
                .toUriString();

        Media media = new Media();
        media.setFileName(fileName);
        media.setFileType(file.getContentType());
        media.setFileUrl(fileDownloadUri);

        return mediaRepository.save(media);
    }

    public Media getFile(Long id) {
        return mediaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found with id " + id));
    }

    public List<Media> getAllFiles() {
        return mediaRepository.findAll();
    }

    public void deleteFile(Long id) {
        Media media = mediaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found with id " + id));
        // TODO: Implement actual file deletion from storage
        mediaRepository.delete(media);
    }
}
