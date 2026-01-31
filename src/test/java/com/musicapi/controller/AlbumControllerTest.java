package com.musicapi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.musicapi.dto.AlbumDTO;
import com.musicapi.entity.Artist;
import com.musicapi.service.AlbumCoverService;
import com.musicapi.service.AlbumService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.HashSet;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AlbumController.class)
@AutoConfigureMockMvc
class AlbumControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AlbumService albumService;

    @MockBean
    private AlbumCoverService albumCoverService;

    @Test
    @WithMockUser
    void testGetAlbum() throws Exception {
        AlbumDTO albumDTO = new AlbumDTO();
        albumDTO.setId(1L);
        albumDTO.setTitle("Harakiri");
        albumDTO.setReleaseYear(2012);
        albumDTO.setArtistIds(new HashSet<>(Arrays.asList(1L)));

        when(albumService.getAlbum(1L)).thenReturn(albumDTO);

        mockMvc.perform(get("/api/v1/albums/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Harakiri"))
                .andExpect(jsonPath("$.releaseYear").value(2012));
    }

    @Test
    @WithMockUser
    void testGetAllAlbums() throws Exception {
        AlbumDTO albumDTO = new AlbumDTO();
        albumDTO.setId(1L);
        albumDTO.setTitle("Harakiri");
        albumDTO.setReleaseYear(2012);

        Page<AlbumDTO> page = new PageImpl<>(Arrays.asList(albumDTO));
        when(albumService.getAllAlbums(anyInt(), anyInt(), anyString(), anyString())).thenReturn(page);

        mockMvc.perform(get("/api/v1/albums")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Harakiri"));
    }

    @Test
    @WithMockUser
    void testCreateAlbum() throws Exception {
        AlbumDTO inputDTO = new AlbumDTO();
        inputDTO.setTitle("New Album");
        inputDTO.setReleaseYear(2024);
        inputDTO.setArtistIds(new HashSet<>(Arrays.asList(1L)));

        AlbumDTO outputDTO = new AlbumDTO();
        outputDTO.setId(1L);
        outputDTO.setTitle("New Album");
        outputDTO.setReleaseYear(2024);
        outputDTO.setArtistIds(new HashSet<>(Arrays.asList(1L)));

        when(albumService.createAlbum(any(AlbumDTO.class))).thenReturn(outputDTO);

        mockMvc.perform(post("/api/v1/albums")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("New Album"))
                .andExpect(jsonPath("$.releaseYear").value(2024));
    }

    @Test
    @WithMockUser
    void testUpdateAlbum() throws Exception {
        AlbumDTO updateDTO = new AlbumDTO();
        updateDTO.setTitle("Updated Album");
        updateDTO.setReleaseYear(2025);
        updateDTO.setArtistIds(new HashSet<>(Arrays.asList(1L)));

        AlbumDTO resultDTO = new AlbumDTO();
        resultDTO.setId(1L);
        resultDTO.setTitle("Updated Album");
        resultDTO.setReleaseYear(2025);

        when(albumService.updateAlbum(anyLong(), any(AlbumDTO.class))).thenReturn(resultDTO);

        mockMvc.perform(put("/api/v1/albums/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Album"));
    }

    @Test
    @WithMockUser
    void testDeleteAlbum() throws Exception {
        doNothing().when(albumService).deleteAlbum(1L);

        mockMvc.perform(delete("/api/v1/albums/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(albumService, times(1)).deleteAlbum(1L);
    }

    @Test
    @WithMockUser
    void testGetAlbumsByArtistType() throws Exception {
        AlbumDTO albumDTO = new AlbumDTO();
        albumDTO.setId(1L);
        albumDTO.setTitle("Solo Album");
        albumDTO.setReleaseYear(2020);

        Page<AlbumDTO> page = new PageImpl<>(Arrays.asList(albumDTO));
        when(albumService.getAlbumsByArtistType(any(Artist.ArtistType.class), anyInt(), anyInt()))
                .thenReturn(page);

        mockMvc.perform(get("/api/v1/albums/by-artist-type/SINGER")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Solo Album"));
    }

    @Test
    @WithMockUser
    void testSearchAlbumsByArtistName() throws Exception {
        AlbumDTO albumDTO = new AlbumDTO();
        albumDTO.setId(1L);
        albumDTO.setTitle("Harakiri");
        albumDTO.setReleaseYear(2012);

        Page<AlbumDTO> page = new PageImpl<>(Arrays.asList(albumDTO));
        when(albumService.searchAlbumsByArtistName(anyString(), anyInt(), anyInt(), anyString()))
                .thenReturn(page);

        mockMvc.perform(get("/api/v1/albums/search")
                        .param("artistName", "Serj")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Harakiri"));
    }
}
