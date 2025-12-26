package am.iunetworks.musictinder.controller;

import am.iunetworks.musictinder.dto.SongDTO;
import am.iunetworks.musictinder.model.Song;
import am.iunetworks.musictinder.service.DeezerService;
import am.iunetworks.musictinder.service.RecommendationService;
import am.iunetworks.musictinder.service.SwipeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/music")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MusicController {
    
    private final DeezerService deezerService;
    private final SwipeService swipeService;
    private final RecommendationService recommendationService;
    
    @GetMapping("/search")
    public ResponseEntity<List<SongDTO>> searchSongs(
            @RequestParam String query,
            @RequestParam(defaultValue = "20") int limit) {
        List<Song> songs = deezerService.searchSongs(query, limit);
        List<SongDTO> dtos = songs.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
    
    @GetMapping("/genre/{genre}")
    public ResponseEntity<List<SongDTO>> getSongsByGenre(
            @PathVariable String genre,
            @RequestParam(defaultValue = "20") int limit) {
        List<Song> songs = deezerService.getSongsByGenre(genre, limit);
        List<SongDTO> dtos = songs.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
    
    @GetMapping("/trending")
    public ResponseEntity<List<SongDTO>> getTrendingSongs(
            @RequestParam(defaultValue = "20") int limit) {
        List<Song> songs = deezerService.getTrendingSongs(limit);
        List<SongDTO> dtos = songs.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
    
    @GetMapping("/next/{userId}")
    public ResponseEntity<SongDTO> getNextSong(@PathVariable Long userId) {
        return swipeService.getNextSong(userId)
                .map(song -> {
                    SongDTO dto = toDTO(song);
                    dto.setMatchPercentage(recommendationService.calculateMatchPercentage(userId, song));
                    return ResponseEntity.ok(dto);
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/test-deezer")
    public ResponseEntity<String> testDeezer() {
        List<Song> songs = deezerService.searchSongs("The Weeknd", 3);
        return ResponseEntity.ok("Found " + songs.size() + " songs. First: " + 
            (songs.isEmpty() ? "None" : songs.get(0).getTitle()));
    }
    
    private SongDTO toDTO(Song song) {
        SongDTO dto = new SongDTO();
        dto.setId(song.getId());
        dto.setDeezerId(song.getDeezerId());
        dto.setTitle(song.getTitle());
        dto.setArtist(song.getArtist());
        dto.setAlbum(song.getAlbum());
        dto.setGenre(song.getGenre());
        dto.setDuration(song.getDuration());
        dto.setPreviewUrl(song.getPreviewUrl());
        dto.setCoverUrl(song.getCoverUrl());
        dto.setDeezerUrl(song.getDeezerUrl());
        return dto;
    }
}

