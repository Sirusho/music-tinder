package am.iunetworks.musictinder.controller;

import am.iunetworks.musictinder.model.Swipe;
import am.iunetworks.musictinder.service.SwipeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/swipe")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SwipeController {
    
    private final SwipeService swipeService;
    
    @PostMapping
    public ResponseEntity<Swipe> swipe(
            @RequestParam Long userId,
            @RequestParam Long songId,
            @RequestParam Boolean liked) {
        Swipe swipe = swipeService.recordSwipe(userId, songId, liked);
        return ResponseEntity.ok(swipe);
    }
}

