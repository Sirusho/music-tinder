package am.iunetworks.musictinder.repository;

import am.iunetworks.musictinder.model.Swipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SwipeRepository extends JpaRepository<Swipe, Long> {
    Optional<Swipe> findByUserIdAndSongId(Long userId, Long songId);
    
    @Query("SELECT s FROM Swipe s WHERE s.user.id = :userId AND s.liked = true")
    List<Swipe> findLikedSwipesByUser(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(s) FROM Swipe s WHERE s.user.id = :userId")
    Long countSwipesByUser(@Param("userId") Long userId);
}

