package am.iunetworks.musictinder.service;

import am.iunetworks.musictinder.model.Song;
import am.iunetworks.musictinder.repository.SongRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeezerService {
    
    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final SongRepository songRepository;
    
    private static final String DEEZER_API_BASE = "https://api.deezer.com";
    
    /**
     * Search for songs by query
     */
    public List<Song> searchSongs(String query, int limit) {
        try {
            String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
            String url = DEEZER_API_BASE + "/search?q=" + encodedQuery + "&limit=" + limit;
            
            log.debug("Searching Deezer API: {}", url);
            
            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            
            if (response == null || response.isEmpty()) {
                log.warn("Empty response from Deezer API");
                return new ArrayList<>();
            }
            
            JsonNode root = objectMapper.readTree(response);
            JsonNode data = root.get("data");
            
            List<Song> songs = new ArrayList<>();
            if (data != null && data.isArray()) {
                log.debug("Found {} tracks from Deezer", data.size());
                for (JsonNode track : data) {
                    Song song = parseTrack(track);
                    if (song != null) {
                        // Save or update in database
                        Optional<Song> existing = songRepository.findByDeezerId(song.getDeezerId());
                        if (existing.isPresent()) {
                            songs.add(existing.get());
                        } else {
                            songs.add(songRepository.save(song));
                        }
                    }
                }
            } else {
                log.warn("No data array in Deezer response: {}", response.substring(0, Math.min(200, response.length())));
            }
            return songs;
        } catch (Exception e) {
            log.error("Error searching songs from Deezer: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Get songs by genre
     */
    public List<Song> getSongsByGenre(String genre, int limit) {
        try {
            // First, get genre ID (simplified - using search with genre filter)
            String encodedGenre = URLEncoder.encode(genre, StandardCharsets.UTF_8);
            String url = DEEZER_API_BASE + "/search?q=" + encodedGenre + "&limit=" + limit;
            
            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            
            JsonNode root = objectMapper.readTree(response);
            JsonNode data = root.get("data");
            
            List<Song> songs = new ArrayList<>();
            if (data != null && data.isArray()) {
                for (JsonNode track : data) {
                    Song song = parseTrack(track);
                    if (song != null) {
                        song.setGenre(genre);
                        Optional<Song> existing = songRepository.findByDeezerId(song.getDeezerId());
                        if (existing.isPresent()) {
                            songs.add(existing.get());
                        } else {
                            songs.add(songRepository.save(song));
                        }
                    }
                }
            }
            return songs;
        } catch (Exception e) {
            log.error("Error getting songs by genre from Deezer: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Get trending/popular songs
     * Uses multiple popular artists to get diverse trending content
     */
    public List<Song> getTrendingSongs(int limit) {
        List<Song> allSongs = new ArrayList<>();
        
        // Search for popular artists to get trending songs
        String[] popularArtists = {
            "The Weeknd", "Ed Sheeran", "Taylor Swift", "Drake", 
            "Ariana Grande", "Billie Eilish", "Post Malone", "Dua Lipa"
        };
        
        int songsPerArtist = Math.max(1, limit / popularArtists.length);
        
        for (String artist : popularArtists) {
            if (allSongs.size() >= limit) break;
            
            List<Song> artistSongs = searchSongs(artist, songsPerArtist);
            allSongs.addAll(artistSongs);
        }
        
        // If still not enough, try genre-based search
        if (allSongs.size() < limit) {
            String[] genres = {"pop", "rock", "hip hop", "electronic"};
            for (String genre : genres) {
                if (allSongs.size() >= limit) break;
                List<Song> genreSongs = getSongsByGenre(genre, 10);
                allSongs.addAll(genreSongs);
            }
        }
        
        return allSongs.stream().limit(limit).collect(Collectors.toList());
    }
    
    /**
     * Get song by Deezer ID
     */
    public Optional<Song> getSongByDeezerId(String deezerId) {
        Optional<Song> existing = songRepository.findByDeezerId(deezerId);
        if (existing.isPresent()) {
            return existing;
        }
        
        try {
            String url = DEEZER_API_BASE + "/track/" + deezerId;
            
            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            
            JsonNode track = objectMapper.readTree(response);
            Song song = parseTrack(track);
            
            if (song != null) {
                return Optional.of(songRepository.save(song));
            }
        } catch (Exception e) {
            log.error("Error getting song from Deezer: {}", e.getMessage());
        }
        
        return Optional.empty();
    }
    
    /**
     * Parse Deezer track JSON to Song entity
     */
    private Song parseTrack(JsonNode track) {
        try {
            if (track == null || !track.has("id")) {
                log.warn("Invalid track node: {}", track);
                return null;
            }
            
            Song song = new Song();
            song.setDeezerId(String.valueOf(track.get("id").asLong()));
            
            if (track.has("title")) {
                song.setTitle(track.get("title").asText());
            }
            
            if (track.has("duration")) {
                song.setDuration(track.get("duration").asInt());
            }
            
            song.setPreviewUrl(track.has("preview") && !track.get("preview").isNull() ? track.get("preview").asText() : null);
            song.setDeezerUrl(track.has("link") ? track.get("link").asText() : null);
            
            // Artist info
            if (track.has("artist") && !track.get("artist").isNull()) {
                JsonNode artist = track.get("artist");
                if (artist.has("name")) {
                    song.setArtist(artist.get("name").asText());
                }
            }
            
            // Album info
            if (track.has("album") && !track.get("album").isNull()) {
                JsonNode album = track.get("album");
                if (album.has("title")) {
                    song.setAlbum(album.get("title").asText());
                }
                if (album.has("cover_medium") && !album.get("cover_medium").isNull()) {
                    song.setCoverUrl(album.get("cover_medium").asText());
                } else if (album.has("cover") && !album.get("cover").isNull()) {
                    song.setCoverUrl(album.get("cover").asText());
                }
            }
            
            // Validate required fields
            if (song.getTitle() == null || song.getTitle().isEmpty()) {
                log.warn("Song missing title, skipping: {}", track);
                return null;
            }
            
            return song;
        } catch (Exception e) {
            log.error("Error parsing track: {}", e.getMessage(), e);
            return null;
        }
    }
}

