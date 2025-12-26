package am.iunetworks.musictinder.service;

import am.iunetworks.musictinder.model.Song;
import am.iunetworks.musictinder.repository.SongRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
            String url = DEEZER_API_BASE + "/search?q=" + query.replace(" ", "%20") + "&limit=" + limit;
            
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
                        // Save or update in database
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
            log.error("Error searching songs from Deezer: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Get songs by genre
     */
    public List<Song> getSongsByGenre(String genre, int limit) {
        try {
            // First, get genre ID (simplified - using search with genre filter)
            String url = DEEZER_API_BASE + "/search?q=genre:\"" + genre + "\"&limit=" + limit;
            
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
     */
    public List<Song> getTrendingSongs(int limit) {
        // Get popular songs by searching for popular artists
        return searchSongs("popular", limit);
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
            Song song = new Song();
            song.setDeezerId(String.valueOf(track.get("id").asLong()));
            song.setTitle(track.get("title").asText());
            song.setDuration(track.get("duration").asInt());
            song.setPreviewUrl(track.has("preview") ? track.get("preview").asText() : null);
            song.setDeezerUrl(track.get("link").asText());
            
            // Artist info
            if (track.has("artist")) {
                JsonNode artist = track.get("artist");
                song.setArtist(artist.get("name").asText());
            }
            
            // Album info
            if (track.has("album")) {
                JsonNode album = track.get("album");
                song.setAlbum(album.get("title").asText());
                song.setCoverUrl(album.has("cover_medium") ? album.get("cover_medium").asText() : null);
            }
            
            return song;
        } catch (Exception e) {
            log.error("Error parsing track: {}", e.getMessage());
            return null;
        }
    }
}

