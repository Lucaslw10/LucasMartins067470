package com.musicapi.service;

import com.musicapi.dto.AlbumDTO;
import com.musicapi.entity.Album;
import com.musicapi.entity.Artist;
import com.musicapi.repository.AlbumRepository;
import com.musicapi.repository.ArtistRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlbumServiceTest {

    @Mock
    private AlbumRepository albumRepository;

    @Mock
    private ArtistRepository artistRepository;

    @Mock
    private MinioService minioService;

    @InjectMocks
    private AlbumService albumService;

    private Album testAlbum;
    private Artist testArtist;
    private AlbumDTO testAlbumDTO;

    @BeforeEach
    void setUp() {
        testArtist = new Artist();
        testArtist.setId(1L);
        testArtist.setName("Serj Tankian");
        testArtist.setType(Artist.ArtistType.SINGER);

        testAlbum = new Album();
        testAlbum.setId(1L);
        testAlbum.setTitle("Harakiri");
        testAlbum.setReleaseYear(2012);
        testAlbum.setArtists(new HashSet<>(Arrays.asList(testArtist)));

        testAlbumDTO = new AlbumDTO();
        testAlbumDTO.setTitle("Harakiri");
        testAlbumDTO.setReleaseYear(2012);
        testAlbumDTO.setArtistIds(new HashSet<>(Arrays.asList(1L)));
    }

    @Test
    void testCreateAlbum() {
        when(artistRepository.findAllById(anySet())).thenReturn(Arrays.asList(testArtist));
        when(albumRepository.save(any(Album.class))).thenReturn(testAlbum);

        AlbumDTO result = albumService.createAlbum(testAlbumDTO);

        assertNotNull(result);
        assertEquals("Harakiri", result.getTitle());
        assertEquals(2012, result.getReleaseYear());
        verify(albumRepository, times(1)).save(any(Album.class));
    }

    @Test
    void testGetAlbum() {
        when(albumRepository.findById(1L)).thenReturn(Optional.of(testAlbum));

        AlbumDTO result = albumService.getAlbum(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Harakiri", result.getTitle());
        verify(albumRepository, times(1)).findById(1L);
    }

    @Test
    void testGetAllAlbums() {
        Page<Album> albumPage = new PageImpl<>(Arrays.asList(testAlbum));
        when(albumRepository.findAll(any(PageRequest.class))).thenReturn(albumPage);

        Page<AlbumDTO> result = albumService.getAllAlbums(0, 10, "title", "asc");

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Harakiri", result.getContent().get(0).getTitle());
        verify(albumRepository, times(1)).findAll(any(PageRequest.class));
    }

    @Test
    void testGetAlbumsByArtistType() {
        Page<Album> albumPage = new PageImpl<>(Arrays.asList(testAlbum));
        when(albumRepository.findByArtistType(any(), any(PageRequest.class))).thenReturn(albumPage);

        Page<AlbumDTO> result = albumService.getAlbumsByArtistType(Artist.ArtistType.SINGER, 0, 10);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(albumRepository, times(1)).findByArtistType(any(), any(PageRequest.class));
    }

    @Test
    void testUpdateAlbum() {
        Album updatedAlbum = new Album();
        updatedAlbum.setId(1L);
        updatedAlbum.setTitle("Updated Title");
        updatedAlbum.setReleaseYear(2023);

        when(albumRepository.findById(1L)).thenReturn(Optional.of(testAlbum));
        when(artistRepository.findAllById(anySet())).thenReturn(Arrays.asList(testArtist));
        when(albumRepository.save(any(Album.class))).thenReturn(updatedAlbum);

        AlbumDTO updateDTO = new AlbumDTO();
        updateDTO.setTitle("Updated Title");
        updateDTO.setReleaseYear(2023);
        updateDTO.setArtistIds(new HashSet<>(Arrays.asList(1L)));

        AlbumDTO result = albumService.updateAlbum(1L, updateDTO);

        assertNotNull(result);
        assertEquals("Updated Title", result.getTitle());
        assertEquals(2023, result.getReleaseYear());
        verify(albumRepository, times(1)).save(any(Album.class));
    }
}
