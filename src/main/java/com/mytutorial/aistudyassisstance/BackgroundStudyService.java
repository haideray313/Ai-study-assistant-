package com.mytutorial.aistudyassisstance;

import com.mytutorial.aistudyassisstance.StudyNote;
import com.mytutorial.aistudyassisstance.StudyNoteRepository;
import com.mytutorial.aistudyassisstance.StudyToolFactory;
import com.mytutorial.aistudyassisstance.StudyContentStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class BackgroundStudyService {

    @Autowired
    private StudyToolFactory studyToolFactory;

    @Autowired
    private StudyNoteRepository studyNoteRepository;

    @Async("aiTaskExecutor")
    public CompletableFuture<StudyNote> generateAndSaveMaterialAsync(String username, String toolType, String topic) {
        try {
            // Simulate AI processing delay
            Thread.sleep(1200);

            StudyContentStrategy strategy = studyToolFactory.getStrategy(toolType);
            String generatedText = strategy.generateContent(topic);

            StudyNote note = new StudyNote(username, "[" + strategy.getStrategyName() + "] " + topic, generatedText);
            StudyNote savedNote = studyNoteRepository.save(note);

            return CompletableFuture.completedFuture(savedNote);
        } catch (Exception e) {
            throw new RuntimeException("Async generation failed: " + e.getMessage());
        }
    }
}