package com.mytutorial.aistudyassisstance;

import org.springframework.stereotype.Component;

@Component("conceptmap")
public class ConceptMapStrategy implements StudyContentStrategy {
    @Override
    public String generateContent(String topic) {
        return "# Concept Map & Hierarchy: " + topic + "\n\n" +
                "## Root Topic: " + topic + "\n" +
                "├── **1. Prerequisites**\n" +
                "│   ├── Foundational terminology & notation\n" +
                "│   └── Problem context & motivation\n" +
                "├── **2. Core Pillars**\n" +
                "│   ├── Primary architecture / theory\n" +
                "│   ├── Key components & interactions\n" +
                "│   └── Inputs, transformations & outputs\n" +
                "├── **3. Trade-Offs & Constraints**\n" +
                "│   ├── Strengths & ideal use cases\n" +
                "│   ├── Performance / complexity limits\n" +
                "│   └── Common anti-patterns to avoid\n" +
                "└── **4. Practical Mastery**\n" +
                "    ├── Lab / real-world implementation\n" +
                "    ├── Testing & verification strategy\n" +
                "    └── Viva / interview talking points\n\n" +
                "**Connection Tip:** Whenever studying " + topic + ", link each pillar above to one concrete example from your coursework.";
    }

    @Override
    public String getStrategyName() { return "Concept Map"; }
}
