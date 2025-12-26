package am.iunetworks.musictinder.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationDTO {
    private List<SongDTO> recommendedSongs;
    private String reason; // AI-generated explanation
    private String mood; // Detected mood
}

