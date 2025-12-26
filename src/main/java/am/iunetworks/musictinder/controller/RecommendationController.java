package am.iunetworks.musictinder.controller;

import am.iunetworks.musictinder.dto.RecommendationDTO;
import am.iunetworks.musictinder.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RecommendationController {
    
    private final RecommendationService recommendationService;
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<RecommendationDTO> getRecommendations(@PathVariable Long userId) {
        RecommendationDTO recommendations = recommendationService.getRecommendations(userId);
        return ResponseEntity.ok(recommendations);
    }
}

