package com.mytutorial.aistudyassisstance;

import org.springframework.stereotype.Component;

@Component("cheatsheet")
public class CheatSheetStrategy implements StudyContentStrategy {
    @Override
    public String generateContent(String topic) {
        return "# Exam Cheat Sheet: " + topic + "\n\n" +
                "**One-Line Definition:**\n" +
                topic + " structures complex ideas into predictable, reusable, and testable building blocks.\n\n" +
                "**Must-Know Formulas / Rules:**\n" +
                "1. Always identify the core goal before choosing an implementation.\n" +
                "2. Separate concerns (Data → Logic → Presentation).\n" +
                "3. Measure trade-offs instead of blindly memorizing rules.\n\n" +
                "**Quick Comparison Checklist:**\n" +
                "- **Use when:** Clarity, reusability, and scalability matter.\n" +
                "- **Avoid when:** Over-engineering adds more friction than value.\n" +
                "- **Verify via:** Unit tests, edge-case checks, and peer review.\n\n" +
                "**Memory Hook:** *Define → Structure → Practice → Test → Refine.*";
    }

    @Override
    public String getStrategyName() { return "Cheat Sheet"; }
}
