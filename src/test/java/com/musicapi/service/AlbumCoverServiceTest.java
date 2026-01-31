package com.musicapi.service;

import com.musicapi.entity.AlbumCover;
import com.musicapi.entity.Album;
import com.musicapi.exception.InvalidFileException;
import com.musicapi.repository.AlbumCoverRepository;
import com.musicapi.repository.AlbumRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlbumCoverServiceTest {

    @Mock
    private AlbumCoverRepository albumCoverRepository;

    @Mock
    private AlbumRepository albumRepository;

    @Mock
    private MinioService minioService;

    @InjectMocks
    private AlbumCoverService albumCoverService;

    private Album testAlbum;
    private AlbumCover testCover;
    private MultipartFile testFile;

    @BeforeEach
    void setUp() {
        testAlbum = new Album();
        testAlbum.setId(1L);
        testAlbum.setTitle("Test Album");

        testCover = new AlbumCover();
        testCover.setId(1L);
        testCover.setAlbum(testAlbum);
        testCover.setFileName("cover.jpg");
        testCover.setObjectKey("test-key-123");

        testFile = mock(MultipartFile.class);
    }

    @Test
    void testUploadCoversSuccess() {
        List<MultipartFile> files = Arrays.asList(testFile);
        
        when(albumRepository.findById(1L)).thenReturn(Optional.of(testAlbum));
        when(testFile.getOriginalFilename()).thenReturn("cover.jpg");
        when(testFile.getContentType()).thenReturn("image/jpeg");
        when(testFile.getSize()).thenReturn(1024L);
        when(testFile.isEmpty()).thenReturn(false);
        when(minioService.uploadFile(any(MultipartFile.class))).thenReturn("test-key-123");
        when(albumCoverRepository.save(any(AlbumCover.class))).thenReturn(testCover);
        when(minioService.getPresignedUrl("test-key-123")).thenReturn("http://presigned-url");

        List<String> result = albumCoverService.uploadCovers(1L, files);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        verify(minioService, times(1)).uploadFile(any(MultipartFile.class));
        verify(albumCoverRepository, times(1)).save(any(AlbumCover.class));
    }

    @Test
    void testUploadCoversInvalidMimeType() {
        List<MultipartFile> files = Arrays.asList(testFile);
        
        when(albumRepository.findById(1L)).thenReturn(Optional.of(testAlbum));
        when(testFile.getOriginalFilename()).thenReturn("document.pdf");
        when(testFile.getContentType()).thenReturn("application/pdf");
        when(testFile.isEmpty()).thenReturn(false);

        assertThrows(InvalidFileException.class, 
            () -> albumCoverService.uploadCovers(1L, files));
        verify(minioService, never()).uploadFile(any(MultipartFile.class));
    }

    @Test
    void testUploadCoversInvalidExtension() {
        List<MultipartFile> files = Arrays.asList(testFile);
        
        when(albumRepository.findById(1L)).thenReturn(Optional.of(testAlbum));
        when(testFile.getOriginalFilename()).thenReturn("virus.exe");
        when(testFile.getContentType()).thenReturn("image/jpeg"); // Mismatch!
        when(testFile.isEmpty()).thenReturn(false);

        assertThrows(InvalidFileException.class, 
            () -> albumCoverService.uploadCovers(1L, files));
        verify(minioService, never()).uploadFile(any(MultipartFile.class));
    }

    @Test
    void testUploadCoversEmptyFile() {
        List<MultipartFile> files = Arrays.asList(testFile);
        
        when(albumRepository.findById(1L)).thenReturn(Optional.of(testAlbum));
        when(testFile.isEmpty()).thenReturn(true);

        assertThrows(InvalidFileException.class, 
            () -> albumCoverService.uploadCovers(1L, files));
        verify(minioService, never()).uploadFile(any(MultipartFile.class));
    }

    @Test
    void testUploadCoversFileTooLarge() {
        List<MultipartFile> files = Arrays.asList(testFile);
        
        when(albumRepository.findById(1L)).thenReturn(Optional.of(testAlbum));
        when(testFile.getOriginalFilename()).thenReturn("huge.jpg");
        when(testFile.getContentType()).thenReturn("image/jpeg");
        when(testFile.getSize()).thenReturn(15 * 1024 * 1024L); // 15MB (exceeds 10MB limit)
        when(testFile.isEmpty()).thenReturn(false);

        assertThrows(InvalidFileException.class, 
            () -> albumCoverService.uploadCovers(1L, files));
        verify(minioService, never()).uploadFile(any(MultipartFile.class));
    }

    @Test
    void testUploadMultipleCoversSuccess() {
        MultipartFile file1 = mock(MultipartFile.class);
        MultipartFile file2 = mock(MultipartFile.class);
        List<MultipartFile> files = Arrays.asList(file1, file2);

        when(albumRepository.findById(1L)).thenReturn(Optional.of(testAlbum));
        
        // File 1
        when(file1.getOriginalFilename()).thenReturn("cover1.jpg");
        when(file1.getContentType()).thenReturn("image/jpeg");
        when(file1.getSize()).thenReturn(1024L);
        when(file1.isEmpty()).thenReturn(false);
        
        // File 2
        when(file2.getOriginalFilename()).thenReturn("cover2.png");
        when(file2.getContentType()).thenReturn("image/png");
        when(file2.getSize()).thenReturn(2048L);
        when(file2.isEmpty()).thenReturn(false);
        
        when(minioService.uploadFile(any(MultipartFile.class))).thenReturn("key-1").thenReturn("key-2");
        when(albumCoverRepository.save(any(AlbumCover.class))).thenReturn(testCover);
        when(minioService.getPresignedUrl(anyString())).thenReturn("http://presigned-url");

        List<String> result = albumCoverService.uploadCovers(1L, files);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(minioService, times(2)).uploadFile(any(MultipartFile.class));
        verify(albumCoverRepository, times(2)).save(any(AlbumCover.class));
    }

    @Test
    void testUploadCoversAlbumNotFound() {
        List<MultipartFile> files = Arrays.asList(testFile);
        
        when(albumRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> albumCoverService.uploadCovers(999L, files));
        verify(minioService, never()).uploadFile(any(MultipartFile.class));
    }

    @Test
    void testGetAlbumCoverUrls() {
        Set<AlbumCover> covers = new HashSet<>();
        covers.add(testCover);
        testAlbum.setCovers(covers);

        when(albumRepository.findById(1L)).thenReturn(Optional.of(testAlbum));
        when(minioService.getPresignedUrl("test-key-123")).thenReturn("http://presigned-url");

        List<String> result = albumCoverService.getAlbumCoverUrls(1L);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertTrue(result.contains("http://presigned-url"));
        verify(minioService, times(1)).getPresignedUrl("test-key-123");
    }

    @Test
    void testGetAlbumCoverUrlsNoCovers() {
        testAlbum.setCovers(new HashSet<>());

        when(albumRepository.findById(1L)).thenReturn(Optional.of(testAlbum));

        List<String> result = albumCoverService.getAlbumCoverUrls(1L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testUploadCoversValidImageTypes() {
        // Test all supported image types
        String[] validTypes = {"image/jpeg", "image/png", "image/gif", "image/webp"};
        
        for (String mimeType : validTypes) {
            MultipartFile file = mock(MultipartFile.class);
            List<MultipartFile> files = Arrays.asList(file);
            
            when(albumRepository.findById(1L)).thenReturn(Optional.of(testAlbum));
            when(file.getOriginalFilename()).thenReturn("image.jpg");
            when(file.getContentType()).thenReturn(mimeType);
            when(file.getSize()).thenReturn(1024L);
            when(file.isEmpty()).thenReturn(false);
            when(minioService.uploadFile(any(MultipartFile.class))).thenReturn("key");
            when(albumCoverRepository.save(any(AlbumCover.class))).thenReturn(testCover);
            when(minioService.getPresignedUrl("key")).thenReturn("url");

            assertDoesNotThrow(() -> albumCoverService.uploadCovers(1L, files));
        }
    }
}
