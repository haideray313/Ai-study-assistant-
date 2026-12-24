package com.mytutorial.aistudyassisstance;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.concurrent.CompletableFuture;

@Service
public class BackgroundStudyService {

    @Autowired
    private StudyToolFactory studyToolFactory;

    @Autowired
    private StudyNoteRepository studyNoteRepository;

    @Autowired
    private UserRepository userRepository;

    @Async("aiTaskExecutor")
    public CompletableFuture<StudyNote> generateAndSaveMaterialAsync(String username, String toolType, String topic) {
        return generateAndSaveMaterialAsync(username, toolType, topic, "General", "INTERMEDIATE", null);
    }

    @Async("aiTaskExecutor")
    public CompletableFuture<StudyNote> generateAndSaveMaterialAsync(String username,
                                                                     String toolType,
                                                                     String topic,
                                                                     String courseTag,
                                                                     String difficulty,
                                                                     String customContext) {
        try {
            StudyNote note = buildAndSave(username, toolType, topic, courseTag, difficulty, customContext);
            return CompletableFuture.completedFuture(note);
        } catch (Exception e) {
            throw new RuntimeException("Async generation failed: " + e.getMessage());
        }
    }

    public StudyNote buildAndSave(String username,
                                  String toolType,
                                  String topic,
                                  String courseTag,
                                  String difficulty,
                                  String customContext) {
        StudyContentStrategy strategy = studyToolFactory.getStrategy(toolType);
        String generatedText;
        if (strategy instanceof SummaryStrategy summaryStrategy) {
            generatedText = summaryStrategy.generateContent(topic, difficulty, customContext);
        } else {
            generatedText = strategy.generateContent(topic);
            if (customContext != null && !customContext.isBlank()) {
                generatedText += "\n\n---\n**Referenced Lecture Notes:**\n> "
                        + (customContext.length() > 400 ? customContext.substring(0, 400) + "..." : customContext)
                        .replace("\n", "\n> ");
            }
        }

        StudyNote note = new StudyNote(username, "[" + strategy.getStrategyName() + "] " + topic.trim(), generatedText);
        note.setToolType(toolType.trim().toUpperCase());
        note.setTopic(topic.trim());
        note.setCourseTag(courseTag != null && !courseTag.isBlank() ? courseTag.trim() : "General");
        note.setDifficulty(difficulty != null && !difficulty.isBlank() ? difficulty.trim().toUpperCase() : "INTERMEDIATE");
        note.recomputeStats();

        StudyNote saved = studyNoteRepository.save(note);
        awardXp(username, 25);
        return saved;
    }

    public void awardXp(String username, int points) {
        userRepository.findByUsername(username).ifPresent(u -> {
            u.setXpPoints(u.getXpPoints() + points);
            LocalDate today = LocalDate.now();
            if (u.getLastStudyDate() == null) {
                u.setStreakDays(1);
            } else if (u.getLastStudyDate().equals(today.minusDays(1))) {
                u.setStreakDays(u.getStreakDays() + 1);
            } else if (!u.getLastStudyDate().equals(today)) {
                u.setStreakDays(1);
            }
            u.setLastStudyDate(today);
            userRepository.save(u);
        });
    }
}
