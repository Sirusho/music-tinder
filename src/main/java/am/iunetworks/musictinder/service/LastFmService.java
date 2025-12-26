package am.iunetworks.musictinder.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class LastFmService {
    
    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    
    @Value("${lastfm.api.key:your-api-key}")
    private String apiKey;
    
    private static final String LASTFM_API_BASE = "https://ws.audioscrobbler.com/2.0";
    
    /**
     * Get similar artists
     */
    public List<String> getSimilarArtists(String artistName) {
        try {
            String url = LASTFM_API_BASE + "/?method=artist.getsimilar" +
                    "&artist=" + artistName.replace(" ", "+") +
                    "&api_key=" + apiKey +
                    "&format=json&limit=10";
            
            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            
            JsonNode root = objectMapper.readTree(response);
            JsonNode similarArtists = root.path("similarartists").path("artist");
            
            List<String> artists = new ArrayList<>();
            if (similarArtists.isArray()) {
                for (JsonNode artist : similarArtists) {
                    artists.add(artist.get("name").asText());
                }
            }
            return artists;
        } catch (Exception e) {
            log.error("Error getting similar artists from Last.fm: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Get top tracks for an artist
     */
    public List<String> getTopTracks(String artistName, int limit) {
        try {
            String url = LASTFM_API_BASE + "/?method=artist.gettoptracks" +
                    "&artist=" + artistName.replace(" ", "+") +
                    "&api_key=" + apiKey +
                    "&format=json&limit=" + limit;
            
            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            
            JsonNode root = objectMapper.readTree(response);
            JsonNode tracks = root.path("toptracks").path("track");
            
            List<String> trackNames = new ArrayList<>();
            if (tracks.isArray()) {
                for (JsonNode track : tracks) {
                    trackNames.add(track.get("name").asText());
                }
            }
            return trackNames;
        } catch (Exception e) {
            log.error("Error getting top tracks from Last.fm: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Get tags/genres for an artist
     */
    public List<String> getArtistTags(String artistName) {
        try {
            String url = LASTFM_API_BASE + "/?method=artist.gettoptags" +
                    "&artist=" + artistName.replace(" ", "+") +
                    "&api_key=" + apiKey +
                    "&format=json";
            
            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            
            JsonNode root = objectMapper.readTree(response);
            JsonNode tags = root.path("toptags").path("tag");
            
            List<String> tagList = new ArrayList<>();
            if (tags.isArray()) {
                for (JsonNode tag : tags) {
                    tagList.add(tag.get("name").asText());
                }
            }
            return tagList;
        } catch (Exception e) {
            log.error("Error getting tags from Last.fm: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
}

