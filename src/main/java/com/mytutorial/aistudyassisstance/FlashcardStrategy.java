package com.mytutorial.aistudyassisstance;

import org.springframework.stereotype.Component;

@Component("flashcard")
public class FlashcardStrategy implements StudyContentStrategy {
    @Override
    public String generateContent(String topic) {
        return "# AI Flashcard Deck: " + topic + "\n\n" +
                "**Card 1 — Core Definition**\n" +
                "- Front: What is " + topic + " and what core problem does it solve?\n" +
                "- Back: " + topic + " provides a structured, repeatable approach to organizing concepts, reducing complexity, and improving reliability in real-world systems.\n\n" +
                "**Card 2 — Key Advantage**\n" +
                "- Front: Name the primary benefit of applying " + topic + " properly.\n" +
                "- Back: Higher maintainability, cleaner separation of concerns, easier debugging, and faster team collaboration.\n\n" +
                "**Card 3 — Common Pitfall**\n" +
                "- Front: What mistake do students most commonly make with " + topic + "?\n" +
                "- Back: Memorizing definitions without practicing implementation or ignoring edge cases and trade-offs.\n\n" +
                "**Card 4 — Real-World Application**\n" +
                "- Front: Give one practical use case of " + topic + ".\n" +
                "- Back: Designing modular backend services, scalable software architectures, and clean automated test suites.\n\n" +
                "**Card 5 — Exam Contrast**\n" +
                "- Front: When should you avoid over-complicating a solution with " + topic + "?\n" +
                "- Back: When a simpler, well-tested direct solution meets requirements with lower cognitive and maintenance overhead.";
    }

    @Override
    public String getStrategyName() { return "Flashcard"; }
}
