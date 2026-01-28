package com.musicapi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.musicapi.dto.ArtistDTO;
import com.musicapi.entity.Artist;
import com.musicapi.service.ArtistService;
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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ArtistController.class)
@AutoConfigureMockMvc
class ArtistControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ArtistService artistService;

    @Test
    @WithMockUser
    void testGetArtist() throws Exception {
        ArtistDTO artistDTO = new ArtistDTO();
        artistDTO.setId(1L);
        artistDTO.setName("Serj Tankian");
        artistDTO.setType(Artist.ArtistType.SINGER);

        when(artistService.getArtist(1L)).thenReturn(artistDTO);

        mockMvc.perform(get("/api/v1/artists/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Serj Tankian"))
                .andExpect(jsonPath("$.type").value("SINGER"));
    }

    @Test
    @WithMockUser
    void testGetAllArtists() throws Exception {
        ArtistDTO artistDTO = new ArtistDTO();
        artistDTO.setId(1L);
        artistDTO.setName("Serj Tankian");
        artistDTO.setType(Artist.ArtistType.SINGER);

        Page<ArtistDTO> page = new PageImpl<>(Arrays.asList(artistDTO));
        when(artistService.getAllArtists(anyInt(), anyInt(), anyString(), anyString())).thenReturn(page);

        mockMvc.perform(get("/api/v1/artists")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Serj Tankian"));
    }

    @Test
    @WithMockUser
    void testCreateArtist() throws Exception {
        ArtistDTO inputDTO = new ArtistDTO();
        inputDTO.setName("New Artist");
        inputDTO.setType(Artist.ArtistType.BAND);

        ArtistDTO outputDTO = new ArtistDTO();
        outputDTO.setId(1L);
        outputDTO.setName("New Artist");
        outputDTO.setType(Artist.ArtistType.BAND);

        when(artistService.createArtist(any(ArtistDTO.class))).thenReturn(outputDTO);

        mockMvc.perform(post("/api/v1/artists")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("New Artist"))
                .andExpect(jsonPath("$.type").value("BAND"));
    }
}
