package am.iunetworks.musictinder.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SongDTO {
    private Long id;
    private String deezerId;
    private String title;
    private String artist;
    private String album;
    private String genre;
    private Integer duration;
    private String previewUrl;
    private String coverUrl;
    private String deezerUrl;
    private Double matchPercentage; // AI-calculated match score
}

