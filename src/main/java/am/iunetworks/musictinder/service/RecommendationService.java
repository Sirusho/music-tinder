package am.iunetworks.musictinder.service;

import am.iunetworks.musictinder.dto.RecommendationDTO;
import am.iunetworks.musictinder.dto.SongDTO;
import am.iunetworks.musictinder.model.Song;
import am.iunetworks.musictinder.model.Swipe;
import am.iunetworks.musictinder.model.User;
import am.iunetworks.musictinder.repository.SongRepository;
import am.iunetworks.musictinder.repository.SwipeRepository;
import am.iunetworks.musictinder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationService {
    
    // Spring AI ChatClient - will be injected if Spring AI is available
    // Using reflection to avoid compile-time dependency
    private Object chatClient;
    private final SwipeRepository swipeRepository;
    private final SongRepository songRepository;
    private final DeezerService deezerService;
    private final LastFmService lastFmService;
    private final UserRepository userRepository;
    private final EmotionTestService emotionTestService;
    
    /**
     * Get AI-powered recommendations based on user's swipe history and emotion
     */
    public RecommendationDTO getRecommendations(Long userId) {
        // Check if user has a detected emotion from the test
        Optional<User> userOpt = userRepository.findById(userId);
        String userEmotion = null;
        if (userOpt.isPresent() && userOpt.get().getDetectedEmotion() != null 
                && !userOpt.get().getDetectedEmotion().isEmpty()) {
            userEmotion = userOpt.get().getDetectedEmotion();
        }
        
        List<Swipe> likedSwipes = swipeRepository.findLikedSwipesByUser(userId);
        
        // If user has emotion but no swipes yet, use emotion-based recommendations
        if (likedSwipes.isEmpty() && userEmotion != null) {
            List<SongDTO> emotionSongs = emotionTestService.getSongsByEmotion(userEmotion);
            return new RecommendationDTO(
                    emotionSongs,
                    "Based on your " + userEmotion + " mood, here are some songs we think you'll love!",
                    userEmotion
            );
        }
        
        if (likedSwipes.isEmpty()) {
            // If no likes yet, return trending songs
            List<Song> trending = deezerService.getTrendingSongs(10);
            return new RecommendationDTO(
                    trending.stream().map(this::toDTO).collect(Collectors.toList()),
                    "Since you're new, here are some trending songs!",
                    "discovery"
            );
        }
        
        // Analyze user preferences
        List<String> likedArtists = likedSwipes.stream()
                .map(swipe -> swipe.getSong().getArtist())
                .distinct()
                .collect(Collectors.toList());
        
        List<String> likedGenres = likedSwipes.stream()
                .map(swipe -> swipe.getSong().getGenre())
                .filter(genre -> genre != null && !genre.isEmpty())
                .distinct()
                .collect(Collectors.toList());
        
        // Get similar artists using Last.fm
        List<String> similarArtists = new ArrayList<>();
        for (String artist : likedArtists.subList(0, Math.min(3, likedArtists.size()))) {
            similarArtists.addAll(lastFmService.getSimilarArtists(artist));
        }
        
        // Search for songs from similar artists
        List<Song> recommendations = new ArrayList<>();
        for (String artist : similarArtists.subList(0, Math.min(5, similarArtists.size()))) {
            recommendations.addAll(deezerService.searchSongs(artist, 3));
        }
        
        // If not enough recommendations, add genre-based or emotion-based
        if (recommendations.size() < 10) {
            if (userEmotion != null) {
                // Use emotion-based recommendations to fill the gap
                List<SongDTO> emotionSongs = emotionTestService.getSongsByEmotion(userEmotion);
                List<Long> existingIds = recommendations.stream()
                        .map(Song::getId)
                        .collect(Collectors.toList());
                // Convert DTOs to Song entities by looking them up in repository
                for (SongDTO dto : emotionSongs) {
                    if (recommendations.size() >= 10) break;
                    Optional<Song> songOpt = songRepository.findById(dto.getId());
                    if (songOpt.isPresent() && !existingIds.contains(songOpt.get().getId())) {
                        recommendations.add(songOpt.get());
                        existingIds.add(songOpt.get().getId());
                    }
                }
            }
            // If still not enough, add genre-based
            if (recommendations.size() < 10 && !likedGenres.isEmpty()) {
                String topGenre = likedGenres.get(0);
                List<Long> existingIds = recommendations.stream()
                        .map(Song::getId)
                        .collect(Collectors.toList());
                List<Song> genreSongs = deezerService.getSongsByGenre(topGenre, 10 - recommendations.size());
                for (Song song : genreSongs) {
                    if (recommendations.size() >= 10) break;
                    if (!existingIds.contains(song.getId())) {
                        recommendations.add(song);
                        existingIds.add(song.getId());
                    }
                }
            }
        }
        
        // Remove already swiped songs
        List<Long> swipedSongIds = likedSwipes.stream()
                .map(swipe -> swipe.getSong().getId())
                .collect(Collectors.toList());
        
        recommendations = recommendations.stream()
                .filter(song -> !swipedSongIds.contains(song.getId()))
                .limit(10)
                .collect(Collectors.toList());
        
        // Generate AI explanation
        String explanation = generateAIExplanation(likedArtists, likedGenres, userEmotion);
        String mood = userEmotion != null ? userEmotion : detectMood(likedSwipes);
        
        return new RecommendationDTO(
                recommendations.stream().map(this::toDTO).collect(Collectors.toList()),
                explanation,
                mood
        );
    }
    
    /**
     * Calculate match percentage for a song based on user preferences
     */
    public Double calculateMatchPercentage(Long userId, Song song) {
        List<Swipe> likedSwipes = swipeRepository.findLikedSwipesByUser(userId);
        
        if (likedSwipes.isEmpty()) {
            return 50.0; // Neutral score for new users
        }
        
        double score = 50.0; // Base score
        
        // Check if same artist
        long sameArtistCount = likedSwipes.stream()
                .filter(swipe -> swipe.getSong().getArtist().equalsIgnoreCase(song.getArtist()))
                .count();
        if (sameArtistCount > 0) {
            score += 30.0;
        }
        
        // Check if same genre
        if (song.getGenre() != null) {
            long sameGenreCount = likedSwipes.stream()
                    .filter(swipe -> song.getGenre().equalsIgnoreCase(swipe.getSong().getGenre()))
                    .count();
            if (sameGenreCount > 0) {
                score += 20.0;
            }
        }
        
        return Math.min(100.0, Math.max(0.0, score));
    }
    
    /**
     * Generate AI explanation for recommendations
     */
    private String generateAIExplanation(List<String> artists, List<String> genres, String emotion) {
        // Generate a simple explanation based on user preferences and emotion
        if (artists.isEmpty() && genres.isEmpty() && emotion == null) {
            return "Based on your music taste, we think you'll love these songs!";
        }
        
        StringBuilder explanation = new StringBuilder("Based on ");
        
        if (emotion != null) {
            explanation.append("your ").append(emotion).append(" mood");
            if (!artists.isEmpty() || !genres.isEmpty()) {
                explanation.append(" and ");
            }
        }
        
        if (!artists.isEmpty() || !genres.isEmpty()) {
            explanation.append("your love for ");
            if (!artists.isEmpty()) {
                explanation.append("artists like ").append(String.join(", ", artists.subList(0, Math.min(2, artists.size()))));
            }
            if (!genres.isEmpty()) {
                if (!artists.isEmpty()) explanation.append(" and ");
                explanation.append("genres like ").append(String.join(", ", genres.subList(0, Math.min(2, genres.size()))));
            }
        }
        
        explanation.append(", we've curated these recommendations just for you!");
        
        return explanation.toString();
    }
    
    /**
     * Detect mood from liked songs (simplified version without AI)
     */
    private String detectMood(List<Swipe> likedSwipes) {
        // Simple mood detection based on genre patterns
        // In a full implementation, this could use AI or more sophisticated analysis
        List<String> genres = likedSwipes.stream()
                .map(swipe -> swipe.getSong().getGenre())
                .filter(genre -> genre != null && !genre.isEmpty())
                .map(String::toLowerCase)
                .collect(Collectors.toList());
        
        // Simple genre-to-mood mapping
        for (String genre : genres) {
            if (genre.contains("pop") || genre.contains("dance")) return "energetic";
            if (genre.contains("rock") || genre.contains("metal")) return "energetic";
            if (genre.contains("jazz") || genre.contains("ambient")) return "calm";
            if (genre.contains("love") || genre.contains("romantic")) return "romantic";
            if (genre.contains("blues") || genre.contains("sad")) return "sad";
        }
        
        return "mixed";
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

