package com.mytutorial.aistudyassisstance;

import com.mytutorial.aistudyassisstance.BackgroundStudyService;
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
    private BackgroundStudyService backgroundStudyService;

    @GetMapping("/home")
    public String showHomePage(HttpSession session, Model model) {
        String username = (String) session.getAttribute("loggedInUser");
        if (username == null) return "redirect:/login";

        List<StudyNote> notes = studyNoteRepository.findByUsernameOrderByGeneratedAtDesc(username);
        model.addAttribute("username", username);
        model.addAttribute("notes", notes);
        return "home";
    }

    @PostMapping("/generate")
    public String generateMaterial(@RequestParam String toolType,
                                   @RequestParam String topic,
                                   HttpSession session) {
        String username = (String) session.getAttribute("loggedInUser");
        if (username == null) return "redirect:/login";

        // Trigger asynchronous background thread processing
        backgroundStudyService.generateAndSaveMaterialAsync(username, toolType, topic);

        return "redirect:/home?success=generated";
    }
}