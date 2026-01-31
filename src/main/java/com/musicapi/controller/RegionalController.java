package com.musicapi.controller;

import com.musicapi.dto.RegionalDTO;
import com.musicapi.service.RegionalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/regionais")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Regionais", description = "Regional management APIs")
public class RegionalController {

    @Autowired
    private RegionalService regionalService;

    @GetMapping
    @Operation(summary = "Get all regionais")
    public ResponseEntity<List<RegionalDTO>> getAllRegionais() {
        return ResponseEntity.ok(regionalService.getAllRegionais());
    }

    @GetMapping("/active")
    @Operation(summary = "Get active regionais only")
    public ResponseEntity<List<RegionalDTO>> getActiveRegionais() {
        return ResponseEntity.ok(regionalService.getActiveRegionais());
    }

    @PostMapping("/sync")
    @Operation(summary = "Manually trigger regional synchronization")
    public ResponseEntity<String> syncRegionais() {
        regionalService.syncRegionais();
        return ResponseEntity.ok("Synchronization completed");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Inactivate a regional (soft delete)")
    public ResponseEntity<Void> deleteRegional(@PathVariable Integer id) {
        regionalService.deleteRegional(id);
        return ResponseEntity.noContent().build();
    }
}
