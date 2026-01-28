package com.musicapi.service;

import com.musicapi.dto.ArtistDTO;
import com.musicapi.entity.Artist;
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
import org.springframework.data.domain.Sort;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArtistServiceTest {

    @Mock
    private ArtistRepository artistRepository;

    @InjectMocks
    private ArtistService artistService;

    private Artist testArtist;
    private ArtistDTO testArtistDTO;

    @BeforeEach
    void setUp() {
        testArtist = new Artist();
        testArtist.setId(1L);
        testArtist.setName("Serj Tankian");
        testArtist.setType(Artist.ArtistType.SINGER);

        testArtistDTO = new ArtistDTO();
        testArtistDTO.setName("Serj Tankian");
        testArtistDTO.setType(Artist.ArtistType.SINGER);
    }

    @Test
    void testCreateArtist() {
        when(artistRepository.save(any(Artist.class))).thenReturn(testArtist);

        ArtistDTO result = artistService.createArtist(testArtistDTO);

        assertNotNull(result);
        assertEquals("Serj Tankian", result.getName());
        assertEquals(Artist.ArtistType.SINGER, result.getType());
        verify(artistRepository, times(1)).save(any(Artist.class));
    }

    @Test
    void testGetArtist() {
        when(artistRepository.findById(1L)).thenReturn(Optional.of(testArtist));

        ArtistDTO result = artistService.getArtist(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Serj Tankian", result.getName());
        verify(artistRepository, times(1)).findById(1L);
    }

    @Test
    void testGetArtistNotFound() {
        when(artistRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> artistService.getArtist(999L));
        verify(artistRepository, times(1)).findById(999L);
    }

    @Test
    void testGetAllArtists() {
        Page<Artist> artistPage = new PageImpl<>(Arrays.asList(testArtist));
        when(artistRepository.findAll(any(PageRequest.class))).thenReturn(artistPage);

        Page<ArtistDTO> result = artistService.getAllArtists(0, 10, "name", "asc");

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Serj Tankian", result.getContent().get(0).getName());
        verify(artistRepository, times(1)).findAll(any(PageRequest.class));
    }

    @Test
    void testUpdateArtist() {
        Artist updatedArtist = new Artist();
        updatedArtist.setId(1L);
        updatedArtist.setName("Updated Name");
        updatedArtist.setType(Artist.ArtistType.BAND);

        when(artistRepository.findById(1L)).thenReturn(Optional.of(testArtist));
        when(artistRepository.save(any(Artist.class))).thenReturn(updatedArtist);

        ArtistDTO updateDTO = new ArtistDTO();
        updateDTO.setName("Updated Name");
        updateDTO.setType(Artist.ArtistType.BAND);

        ArtistDTO result = artistService.updateArtist(1L, updateDTO);

        assertNotNull(result);
        assertEquals("Updated Name", result.getName());
        assertEquals(Artist.ArtistType.BAND, result.getType());
        verify(artistRepository, times(1)).findById(1L);
        verify(artistRepository, times(1)).save(any(Artist.class));
    }
}
