package com.mytutorial.aistudyassisstance;

import org.springframework.stereotype.Component;

@Component("summary")
public class SummaryStrategy implements StudyContentStrategy {
    @Override
    public String generateContent(String topic) {
        return "=== AI Summary Report ===\n\n" +
                "Topic: " + topic + "\n" +
                "• Core Concept: " + topic + " is fundamental in modern computer science and study workflows.\n" +
                "• Key Takeaway 1: High-level architectural understanding accelerates mastery.\n" +
                "• Key Takeaway 2: Consistent application and active recall drive long-term retention.";
    }
    @Override public String getStrategyName() { return "Summary"; }
}

