package am.iunetworks.musictinder.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "swipes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Swipe {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne
    @JoinColumn(name = "song_id", nullable = false)
    private Song song;
    
    @Column(nullable = false)
    private Boolean liked; // true = like, false = dislike
    
    private LocalDateTime swipedAt;
    
    @PrePersist
    protected void onCreate() {
        swipedAt = LocalDateTime.now();
    }
}

