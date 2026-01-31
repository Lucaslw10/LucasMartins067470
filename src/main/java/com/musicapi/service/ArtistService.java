package com.musicapi.service;

import com.musicapi.dto.ArtistDTO;
import com.musicapi.entity.Album;
import com.musicapi.entity.Artist;
import com.musicapi.repository.AlbumRepository;
import com.musicapi.repository.ArtistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CachePut;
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
    @CacheEvict(value = "artists", allEntries = true)
    public ArtistDTO createArtist(ArtistDTO dto) {
        Artist artist = new Artist();
        artist.setName(dto.getName());
        artist.setType(dto.getType());
        
        Artist saved = artistRepository.save(artist);
        return convertToDTO(saved);
    }

    @Transactional
    @CacheEvict(value = "artists", allEntries = true)
    public ArtistDTO updateArtist(Long id, ArtistDTO dto) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Artist not found"));
        
        artist.setName(dto.getName());
        artist.setType(dto.getType());
        
        Artist updated = artistRepository.save(artist);
        return convertToDTO(updated);
    }

    @Cacheable(value = "artists", key = "#id")
    public ArtistDTO getArtist(Long id) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Artist not found"));
        return convertToDTO(artist);
    }

    @Cacheable(value = "artists", key = "#page + '_' + #size + '_' + #sortBy + '_' + #sortDir")
    public Page<ArtistDTO> getAllArtists(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        return artistRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    @Cacheable(value = "artists", key = "#name + '_' + #page + '_' + #size + '_' + #sortDir")
    public Page<ArtistDTO> searchArtistsByName(String name, int page, int size, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by("name").descending() : Sort.by("name").ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        return artistRepository.findByNameContainingIgnoreCase(name, pageable)
                .map(this::convertToDTO);
    }

    @Cacheable(value = "artists", key = "#type.name()")
    public List<ArtistDTO> getArtistsByType(Artist.ArtistType type) {
        return artistRepository.findByType(type).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    @CacheEvict(value = "artists", allEntries = true)
    public void deleteArtist(Long id) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Artist not found"));
        
        // Remove artist from all albums (N:N relationship)
        for (Album album : artist.getAlbums()) {
            album.getArtists().remove(artist);
            albumRepository.save(album);
        }
        
        artistRepository.delete(artist);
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
