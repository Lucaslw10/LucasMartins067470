package com.musicapi.service;

import com.musicapi.entity.Album;
import com.musicapi.entity.AlbumCover;
import com.musicapi.repository.AlbumCoverRepository;
import com.musicapi.repository.AlbumRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
public class AlbumCoverService {

    @Autowired
    private AlbumCoverRepository albumCoverRepository;

    @Autowired
    private AlbumRepository albumRepository;

    @Autowired
    private MinioService minioService;

    @Transactional
    public List<String> uploadCovers(Long albumId, List<MultipartFile> files) {
        Album album = albumRepository.findById(albumId)
                .orElseThrow(() -> new RuntimeException("Album not found"));

        List<String> uploadedUrls = new ArrayList<>();

        for (MultipartFile file : files) {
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
}
