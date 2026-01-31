package com.musicapi.config;

import com.musicapi.dto.AlbumDTO;
import com.musicapi.dto.ArtistDTO;
import com.musicapi.entity.Artist;
import com.musicapi.service.AlbumService;
import com.musicapi.service.ArtistService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.domain.Page;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.HashSet;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for Redis cache functionality.
 * Tests cache hits, misses, eviction, and key management.
 */
@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
        "spring.redis.host=localhost",
        "spring.redis.port=6379",
        "spring.cache.type=redis",
        "spring.cache.redis.time-to-live=600000"
})
public class RedisCacheIntegrationTest {

    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:7-alpine")
            .withExposedPorts(6379);

    @Autowired
    private ArtistService artistService;

    @Autowired
    private AlbumService albumService;

    @Autowired
    private CacheManager cacheManager;

    private ArtistDTO testArtist;
    private AlbumDTO testAlbum;

    @BeforeEach
    void setUp() {
        // Clear all caches before each test
        cacheManager.getCacheNames().forEach(name -> 
            Objects.requireNonNull(cacheManager.getCache(name)).clear()
        );

        // Create test data
        testArtist = new ArtistDTO();
        testArtist.setName("Test Artist");
        testArtist.setType(Artist.ArtistType.SINGER);
        testArtist = artistService.createArtist(testArtist);

        testAlbum = new AlbumDTO();
        testAlbum.setTitle("Test Album");
        testAlbum.setReleaseYear(2024);
        testAlbum.setArtistIds(new HashSet<>());
        testAlbum.getArtistIds().add(testArtist.getId());
        testAlbum = albumService.createAlbum(testAlbum);
    }

    @Test
    void testArtistCacheHit() {
        Cache artistCache = cacheManager.getCache("artists");
        assertNotNull(artistCache);

        // First call - cache miss
        artistCache.clear();
        ArtistDTO artist1 = artistService.getArtist(testArtist.getId());
        assertNotNull(artist1);

        // Verify cache contains the entry
        Cache.ValueWrapper cached = artistCache.get(testArtist.getId());
        assertNotNull(cached);
        assertEquals(artist1.getId(), ((ArtistDTO) cached.get()).getId());

        // Second call - cache hit
        ArtistDTO artist2 = artistService.getArtist(testArtist.getId());
        assertEquals(artist1.getId(), artist2.getId());
    }

    @Test
    void testAlbumCacheHit() {
        Cache albumCache = cacheManager.getCache("albums");
        assertNotNull(albumCache);

        // First call - cache miss
        albumCache.clear();
        AlbumDTO album1 = albumService.getAlbum(testAlbum.getId());
        assertNotNull(album1);

        // Verify cache contains the entry
        Cache.ValueWrapper cached = albumCache.get(testAlbum.getId());
        assertNotNull(cached);
        assertEquals(album1.getId(), ((AlbumDTO) cached.get()).getId());

        // Second call - cache hit
        AlbumDTO album2 = albumService.getAlbum(testAlbum.getId());
        assertEquals(album1.getId(), album2.getId());
    }

    @Test
    void testCacheEvictionOnCreate() {
        Cache artistCache = cacheManager.getCache("artists");
        assertNotNull(artistCache);

        // Populate cache
        artistService.getArtist(testArtist.getId());
        assertNotNull(artistCache.get(testArtist.getId()));

        // Create new artist - should evict cache
        ArtistDTO newArtist = new ArtistDTO();
        newArtist.setName("New Artist");
        newArtist.setType(Artist.ArtistType.BAND);
        artistService.createArtist(newArtist);

        // Cache should be cleared (allEntries=true on @CacheEvict)
        // Verify by attempting to get - should be cache miss
        Cache.ValueWrapper cached = artistCache.get(testArtist.getId());
        assertNull(cached);
    }

    @Test
    void testCacheEvictionOnUpdate() {
        Cache albumCache = cacheManager.getCache("albums");
        assertNotNull(albumCache);

        // Populate cache
        albumService.getAlbum(testAlbum.getId());
        assertNotNull(albumCache.get(testAlbum.getId()));

        // Update album - should evict cache
        AlbumDTO updateAlbum = new AlbumDTO();
        updateAlbum.setTitle("Updated Album");
        updateAlbum.setReleaseYear(2025);
        updateAlbum.setArtistIds(testAlbum.getArtistIds());
        albumService.updateAlbum(testAlbum.getId(), updateAlbum);

        // Cache should be cleared
        Cache.ValueWrapper cached = albumCache.get(testAlbum.getId());
        assertNull(cached);
    }

