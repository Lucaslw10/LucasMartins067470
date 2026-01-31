package com.musicapi.controller;

import com.musicapi.dto.ArtistDTO;
import com.musicapi.entity.Artist;
import com.musicapi.service.ArtistService;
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

import java.util.List;

@RestController
@RequestMapping("/api/v1/artists")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Artists", description = "Artist management APIs")
public class ArtistController {

    @Autowired
    private ArtistService artistService;

    @PostMapping
    @Timed(value = "artist.create", description = "Time taken to create artist")
    @Counted(value = "artist.create.count", description = "Total artists created")
    @Operation(summary = "Create a new artist")
    public ResponseEntity<ArtistDTO> createArtist(@Valid @RequestBody ArtistDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(artistService.createArtist(dto));
    }

    @PutMapping("/{id}")
    @Timed(value = "artist.update", description = "Time taken to update artist")
    @Operation(summary = "Update an existing artist")
    public ResponseEntity<ArtistDTO> updateArtist(@PathVariable Long id, @Valid @RequestBody ArtistDTO dto) {
        return ResponseEntity.ok(artistService.updateArtist(id, dto));
    }

    @GetMapping("/{id}")
    @Timed(value = "artist.get", description = "Time taken to retrieve artist")
    @Counted(value = "artist.get.count", description = "Total artist retrievals")
    @Operation(summary = "Get artist by ID")
    public ResponseEntity<ArtistDTO> getArtist(@PathVariable Long id) {
        return ResponseEntity.ok(artistService.getArtist(id));
    }

    @GetMapping
    @Timed(value = "artist.list", description = "Time taken to list all artists")
    @Counted(value = "artist.list.count", description = "Total artist list requests")
    @Operation(summary = "Get all artists with pagination and sorting")
    public ResponseEntity<Page<ArtistDTO>> getAllArtists(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(artistService.getAllArtists(page, size, sortBy, sortDir));
    }

    @GetMapping("/search")
    @Timed(value = "artist.search", description = "Time taken to search artists")
    @Counted(value = "artist.search.count", description = "Total artist searches")
    @Operation(summary = "Search artists by name with alphabetical ordering")
    public ResponseEntity<Page<ArtistDTO>> searchArtistsByName(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String sortDir) {
        return ResponseEntity.ok(artistService.searchArtistsByName(name, page, size, sortDir));
    }

    @GetMapping("/by-type/{type}")
    @Timed(value = "artist.filter", description = "Time taken to filter artists by type")
    @Operation(summary = "Get artists by type (SINGER or BAND)")
    public ResponseEntity<List<ArtistDTO>> getArtistsByType(@PathVariable Artist.ArtistType type) {
        return ResponseEntity.ok(artistService.getArtistsByType(type));
    }

    @DeleteMapping("/{id}")
    @Timed(value = "artist.delete", description = "Time taken to delete artist")
    @Counted(value = "artist.delete.count", description = "Total artists deleted")
    @Operation(summary = "Delete an artist")
    public ResponseEntity<Void> deleteArtist(@PathVariable Long id) {
        artistService.deleteArtist(id);
        return ResponseEntity.noContent().build();
    }
}
