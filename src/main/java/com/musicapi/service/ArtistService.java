package com.musicapi.service;

import com.musicapi.dto.ArtistDTO;
import com.musicapi.entity.Album;
import com.musicapi.entity.Artist;
import com.musicapi.repository.AlbumRepository;
import com.musicapi.repository.ArtistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ArtistService {

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private AlbumRepository albumRepository;

    @Transactional
    public ArtistDTO createArtist(ArtistDTO dto) {
        Artist artist = new Artist();
        artist.setName(dto.getName());
        artist.setType(dto.getType());
        
        Artist saved = artistRepository.save(artist);
        return convertToDTO(saved);
    }

    @Transactional
    public ArtistDTO updateArtist(Long id, ArtistDTO dto) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Artist not found"));
        
        artist.setName(dto.getName());
        artist.setType(dto.getType());
        
        Artist updated = artistRepository.save(artist);
        return convertToDTO(updated);
    }

    public ArtistDTO getArtist(Long id) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Artist not found"));
        return convertToDTO(artist);
    }

    public Page<ArtistDTO> getAllArtists(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        return artistRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    public Page<ArtistDTO> searchArtistsByName(String name, int page, int size, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by("name").descending() : Sort.by("name").ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        return artistRepository.findByNameContainingIgnoreCase(name, pageable)
                .map(this::convertToDTO);
    }

    public List<ArtistDTO> getArtistsByType(Artist.ArtistType type) {
        return artistRepository.findByType(type).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private ArtistDTO convertToDTO(Artist artist) {
        ArtistDTO dto = new ArtistDTO();
        dto.setId(artist.getId());
        dto.setName(artist.getName());
        dto.setType(artist.getType());
        dto.setAlbumIds(artist.getAlbums().stream()
                .map(Album::getId)
                .collect(Collectors.toSet()));
        return dto;
    }
}
