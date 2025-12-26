package am.iunetworks.musictinder.repository;

import am.iunetworks.musictinder.model.Song;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SongRepository extends JpaRepository<Song, Long> {
    Optional<Song> findByDeezerId(String deezerId);
    
    List<Song> findByGenre(String genre);
    
    @Query("SELECT s FROM Song s WHERE s.id NOT IN " +
           "(SELECT sw.song.id FROM Swipe sw WHERE sw.user.id = :userId)")
    List<Song> findUnswipedSongsForUser(@Param("userId") Long userId);
    
    @Query("SELECT s FROM Song s WHERE s.id IN " +
           "(SELECT sw.song.id FROM Swipe sw WHERE sw.user.id = :userId AND sw.liked = true)")
    List<Song> findLikedSongsByUser(@Param("userId") Long userId);
}

