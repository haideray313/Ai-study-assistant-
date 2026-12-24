package com.mytutorial.aistudyassisstance;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class StudyController {

    @Autowired
    private StudyNoteRepository studyNoteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BackgroundStudyService backgroundStudyService;

    @Autowired
    private StudyToolFactory studyToolFactory;

    @GetMapping("/home")
    public String showHomePage(HttpSession session, Model model) {
        String username = (String) session.getAttribute("loggedInUser");
        if (username == null) return "redirect:/login";

        User user = userRepository.findByUsername(username).orElseGet(() -> new User(username, ""));
        List<StudyNote> notes = studyNoteRepository.findByUsernameOrderByGeneratedAtDesc(username);

        model.addAttribute("username", username);
        model.addAttribute("user", user);
        model.addAttribute("notes", notes);
        model.addAttribute("strategies", studyToolFactory.listAvailableStrategies());
        return "home";
    }

    @PostMapping("/generate")
    public String generateMaterial(@RequestParam String toolType,
                                   @RequestParam String topic,
                                   @RequestParam(required = false, defaultValue = "General") String courseTag,
                                   @RequestParam(required = false, defaultValue = "INTERMEDIATE") String difficulty,
                                   HttpSession session) {
        String username = (String) session.getAttribute("loggedInUser");
        if (username == null) return "redirect:/login";

        backgroundStudyService.generateAndSaveMaterialAsync(username, toolType, topic, courseTag, difficulty, null);
        return "redirect:/home?success=generated";
    }
}