    @Test
    void testCacheEvictionOnDelete() {
        Cache artistCache = cacheManager.getCache("artists");
        assertNotNull(artistCache);

        // Populate cache
        artistService.getArtist(testArtist.getId());
        assertNotNull(artistCache.get(testArtist.getId()));

        // Delete artist - should evict cache
        artistService.deleteArtist(testArtist.getId());

        // Cache should be cleared
        Cache.ValueWrapper cached = artistCache.get(testArtist.getId());
        assertNull(cached);
    }

    @Test
    void testGetAllArtistsCaching() {
        Cache artistCache = cacheManager.getCache("artists");
        assertNotNull(artistCache);

        artistCache.clear();

        // First call - cache miss
        Page<ArtistDTO> page1 = artistService.getAllArtists(0, 10, "name", "asc");
        assertNotNull(page1);

        // Verify cache entry exists for pagination key
        String cacheKey = "0_10_name_asc";
        Cache.ValueWrapper cached = artistCache.get(cacheKey);
        assertNotNull(cached);

        // Second call - cache hit
        Page<ArtistDTO> page2 = artistService.getAllArtists(0, 10, "name", "asc");
        assertEquals(page1.getTotalElements(), page2.getTotalElements());
    }

    @Test
    void testSearchArtistsCaching() {
        Cache artistCache = cacheManager.getCache("artists");
        assertNotNull(artistCache);

        artistCache.clear();

        // First call - cache miss
        Page<ArtistDTO> page1 = artistService.searchArtistsByName("Test", 0, 10, "asc");
        assertNotNull(page1);

        // Verify cache entry exists for search key
        String cacheKey = "Test_0_10_asc";
        Cache.ValueWrapper cached = artistCache.get(cacheKey);
        assertNotNull(cached);

        // Second call - cache hit
        Page<ArtistDTO> page2 = artistService.searchArtistsByName("Test", 0, 10, "asc");
        assertEquals(page1.getTotalElements(), page2.getTotalElements());
    }

    @Test
    void testGetArtistsByTypeCaching() {
        Cache artistCache = cacheManager.getCache("artists");
        assertNotNull(artistCache);

        artistCache.clear();

        // First call - cache miss
        var artists1 = artistService.getArtistsByType(Artist.ArtistType.SINGER);
        assertNotNull(artists1);

        // Verify cache entry exists for type key
        String cacheKey = "SINGER";
        Cache.ValueWrapper cached = artistCache.get(cacheKey);
        assertNotNull(cached);

        // Second call - cache hit
        var artists2 = artistService.getArtistsByType(Artist.ArtistType.SINGER);
        assertEquals(artists1.size(), artists2.size());
    }

    @Test
    void testMultipleCacheKeys() {
        Cache albumCache = cacheManager.getCache("albums");
        assertNotNull(albumCache);

        albumCache.clear();

        // Cache multiple pagination results
        Page<AlbumDTO> page1 = albumService.getAllAlbums(0, 10, "title", "asc");
        Page<AlbumDTO> page2 = albumService.getAllAlbums(1, 10, "title", "asc");

        // Both should be cached with different keys
        String key1 = "0_10_title_asc";
        String key2 = "1_10_title_asc";

        Cache.ValueWrapper cached1 = albumCache.get(key1);
        Cache.ValueWrapper cached2 = albumCache.get(key2);

        assertNotNull(cached1);
        assertNotNull(cached2);
    }

    @Test
    void testCacheNullValueHandling() {
        Cache artistCache = cacheManager.getCache("artists");
        assertNotNull(artistCache);

        artistCache.clear();

        // CacheConfig has disableCachingNullValues()
        // Attempting to get non-existent artist should throw exception (not cached)
        assertThrows(RuntimeException.class, () -> artistService.getArtist(99999L));

        // Verify null is not cached
        Cache.ValueWrapper cached = artistCache.get(99999L);
        assertNull(cached);
    }

    @Test
    void testCacheRedisConnectivity() {
        // Verify Redis connection is working
        Cache artistCache = cacheManager.getCache("artists");
        assertNotNull(artistCache);

        // Put and get from cache
        ArtistDTO testData = new ArtistDTO();
        testData.setId(1L);
        testData.setName("Redis Test");
        testData.setType(Artist.ArtistType.SINGER);

        // Manually put value (simulating cache operation)
        artistCache.put("test_key", testData);
        
        Cache.ValueWrapper retrieved = artistCache.get("test_key");
        assertNotNull(retrieved);
        assertEquals("Redis Test", ((ArtistDTO) retrieved.get()).getName());
    }
}
