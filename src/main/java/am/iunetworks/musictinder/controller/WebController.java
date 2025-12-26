package am.iunetworks.musictinder.controller;

import am.iunetworks.musictinder.model.User;
import am.iunetworks.musictinder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class WebController {
    
    private final UserRepository userRepository;
    
    @GetMapping("/")
    public String index() {
        return "index";
    }
    
    @GetMapping("/swipe")
    public String swipe(@RequestParam(required = false) Long userId, Model model) {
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
        return "swipe";
    }
    
    @GetMapping("/recommendations")
    public String recommendations(@RequestParam(required = false) Long userId, Model model) {
        if (userId == null) {
            Optional<User> defaultUser = userRepository.findByUsername("demo");
            if (defaultUser.isPresent()) {
                userId = defaultUser.get().getId();
            }
        }
        
        model.addAttribute("userId", userId);
        return "recommendations";
    }
}

