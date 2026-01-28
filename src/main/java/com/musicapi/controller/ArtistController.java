package com.musicapi.controller;

import com.musicapi.dto.ArtistDTO;
import com.musicapi.entity.Artist;
import com.musicapi.service.ArtistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/artists")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Artists", description = "Artist management APIs")
public class ArtistController {

    @Autowired
    private ArtistService artistService;

    @PostMapping
    @Operation(summary = "Create a new artist")
    public ResponseEntity<ArtistDTO> createArtist(@Valid @RequestBody ArtistDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(artistService.createArtist(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing artist")
    public ResponseEntity<ArtistDTO> updateArtist(@PathVariable Long id, @Valid @RequestBody ArtistDTO dto) {
        return ResponseEntity.ok(artistService.updateArtist(id, dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get artist by ID")
    public ResponseEntity<ArtistDTO> getArtist(@PathVariable Long id) {
        return ResponseEntity.ok(artistService.getArtist(id));
    }

    @GetMapping
    @Operation(summary = "Get all artists with pagination and sorting")
    public ResponseEntity<Page<ArtistDTO>> getAllArtists(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(artistService.getAllArtists(page, size, sortBy, sortDir));
    }

    @GetMapping("/search")
    @Operation(summary = "Search artists by name with alphabetical ordering")
    public ResponseEntity<Page<ArtistDTO>> searchArtistsByName(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(artistService.searchArtistsByName(name, page, size, sortDir));
    }

    @GetMapping("/by-type/{type}")
    @Operation(summary = "Get artists by type (SINGER or BAND)")
    public ResponseEntity<List<ArtistDTO>> getArtistsByType(@PathVariable Artist.ArtistType type) {
        return ResponseEntity.ok(artistService.getArtistsByType(type));
    }
}
