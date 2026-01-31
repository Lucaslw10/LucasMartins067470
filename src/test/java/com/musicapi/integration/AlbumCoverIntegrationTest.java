package com.musicapi.integration;

import com.musicapi.dto.AlbumDTO;
import com.musicapi.dto.ArtistDTO;
import com.musicapi.entity.Album;
import com.musicapi.entity.Artist;
import com.musicapi.exception.InvalidFileException;
import com.musicapi.repository.AlbumCoverRepository;
import com.musicapi.repository.AlbumRepository;
import com.musicapi.repository.ArtistRepository;
import com.musicapi.service.AlbumCoverService;
import com.musicapi.service.AlbumService;
import com.musicapi.service.ArtistService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.multipart.MultipartFile;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration Tests for Album Cover Service with Real PostgreSQL
 * Tests file upload validation and storage integration
 */
@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
class AlbumCoverIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("musicdb_test")
            .withUsername("testuser")
            .withPassword("testpass");

    @Autowired
    private AlbumCoverService albumCoverService;

    @Autowired
    private AlbumService albumService;

    @Autowired
    private ArtistService artistService;

    @Autowired
    private AlbumRepository albumRepository;

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private AlbumCoverRepository albumCoverRepository;

    private Album testAlbum;

    @BeforeEach
    void setUp() {
        // Clear repositories
        albumCoverRepository.deleteAll();
        albumRepository.deleteAll();
        artistRepository.deleteAll();

        // Create test album
        ArtistDTO artist = new ArtistDTO();
        artist.setName("Test Artist");
        artist.setType(Artist.ArtistType.SINGER);
        ArtistDTO createdArtist = artistService.createArtist(artist);

        AlbumDTO albumDTO = new AlbumDTO();
        albumDTO.setTitle("Test Album");
        albumDTO.setReleaseYear(2024);
        albumDTO.setArtistIds(new HashSet<>());
        albumDTO.getArtistIds().add(createdArtist.getId());

        AlbumDTO createdAlbum = albumService.createAlbum(albumDTO);
        testAlbum = albumRepository.findById(createdAlbum.getId()).orElseThrow();
    }

    @Test
    void testValidImageUpload() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "file",
                "cover.jpg",
                "image/jpeg",
                "fake image content".getBytes()
        );

        List<String> urls = albumCoverService.uploadCovers(testAlbum.getId(), List.of(file));

        assertNotNull(urls);
        assertEquals(1, urls.size());
    }

    @Test
    void testMultipleImageUpload() throws IOException {
        MultipartFile file1 = new MockMultipartFile(
                "file1",
                "cover1.jpg",
                "image/jpeg",
                "fake image content 1".getBytes()
        );

        MultipartFile file2 = new MockMultipartFile(
                "file2",
                "cover2.png",
                "image/png",
                "fake image content 2".getBytes()
        );

        List<String> urls = albumCoverService.uploadCovers(testAlbum.getId(), List.of(file1, file2));

        assertNotNull(urls);
        assertEquals(2, urls.size());
    }

    @Test
    void testRejectInvalidMimeType() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "file",
                "document.pdf",
                "application/pdf",
                "fake pdf content".getBytes()
        );

        assertThrows(InvalidFileException.class, 
            () -> albumCoverService.uploadCovers(testAlbum.getId(), List.of(file)));
    }

    @Test
    void testRejectInvalidExtension() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "file",
                "virus.exe",
                "image/jpeg", // Mismatch!
                "fake exe content".getBytes()
        );

        assertThrows(InvalidFileException.class,
            () -> albumCoverService.uploadCovers(testAlbum.getId(), List.of(file)));
    }

    @Test
    void testRejectEmptyFile() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "file",
                "empty.jpg",
                "image/jpeg",
                new byte[0]
        );

        assertThrows(InvalidFileException.class,
            () -> albumCoverService.uploadCovers(testAlbum.getId(), List.of(file)));
    }

    @Test
    void testRejectFileTooLarge() throws IOException {
        // Create 11MB file (exceeds 10MB limit)
        byte[] largeContent = new byte[11 * 1024 * 1024];
        
        MultipartFile file = new MockMultipartFile(
                "file",
                "large.jpg",
                "image/jpeg",
                largeContent
        );

        assertThrows(InvalidFileException.class,
            () -> albumCoverService.uploadCovers(testAlbum.getId(), List.of(file)));
    }

    @Test
    void testAllValidImageFormats() throws IOException {
        String[] validFormats = {"jpg", "jpeg", "png", "gif", "webp"};
        String[] validMimeTypes = {"image/jpeg", "image/jpeg", "image/png", "image/gif", "image/webp"};

        for (int i = 0; i < validFormats.length; i++) {
            MultipartFile file = new MockMultipartFile(
                    "file",
                    "cover." + validFormats[i],
                    validMimeTypes[i],
                    "fake image content".getBytes()
            );

            assertDoesNotThrow(() -> albumCoverService.uploadCovers(testAlbum.getId(), List.of(file)));
        }
    }

    @Test
    void testAlbumNotFound() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "file",
                "cover.jpg",
                "image/jpeg",
                "fake image content".getBytes()
        );

        assertThrows(RuntimeException.class,
            () -> albumCoverService.uploadCovers(99999L, List.of(file)));
    }

    @Test
    void testCoverSavedInDatabase() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "file",
                "cover.jpg",
                "image/jpeg",
                "fake image content".getBytes()
        );

        albumCoverService.uploadCovers(testAlbum.getId(), List.of(file));

        // Verify cover was saved in database
        long coverCount = albumCoverRepository.findByAlbumId(testAlbum.getId()).size();
        assertEquals(1, coverCount);
    }

    @Test
    void testMultipleCoversSavedCorrectly() throws IOException {
        MultipartFile file1 = new MockMultipartFile("file1", "cover1.jpg", "image/jpeg", "content1".getBytes());
        MultipartFile file2 = new MockMultipartFile("file2", "cover2.png", "image/png", "content2".getBytes());
        MultipartFile file3 = new MockMultipartFile("file3", "cover3.gif", "image/gif", "content3".getBytes());

        albumCoverService.uploadCovers(testAlbum.getId(), List.of(file1, file2, file3));

        // Verify all covers were saved
        long coverCount = albumCoverRepository.findByAlbumId(testAlbum.getId()).size();
        assertEquals(3, coverCount);
    }

    @Test
    void testGetAlbumCoverUrls() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "file",
                "cover.jpg",
                "image/jpeg",
                "fake image content".getBytes()
        );

        albumCoverService.uploadCovers(testAlbum.getId(), List.of(file));

        // Get URLs
        List<String> urls = albumCoverService.getAlbumCoverUrls(testAlbum.getId());

        assertNotNull(urls);
        assertEquals(1, urls.size());
    }

    @Test
    void testNoCoversAvailable() {
        // Create album without covers
        List<String> urls = albumCoverService.getAlbumCoverUrls(testAlbum.getId());

        assertNotNull(urls);
        assertTrue(urls.isEmpty());
    }

    @Test
    void testFileNameValidation() throws IOException {
        // File without extension
        MultipartFile noExtension = new MockMultipartFile(
                "file",
                "coverfile",
                "image/jpeg",
                "content".getBytes()
        );

        assertThrows(InvalidFileException.class,
            () -> albumCoverService.uploadCovers(testAlbum.getId(), List.of(noExtension)));
    }
}
