package com.musicapi.controller;

import com.musicapi.dto.AlbumDTO;
import com.musicapi.entity.Artist;
import com.musicapi.service.AlbumCoverService;
import com.musicapi.service.AlbumService;
import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/albums")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Albums", description = "Album management APIs")
public class AlbumController {

    @Autowired
    private AlbumService albumService;

    @Autowired
    private AlbumCoverService albumCoverService;

    @PostMapping
    @Timed(value = "album.create", description = "Time taken to create album")
    @Counted(value = "album.create.count", description = "Total albums created")
    @Operation(summary = "Create a new album")
    public ResponseEntity<AlbumDTO> createAlbum(@Valid @RequestBody AlbumDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(albumService.createAlbum(dto));
    }

    @PutMapping("/{id}")
    @Timed(value = "album.update", description = "Time taken to update album")
    @Operation(summary = "Update an existing album")
    public ResponseEntity<AlbumDTO> updateAlbum(@PathVariable Long id, @Valid @RequestBody AlbumDTO dto) {
        return ResponseEntity.ok(albumService.updateAlbum(id, dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get album by ID")
    public ResponseEntity<AlbumDTO> getAlbum(@PathVariable Long id) {
        return ResponseEntity.ok(albumService.getAlbum(id));
    }

    @GetMapping("/{id}")
    @Timed(value = "album.get", description = "Time taken to retrieve album")
    @Counted(value = "album.get.count", description = "Total album retrievals")
    @Operation(summary = "Get album by ID")
    public ResponseEntity<AlbumDTO> getAlbum(@PathVariable Long id) {
        return ResponseEntity.ok(albumService.getAlbum(id));
    }

    @GetMapping
    @Timed(value = "album.list", description = "Time taken to list all albums")
    @Counted(value = "album.list.count", description = "Total album list requests")
    @Operation(summary = "Get all albums with pagination")
    public ResponseEntity<Page<AlbumDTO>> getAllAlbums(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(albumService.getAllAlbums(page, size, sortBy, sortDir));
    }

    @GetMapping("/by-artist-type/{type}")
    @Timed(value = "album.filter", description = "Time taken to filter albums by artist type")
    @Operation(summary = "Get albums by artist type (SINGER or BAND)")
    public ResponseEntity<Page<AlbumDTO>> getAlbumsByArtistType(
            @PathVariable Artist.ArtistType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(albumService.getAlbumsByArtistType(type, page, size));
    }

    @GetMapping("/search")
    @Timed(value = "album.search", description = "Time taken to search albums")
    @Counted(value = "album.search.count", description = "Total album searches")
    @Operation(summary = "Search albums by artist name")
    public ResponseEntity<Page<AlbumDTO>> searchAlbumsByArtistName(
            @RequestParam String artistName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(albumService.searchAlbumsByArtistName(artistName, page, size, sortDir));
    }

    @PostMapping("/{id}/covers")
    @Timed(value = "album.upload.covers", description = "Time taken to upload album covers")
    @Counted(value = "album.covers.upload.count", description = "Total cover uploads")
    @Operation(summary = "Upload one or more album covers")
    public ResponseEntity<List<String>> uploadCovers(
            @PathVariable Long id,
            @RequestParam("files") List<MultipartFile> files) {
        return ResponseEntity.ok(albumCoverService.uploadCovers(id, files));
    }

    @GetMapping("/{id}/covers")
    @Timed(value = "album.get.covers", description = "Time taken to retrieve album covers")
    @Operation(summary = "Get presigned URLs for album covers")
    public ResponseEntity<List<String>> getAlbumCovers(@PathVariable Long id) {
        return ResponseEntity.ok(albumCoverService.getAlbumCoverUrls(id));
    }

    @DeleteMapping("/{id}")
    @Timed(value = "album.delete", description = "Time taken to delete album")
    @Counted(value = "album.delete.count", description = "Total albums deleted")
    @Operation(summary = "Delete an album")
    public ResponseEntity<Void> deleteAlbum(@PathVariable Long id) {
        albumService.deleteAlbum(id);
        return ResponseEntity.noContent().build();
    }
}
