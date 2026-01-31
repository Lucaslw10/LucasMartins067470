package com.musicapi.integration;

import com.musicapi.dto.AlbumDTO;
import com.musicapi.dto.ArtistDTO;
import com.musicapi.entity.Album;
import com.musicapi.entity.Artist;
import com.musicapi.repository.AlbumRepository;
import com.musicapi.repository.ArtistRepository;
import com.musicapi.service.AlbumService;
import com.musicapi.service.ArtistService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration Tests for Album and Artist Services with Real PostgreSQL
 * Uses Testcontainers for database testing
 */
@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
class AlbumArtistIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("musicdb_test")
            .withUsername("testuser")
            .withPassword("testpass");

    @Autowired
    private AlbumService albumService;

    @Autowired
    private ArtistService artistService;

    @Autowired
    private AlbumRepository albumRepository;

    @Autowired
    private ArtistRepository artistRepository;

    @BeforeEach
    void setUp() {
        // Clear repositories before each test
        albumRepository.deleteAll();
        artistRepository.deleteAll();
    }

    @Test
    void testCreateAndRetrieveArtist() {
        // Create artist
        ArtistDTO artistDTO = new ArtistDTO();
        artistDTO.setName("Serj Tankian");
        artistDTO.setType(Artist.ArtistType.SINGER);

        ArtistDTO createdArtist = artistService.createArtist(artistDTO);

        assertNotNull(createdArtist.getId());
        assertEquals("Serj Tankian", createdArtist.getName());
        assertEquals(Artist.ArtistType.SINGER, createdArtist.getType());

        // Retrieve artist
        ArtistDTO retrievedArtist = artistService.getArtist(createdArtist.getId());
        assertEquals(createdArtist.getId(), retrievedArtist.getId());
        assertEquals("Serj Tankian", retrievedArtist.getName());
    }

    @Test
    void testCreateAlbumWithArtist() {
        // Create artist first
        ArtistDTO artistDTO = new ArtistDTO();
        artistDTO.setName("System of a Down");
        artistDTO.setType(Artist.ArtistType.BAND);
        ArtistDTO createdArtist = artistService.createArtist(artistDTO);

        // Create album associated with artist
        AlbumDTO albumDTO = new AlbumDTO();
        albumDTO.setTitle("Toxicity");
        albumDTO.setReleaseYear(2001);
        albumDTO.setArtistIds(new HashSet<>());
        albumDTO.getArtistIds().add(createdArtist.getId());

        AlbumDTO createdAlbum = albumService.createAlbum(albumDTO);

        assertNotNull(createdAlbum.getId());
        assertEquals("Toxicity", createdAlbum.getTitle());
        assertEquals(2001, createdAlbum.getReleaseYear());
        assertTrue(createdAlbum.getArtistIds().contains(createdArtist.getId()));
    }

    @Test
    void testUpdateAlbum() {
        // Setup
        ArtistDTO artist = createTestArtist("Artist 1", Artist.ArtistType.SINGER);
        AlbumDTO album = createTestAlbum("Original Title", 2020, artist.getId());

        // Update
        AlbumDTO updateDTO = new AlbumDTO();
        updateDTO.setTitle("Updated Title");
        updateDTO.setReleaseYear(2021);
        updateDTO.setArtistIds(new HashSet<>());
        updateDTO.getArtistIds().add(artist.getId());

        AlbumDTO updatedAlbum = albumService.updateAlbum(album.getId(), updateDTO);

        assertEquals("Updated Title", updatedAlbum.getTitle());
        assertEquals(2021, updatedAlbum.getReleaseYear());
    }

    @Test
    void testDeleteAlbum() {
        // Setup
        ArtistDTO artist = createTestArtist("Artist 1", Artist.ArtistType.SINGER);
        AlbumDTO album = createTestAlbum("Album to Delete", 2020, artist.getId());

        // Delete
        albumService.deleteAlbum(album.getId());

        // Verify deletion
        assertThrows(RuntimeException.class, () -> albumService.getAlbum(album.getId()));
    }

    @Test
    void testDeleteArtist() {
        // Setup
        ArtistDTO artist = createTestArtist("Artist to Delete", Artist.ArtistType.BAND);

        // Delete
        artistService.deleteArtist(artist.getId());

        // Verify deletion
        assertThrows(RuntimeException.class, () -> artistService.getArtist(artist.getId()));
    }

    @Test
    void testGetAllArtistsWithPagination() {
        // Create multiple artists
        createTestArtist("Artist A", Artist.ArtistType.SINGER);
        createTestArtist("Artist B", Artist.ArtistType.BAND);
        createTestArtist("Artist C", Artist.ArtistType.SINGER);

        // Retrieve with pagination
        Page<ArtistDTO> page = artistService.getAllArtists(0, 2, "name", "asc");

        assertEquals(3, page.getTotalElements());
        assertEquals(2, page.getContent().size());
        assertEquals("Artist A", page.getContent().get(0).getName());
        assertEquals("Artist B", page.getContent().get(1).getName());
    }

    @Test
    void testSearchArtistByName() {
        // Create artists
        createTestArtist("Serj Tankian", Artist.ArtistType.SINGER);
        createTestArtist("Mike Shinoda", Artist.ArtistType.SINGER);
        createTestArtist("Serj Another", Artist.ArtistType.BAND);

        // Search
        Page<ArtistDTO> results = artistService.searchArtistsByName("Serj", 0, 10, "asc");

        assertEquals(2, results.getTotalElements());
        assertTrue(results.getContent().stream().anyMatch(a -> a.getName().contains("Serj")));
    }

    @Test
    void testGetAlbumsByArtistType() {
        // Create artists and albums
        ArtistDTO singer = createTestArtist("Singer", Artist.ArtistType.SINGER);
        ArtistDTO band = createTestArtist("Band", Artist.ArtistType.BAND);

        createTestAlbum("Singer Album", 2020, singer.getId());
        createTestAlbum("Band Album", 2021, band.getId());

        // Get albums by singer type
        Page<AlbumDTO> singerAlbums = albumService.getAlbumsByArtistType(Artist.ArtistType.SINGER, 0, 10);

        assertTrue(singerAlbums.getTotalElements() > 0);
    }

    @Test
    void testN2NRelationship() {
        // Create multiple artists
        ArtistDTO artist1 = createTestArtist("Artist 1", Artist.ArtistType.SINGER);
        ArtistDTO artist2 = createTestArtist("Artist 2", Artist.ArtistType.SINGER);

        // Create album with both artists
        AlbumDTO albumDTO = new AlbumDTO();
        albumDTO.setTitle("Collaboration");
        albumDTO.setReleaseYear(2020);
        albumDTO.setArtistIds(new HashSet<>());
        albumDTO.getArtistIds().add(artist1.getId());
        albumDTO.getArtistIds().add(artist2.getId());

        AlbumDTO createdAlbum = albumService.createAlbum(albumDTO);

        // Verify both artists are associated
        AlbumDTO retrieved = albumService.getAlbum(createdAlbum.getId());
        assertEquals(2, retrieved.getArtistIds().size());
        assertTrue(retrieved.getArtistIds().contains(artist1.getId()));
        assertTrue(retrieved.getArtistIds().contains(artist2.getId()));
    }

    @Test
    void testPersistenceAcrossTransactions() {
        // Create data in one transaction
        ArtistDTO artist = createTestArtist("Persistent Artist", Artist.ArtistType.SINGER);

        // Retrieve in different transaction
        ArtistDTO retrieved = artistService.getArtist(artist.getId());

        assertNotNull(retrieved);
        assertEquals("Persistent Artist", retrieved.getName());
    }

    @Test
    void testDatabaseConstraints() {
        // Create artist
        ArtistDTO artist = createTestArtist("Test Artist", Artist.ArtistType.SINGER);

        // Try to create duplicate (should be allowed as there's no unique constraint on name)
        ArtistDTO duplicate = createTestArtist("Test Artist", Artist.ArtistType.SINGER);

        assertNotEquals(artist.getId(), duplicate.getId());
    }

    // Helper methods
    private ArtistDTO createTestArtist(String name, Artist.ArtistType type) {
        ArtistDTO dto = new ArtistDTO();
        dto.setName(name);
        dto.setType(type);
        return artistService.createArtist(dto);
    }

    private AlbumDTO createTestAlbum(String title, int year, Long artistId) {
        AlbumDTO dto = new AlbumDTO();
        dto.setTitle(title);
        dto.setReleaseYear(year);
        dto.setArtistIds(new HashSet<>());
        dto.getArtistIds().add(artistId);
        return albumService.createAlbum(dto);
    }
}
