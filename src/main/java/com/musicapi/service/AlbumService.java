package com.musicapi.service;

import com.musicapi.dto.AlbumDTO;
import com.musicapi.entity.Album;
import com.musicapi.entity.Artist;
import com.musicapi.repository.AlbumRepository;
import com.musicapi.repository.ArtistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AlbumService {

    @Autowired
    private AlbumRepository albumRepository;

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private MinioService minioService;

    @Autowired(required = false)
    private SimpMessagingTemplate messagingTemplate;

    @Transactional
    @CacheEvict(value = "albums", allEntries = true)
    public AlbumDTO createAlbum(AlbumDTO dto) {
        Album album = new Album();
        album.setTitle(dto.getTitle());
        album.setReleaseYear(dto.getReleaseYear());
        
        if (dto.getArtistIds() != null && !dto.getArtistIds().isEmpty()) {
            Set<Artist> artists = new HashSet<>(artistRepository.findAllById(dto.getArtistIds()));
            album.setArtists(artists);
        }
        
        Album saved = albumRepository.save(album);
        
        // Notify WebSocket subscribers
        if (messagingTemplate != null) {
            messagingTemplate.convertAndSend("/topic/albums", convertToDTO(saved));
        }
        
        return convertToDTO(saved);
    }

    @Transactional
    @CacheEvict(value = "albums", allEntries = true)
    public AlbumDTO updateAlbum(Long id, AlbumDTO dto) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Album not found"));
        
        album.setTitle(dto.getTitle());
        album.setReleaseYear(dto.getReleaseYear());
        
        if (dto.getArtistIds() != null) {
            Set<Artist> artists = new HashSet<>(artistRepository.findAllById(dto.getArtistIds()));
            album.setArtists(artists);
        }
        
        Album updated = albumRepository.save(album);
        return convertToDTO(updated);
    }

    @Cacheable(value = "albums", key = "#id")
    public AlbumDTO getAlbum(Long id) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Album not found"));
        return convertToDTO(album);
    }

    @Cacheable(value = "albums", key = "#page + '_' + #size + '_' + #sortBy + '_' + #sortDir")
    public Page<AlbumDTO> getAllAlbums(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        return albumRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    @Cacheable(value = "albums", key = "#type.name() + '_' + #page + '_' + #size")
    public Page<AlbumDTO> getAlbumsByArtistType(Artist.ArtistType type, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return albumRepository.findByArtistType(type, pageable)
                .map(this::convertToDTO);
    }

    @Cacheable(value = "albums", key = "#artistName + '_' + #page + '_' + #size + '_' + #sortDir")
    public Page<AlbumDTO> searchAlbumsByArtistName(String artistName, int page, int size, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by("title").descending() : Sort.by("title").ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        return albumRepository.findByArtistName(artistName, pageable)
                .map(this::convertToDTO);
    }

    @Transactional
    @CacheEvict(value = "albums", allEntries = true)
    public void deleteAlbum(Long id) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Album not found"));
        
        // Remove all covers from MinIO before deleting the album
        album.getCovers().forEach(cover -> {
            try {
                minioService.deleteObject(cover.getObjectKey());
            } catch (Exception e) {
                // Log error but continue deletion
                System.err.println("Failed to delete cover: " + cover.getObjectKey());
            }
        });
        
        albumRepository.delete(album);
    }

    private AlbumDTO convertToDTO(Album album) {
        AlbumDTO dto = new AlbumDTO();
        dto.setId(album.getId());
        dto.setTitle(album.getTitle());
        dto.setReleaseYear(album.getReleaseYear());
        dto.setArtistIds(album.getArtists().stream()
                .map(Artist::getId)
                .collect(Collectors.toSet()));
        
        // Get presigned URLs for covers
        dto.setCoverUrls(album.getCovers().stream()
                .map(cover -> minioService.getPresignedUrl(cover.getObjectKey()))
                .collect(Collectors.toSet()));
        
        return dto;
    }
}
