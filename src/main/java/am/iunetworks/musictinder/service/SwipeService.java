package am.iunetworks.musictinder.service;

import am.iunetworks.musictinder.model.Song;
import am.iunetworks.musictinder.model.Swipe;
import am.iunetworks.musictinder.model.User;
import am.iunetworks.musictinder.repository.SongRepository;
import am.iunetworks.musictinder.repository.SwipeRepository;
import am.iunetworks.musictinder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SwipeService {
    
    private final SwipeRepository swipeRepository;
    private final UserRepository userRepository;
    private final SongRepository songRepository;
    private final DeezerService deezerService;
    
    /**
     * Record a swipe (like or dislike)
     */
    @Transactional
    public Swipe recordSwipe(Long userId, Long songId, Boolean liked) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new RuntimeException("Song not found"));
        
        // Check if already swiped
        Optional<Swipe> existing = swipeRepository.findByUserIdAndSongId(userId, songId);
        if (existing.isPresent()) {
            Swipe swipe = existing.get();
            swipe.setLiked(liked);
            return swipeRepository.save(swipe);
        }
        
        // Create new swipe
        Swipe swipe = new Swipe();
        swipe.setUser(user);
        swipe.setSong(song);
        swipe.setLiked(liked);
        
        return swipeRepository.save(swipe);
    }
    
    /**
     * Get next song to swipe on
     * If no songs available, automatically fetch trending songs from Deezer
     */
    public Optional<Song> getNextSong(Long userId) {
        List<Song> unswiped = songRepository.findUnswipedSongsForUser(userId);
        
        // If no unswiped songs, try to fetch new songs from Deezer
        if (unswiped.isEmpty()) {
            log.info("No unswiped songs found, fetching trending songs from Deezer...");
            List<Song> trendingSongs = deezerService.getTrendingSongs(50);
            
            if (trendingSongs.isEmpty()) {
                // Try alternative: search for popular artists
                trendingSongs = deezerService.searchSongs("The Weeknd", 20);
                if (trendingSongs.isEmpty()) {
                    trendingSongs = deezerService.searchSongs("Ed Sheeran", 20);
                }
                if (trendingSongs.isEmpty()) {
                    trendingSongs = deezerService.searchSongs("Taylor Swift", 20);
                }
            }
            
            // Now get unswiped songs again
            unswiped = songRepository.findUnswipedSongsForUser(userId);
        }
        
        if (unswiped.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(unswiped.get(0));
    }
}

