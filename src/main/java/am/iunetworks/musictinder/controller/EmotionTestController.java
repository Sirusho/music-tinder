package am.iunetworks.musictinder.controller;

import am.iunetworks.musictinder.dto.SongDTO;
import am.iunetworks.musictinder.model.User;
import am.iunetworks.musictinder.repository.UserRepository;
import am.iunetworks.musictinder.service.EmotionTestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class EmotionTestController {
    
    private final EmotionTestService emotionTestService;
    private final UserRepository userRepository;
    
    @GetMapping("/emotion-test")
    public String emotionTest(@RequestParam(required = false) Long userId, Model model) {
        // Default user for demo (in production, use authentication)
        if (userId == null) {
            Optional<User> defaultUser = userRepository.findByUsername("demo");
            if (defaultUser.isEmpty()) {
                User newUser = new User();
                newUser.setUsername("demo");
                newUser.setEmail("demo@example.com");
                defaultUser = Optional.of(userRepository.save(newUser));
            }
            userId = defaultUser.get().getId();
        }
        
        model.addAttribute("userId", userId);
        return "emotion-test";
    }
    
    @PostMapping("/api/emotion-test/submit")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> submitTest(
            @RequestParam Long userId,
            @RequestParam String feeling,
            @RequestParam String activity,
            @RequestParam String energy) {
        
        Map<String, String> answers = new HashMap<>();
        answers.put("feeling", feeling);
        answers.put("activity", activity);
        answers.put("energy", energy);
        
        String emotion = emotionTestService.detectEmotion(answers);
        emotionTestService.saveEmotionToUser(userId, emotion);
        
        List<SongDTO> songs = emotionTestService.getSongsByEmotion(emotion);
        List<User> similarUsers = emotionTestService.findSimilarUsers(userId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("emotion", emotion);
        response.put("songs", songs);
        response.put("similarUsers", similarUsers.stream()
                .map(user -> {
                    Map<String, Object> userInfo = new HashMap<>();
                    userInfo.put("id", user.getId());
                    userInfo.put("username", user.getUsername());
                    userInfo.put("email", user.getEmail());
                    return userInfo;
                })
                .toList());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/emotion-results")
    public String emotionResults(
            @RequestParam Long userId,
            @RequestParam String emotion,
            Model model) {
        
        List<SongDTO> songs = emotionTestService.getSongsByEmotion(emotion);
        List<User> similarUsers = emotionTestService.findSimilarUsers(userId);
        
        model.addAttribute("userId", userId);
        model.addAttribute("emotion", emotion);
        model.addAttribute("songs", songs);
        model.addAttribute("similarUsers", similarUsers);
        
        return "emotion-results";
    }
}

