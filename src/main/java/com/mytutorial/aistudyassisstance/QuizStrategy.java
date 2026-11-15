package com.mytutorial.aistudyassisstance;

import org.springframework.stereotype.Component;

@Component("quiz")
public class QuizStrategy implements StudyContentStrategy {

    @Override
    public String generateContent(String topic) {
        return "=== AI Interactive Practice Quiz ===\n\n" +
                "Topic: " + topic + "\n\n" +
                "Q1: What is the primary purpose and benefit of " + topic + "?\n" +
                "A) System Optimization & Maintainability\n" +
                "B) Hardcoding logic\n" +
                "C) Removing dependency injection\nD) None of the above\n" +
                "Correct Answer: A\n\n" +
                "Q2: Which architectural approach is best practice when implementing " + topic + "?\n" +
                "A) Tight coupling\n" +
                "B) Separation of concerns & modular design\n" +
                "C) Global mutable state\nD) Monolithic script files\n" +
                "Correct Answer: B";
    }

    @Override
    public String getStrategyName() {
        return "Quiz";
    }
}