package am.iunetworks.musictinder.service;

import am.iunetworks.musictinder.dto.SongDTO;
import am.iunetworks.musictinder.model.Song;
import am.iunetworks.musictinder.model.Swipe;
import am.iunetworks.musictinder.model.User;
import am.iunetworks.musictinder.repository.SwipeRepository;
import am.iunetworks.musictinder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmotionTestService {
    
    private final DeezerService deezerService;
    private final UserRepository userRepository;
    private final SwipeRepository swipeRepository;
    
    /**
     * Detect emotion based on questionnaire answers
     * Questions are:
     * 1. How are you feeling right now? (happy, sad, energetic, calm, nostalgic, romantic)
     * 2. What activity would you like to do? (dance, relax, workout, study, party, sleep)
     * 3. What's your current energy level? (high, medium, low)
     */
    public String detectEmotion(Map<String, String> answers) {
        String feeling = answers.getOrDefault("feeling", "").toLowerCase();
        String activity = answers.getOrDefault("activity", "").toLowerCase();
        String energy = answers.getOrDefault("energy", "").toLowerCase();
        
        // Emotion mapping logic
        if (feeling.contains("happy") || activity.contains("dance") || activity.contains("party")) {
            return "happy";
        }
        if (feeling.contains("sad") || activity.contains("sleep")) {
            return "sad";
        }
        if (feeling.contains("energetic") || activity.contains("workout") || energy.contains("high")) {
            return "energetic";
        }
        if (feeling.contains("calm") || activity.contains("relax") || activity.contains("study") || energy.contains("low")) {
            return "calm";
        }
        if (feeling.contains("romantic") || activity.contains("romantic")) {
            return "romantic";
        }
        if (feeling.contains("nostalgic")) {
            return "nostalgic";
        }
        
        // Default based on energy level
        if (energy.contains("high")) {
            return "energetic";
        } else if (energy.contains("low")) {
            return "calm";
        }
        
        return "mixed";
    }
    
    /**
     * Get song recommendations based on detected emotion
     */
    public List<SongDTO> getSongsByEmotion(String emotion) {
        Map<String, String[]> emotionToGenres = new HashMap<>();
        emotionToGenres.put("happy", new String[]{"pop", "dance", "electronic", "disco"});
        emotionToGenres.put("sad", new String[]{"blues", "indie", "acoustic", "ballad"});
        emotionToGenres.put("energetic", new String[]{"rock", "metal", "punk", "electronic"});
        emotionToGenres.put("calm", new String[]{"jazz", "ambient", "classical", "chill"});
        emotionToGenres.put("romantic", new String[]{"love", "r&b", "soul", "ballad"});
        emotionToGenres.put("nostalgic", new String[]{"classic rock", "oldies", "retro", "vintage"});
        emotionToGenres.put("mixed", new String[]{"pop", "rock", "indie"});
        
        String[] genres = emotionToGenres.getOrDefault(emotion, new String[]{"pop"});
        List<Song> songs = new ArrayList<>();
        
        // Get songs from multiple genres for variety
        for (String genre : genres) {
            if (songs.size() >= 10) break;
            List<Song> genreSongs = deezerService.getSongsByGenre(genre, 5);
            songs.addAll(genreSongs);
        }
        
        // Remove duplicates and limit
        return songs.stream()
                .distinct()
                .limit(10)
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Find users with similar music taste based on emotion and swipe history
     */
    public List<User> findSimilarUsers(Long userId) {
        Optional<User> currentUserOpt = userRepository.findById(userId);
        if (currentUserOpt.isEmpty()) {
            return new ArrayList<>();
        }
        
        User currentUser = currentUserOpt.get();
        String userEmotion = currentUser.getDetectedEmotion();
        
        if (userEmotion == null || userEmotion.isEmpty()) {
            return new ArrayList<>();
        }
        
        // Get current user's liked songs
        List<Swipe> userLikes = swipeRepository.findLikedSwipesByUser(userId);
        Set<String> userLikedArtists = userLikes.stream()
                .map(swipe -> swipe.getSong().getArtist())
                .collect(Collectors.toSet());
        
        // Find users with same emotion
        List<User> usersWithSameEmotion = userRepository.findAll().stream()
                .filter(user -> !user.getId().equals(userId))
                .filter(user -> userEmotion.equals(user.getDetectedEmotion()))
                .collect(Collectors.toList());
        
        // Score users based on common artists
        Map<User, Integer> userScores = new HashMap<>();
        for (User otherUser : usersWithSameEmotion) {
            List<Swipe> otherLikes = swipeRepository.findLikedSwipesByUser(otherUser.getId());
            Set<String> otherLikedArtists = otherLikes.stream()
                    .map(swipe -> swipe.getSong().getArtist())
                    .collect(Collectors.toSet());
            
            // Count common artists
            int commonArtists = (int) userLikedArtists.stream()
                    .filter(otherLikedArtists::contains)
                    .count();
            
            if (commonArtists > 0 || otherLikes.size() > 0) {
                userScores.put(otherUser, commonArtists);
            }
        }
        
        // Sort by score (common artists) and return top 5
        return userScores.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
    
    /**
     * Save emotion to user profile
     */
    public void saveEmotionToUser(Long userId, String emotion) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setDetectedEmotion(emotion);
            userRepository.save(user);
            log.info("Saved emotion '{}' for user {}", emotion, userId);
        }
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

