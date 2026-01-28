package com.musicapi.repository;

import com.musicapi.entity.Album;
import com.musicapi.entity.Artist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AlbumRepository extends JpaRepository<Album, Long> {
    
    Page<Album> findAll(Pageable pageable);
    
    Page<Album> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    
    @Query("SELECT DISTINCT a FROM Album a JOIN a.artists art WHERE art.type = :artistType")
    Page<Album> findByArtistType(@Param("artistType") Artist.ArtistType artistType, Pageable pageable);
    
    @Query("SELECT DISTINCT a FROM Album a JOIN a.artists art WHERE LOWER(art.name) LIKE LOWER(CONCAT('%', :artistName, '%'))")
    Page<Album> findByArtistName(@Param("artistName") String artistName, Pageable pageable);
}
