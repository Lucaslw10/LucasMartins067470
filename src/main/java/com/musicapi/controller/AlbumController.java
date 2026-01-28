package com.musicapi.controller;

import com.musicapi.dto.AlbumDTO;
import com.musicapi.entity.Artist;
import com.musicapi.service.AlbumCoverService;
import com.musicapi.service.AlbumService;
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
    @Operation(summary = "Create a new album")
    public ResponseEntity<AlbumDTO> createAlbum(@Valid @RequestBody AlbumDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(albumService.createAlbum(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing album")
    public ResponseEntity<AlbumDTO> updateAlbum(@PathVariable Long id, @Valid @RequestBody AlbumDTO dto) {
        return ResponseEntity.ok(albumService.updateAlbum(id, dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get album by ID")
    public ResponseEntity<AlbumDTO> getAlbum(@PathVariable Long id) {
        return ResponseEntity.ok(albumService.getAlbum(id));
    }

    @GetMapping
    @Operation(summary = "Get all albums with pagination")
    public ResponseEntity<Page<AlbumDTO>> getAllAlbums(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(albumService.getAllAlbums(page, size, sortBy, sortDir));
    }

    @GetMapping("/by-artist-type/{type}")
    @Operation(summary = "Get albums by artist type (SINGER or BAND)")
    public ResponseEntity<Page<AlbumDTO>> getAlbumsByArtistType(
            @PathVariable Artist.ArtistType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(albumService.getAlbumsByArtistType(type, page, size));
    }

    @GetMapping("/search")
    @Operation(summary = "Search albums by artist name")
    public ResponseEntity<Page<AlbumDTO>> searchAlbumsByArtistName(
            @RequestParam String artistName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(albumService.searchAlbumsByArtistName(artistName, page, size, sortDir));
    }

    @PostMapping("/{id}/covers")
    @Operation(summary = "Upload one or more album covers")
    public ResponseEntity<List<String>> uploadCovers(
            @PathVariable Long id,
            @RequestParam("files") List<MultipartFile> files) {
        return ResponseEntity.ok(albumCoverService.uploadCovers(id, files));
    }

    @GetMapping("/{id}/covers")
    @Operation(summary = "Get presigned URLs for album covers")
    public ResponseEntity<List<String>> getAlbumCovers(@PathVariable Long id) {
        return ResponseEntity.ok(albumCoverService.getAlbumCoverUrls(id));
    }
}
