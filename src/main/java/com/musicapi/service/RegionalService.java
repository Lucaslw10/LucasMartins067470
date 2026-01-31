package com.musicapi.service;

import com.musicapi.dto.RegionalDTO;
import com.musicapi.entity.Regional;
import com.musicapi.repository.RegionalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import java.io.InputStream;
import java.util.Collections;
import java.util.Arrays;

@Service
public class RegionalService {

    @Autowired
    private RegionalRepository regionalRepository;

    @Value("${regional.api.url}")
    private String regionalApiUrl;

    private final WebClient webClient;

    public RegionalService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    @Scheduled(cron = "${regional.sync.cron}")
    @Transactional
    public void syncRegionais() {
        try {
            List<RegionalDTO> externalRegionais = fetchExternalRegionais();
            
            Map<Integer, Regional> currentRegionais = regionalRepository.findAll().stream()
                    .collect(Collectors.toMap(Regional::getId, r -> r));

            Set<Integer> externalIds = externalRegionais.stream()
                    .map(RegionalDTO::getId)
                    .collect(Collectors.toSet());

            // Process external regionais
            for (RegionalDTO dto : externalRegionais) {
                Regional existing = currentRegionais.get(dto.getId());
                
                if (existing == null) {
                    // New regional - insert
                    Regional newRegional = new Regional();
                    newRegional.setId(dto.getId());
                    newRegional.setNome(dto.getNome());
                    newRegional.setAtivo(true);
                    regionalRepository.save(newRegional);
                } else if (!existing.getNome().equals(dto.getNome())) {
                    // Name changed - inactivate old and create new
                    existing.setAtivo(false);
                    regionalRepository.save(existing);
                    
                    Regional newRegional = new Regional();
                    newRegional.setId(dto.getId());
                    newRegional.setNome(dto.getNome());
                    newRegional.setAtivo(true);
                    regionalRepository.save(newRegional);
                }
            }

            // Inactivate regionais not in external API
            for (Regional regional : currentRegionais.values()) {
                if (!externalIds.contains(regional.getId()) && regional.getAtivo()) {
                    regional.setAtivo(false);
                    regionalRepository.save(regional);
                }
            }
        } catch (Exception e) {
            // Log error but don't fail
            System.err.println("Error syncing regionais: " + e.getMessage());
        }
    }

    private List<RegionalDTO> fetchExternalRegionais() {
        try {
            List<RegionalDTO> list = webClient.get()
                    .uri(regionalApiUrl)
                    .retrieve()
                    .bodyToFlux(RegionalDTO.class)
                    .collectList()
                    .block();

            if (list == null || list.isEmpty()) {
                return loadFallbackRegionais();
            }

            return list;
        } catch (Exception e) {
            // Could not reach external API, fallback to bundled resource
            System.err.println("Failed to fetch external regionais: " + e.getMessage());
            return loadFallbackRegionais();
        }
    }

    private List<RegionalDTO> loadFallbackRegionais() {
        try {
            ClassPathResource resource = new ClassPathResource("regionais-fallback.json");
            if (!resource.exists()) {
                return Collections.emptyList();
            }
            InputStream is = resource.getInputStream();
            ObjectMapper mapper = new ObjectMapper();
            RegionalDTO[] arr = mapper.readValue(is, RegionalDTO[].class);
            return Arrays.asList(arr);
        } catch (Exception ex) {
            System.err.println("Error loading fallback regionais: " + ex.getMessage());
            return Collections.emptyList();
        }
    }

    public List<RegionalDTO> getAllRegionais() {
        return regionalRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<RegionalDTO> getActiveRegionais() {
        return regionalRepository.findByAtivo(true).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteRegional(Integer id) {
        Regional regional = regionalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Regional not found"));
        
        // Soft delete - just inactivate
        regional.setAtivo(false);
        regionalRepository.save(regional);
    }

    private RegionalDTO convertToDTO(Regional regional) {
        RegionalDTO dto = new RegionalDTO();
        dto.setId(regional.getId());
        dto.setNome(regional.getNome());
        dto.setAtivo(regional.getAtivo());
        return dto;
    }
}
