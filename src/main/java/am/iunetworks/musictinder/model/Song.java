package am.iunetworks.musictinder.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "songs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Song {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String deezerId; // Deezer API song ID
    
    private String title;
    private String artist;
    private String album;
    private String genre;
    private Integer duration; // in seconds
    private String previewUrl; // 30-second preview
    private String coverUrl; // Album cover image
    private String deezerUrl; // Link to Deezer
    
    private LocalDateTime createdAt;
    
    @OneToMany(mappedBy = "song", cascade = CascadeType.ALL)
    private List<Swipe> swipes = new ArrayList<>();
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

