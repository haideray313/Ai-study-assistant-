package com.mytutorial.aistudyassisstance;

import org.springframework.stereotype.Component;

@Component("flashcard")
public class FlashcardStrategy implements StudyContentStrategy {

    @Override
    public String generateContent(String topic) {
        return "=== AI Flashcard Deck ===\n\n" +
                "Topic: " + topic + "\n\n" +
                "Card 1:\n" +
                "• Front: What is " + topic + "?\n" +
                "• Back: A fundamental programming and software engineering concept focusing on robust design.\n\n" +
                "Card 2:\n" +
                "• Front: Why is " + topic + " critical in production?\n" +
                "• Back: It ensures scalability, clean separation of responsibilities, and easier unit testing.";
    }

    @Override
    public String getStrategyName() {
        return "Flashcard";
    }
}