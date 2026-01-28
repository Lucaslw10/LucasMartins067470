package com.musicapi.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlbumDTO {
    private Long id;
    
    @NotBlank(message = "Title is required")
    private String title;
    
    private Integer releaseYear;
    
    private Set<Long> artistIds;
    
    private Set<String> coverUrls;
}
