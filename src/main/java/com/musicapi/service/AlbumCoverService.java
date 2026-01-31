package com.musicapi.service;

import com.musicapi.entity.Album;
import com.musicapi.entity.AlbumCover;
import com.musicapi.exception.InvalidFileException;
import com.musicapi.repository.AlbumCoverRepository;
import com.musicapi.repository.AlbumRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Service
public class AlbumCoverService {

    @Autowired
    private AlbumCoverRepository albumCoverRepository;

    @Autowired
    private AlbumRepository albumRepository;

    @Autowired
    private MinioService minioService;

    // Allowed MIME types for image uploads
    private static final Set<String> ALLOWED_MIME_TYPES = new HashSet<>(Arrays.asList(
            "image/jpeg",
            "image/png",
            "image/gif",
            "image/webp",
            "image/jpg"
    ));

    // Allowed file extensions
    private static final Set<String> ALLOWED_EXTENSIONS = new HashSet<>(Arrays.asList(
            "jpg", "jpeg", "png", "gif", "webp"
    ));

    @Transactional
    public List<String> uploadCovers(Long albumId, List<MultipartFile> files) {
        Album album = albumRepository.findById(albumId)
                .orElseThrow(() -> new RuntimeException("Album not found"));

        List<String> uploadedUrls = new ArrayList<>();

        for (MultipartFile file : files) {
            // Validate file before upload
            validateImageFile(file);
            
            String objectKey = minioService.uploadFile(file);
            
            AlbumCover cover = new AlbumCover();
            cover.setAlbum(album);
            cover.setFileName(file.getOriginalFilename());
            cover.setObjectKey(objectKey);
            
            albumCoverRepository.save(cover);
            
            String presignedUrl = minioService.getPresignedUrl(objectKey);
            uploadedUrls.add(presignedUrl);
        }

        return uploadedUrls;
    }

    public List<String> getAlbumCoverUrls(Long albumId) {
        List<AlbumCover> covers = albumCoverRepository.findByAlbumId(albumId);
        List<String> urls = new ArrayList<>();
        
        for (AlbumCover cover : covers) {
            urls.add(minioService.getPresignedUrl(cover.getObjectKey()));
        }
        
        return urls;
    }

    /**
     * Validates that the uploaded file is a valid image
     * Checks MIME type, file extension, and file size
     * 
     * @param file the MultipartFile to validate
     * @throws InvalidFileException if file is not a valid image
     */
    private void validateImageFile(MultipartFile file) {
        // Validate file is not empty
        if (file.isEmpty()) {
            throw new InvalidFileException("File is empty");
        }

        // Validate MIME type
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType.toLowerCase())) {
            throw new InvalidFileException(
                    "Invalid file type. Allowed types: " + String.join(", ", ALLOWED_MIME_TYPES) +
                    ". Received: " + contentType
            );
        }

        // Validate file extension
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.contains(".")) {
            throw new InvalidFileException("File name is required");
        }

        String fileExtension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(fileExtension)) {
            throw new InvalidFileException(
                    "Invalid file extension. Allowed extensions: " + String.join(", ", ALLOWED_EXTENSIONS) +
                    ". Received: " + fileExtension
            );
        }

        // Validate file size (max 10MB)
        long maxFileSize = 10 * 1024 * 1024; // 10MB
        if (file.getSize() > maxFileSize) {
            throw new InvalidFileException(
                    "File size exceeds maximum allowed size of 10MB. Size: " + (file.getSize() / 1024 / 1024) + "MB"
            );
        }
    }
}
