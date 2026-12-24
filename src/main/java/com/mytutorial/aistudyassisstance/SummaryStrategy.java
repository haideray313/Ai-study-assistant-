package com.mytutorial.aistudyassisstance;

import org.springframework.stereotype.Component;

@Component("summary")
public class SummaryStrategy implements StudyContentStrategy {
    @Override
    public String generateContent(String topic) {
        return generateContent(topic, "INTERMEDIATE", null);
    }

    public String generateContent(String topic, String difficulty, String context) {
        String level = (difficulty != null && !difficulty.isBlank()) ? difficulty.toUpperCase() : "INTERMEDIATE";
        StringBuilder sb = new StringBuilder();
        sb.append("# Executive Study Summary: ").append(topic).append("\n");
        sb.append("**Level:** ").append(level).append("  |  **Strategy:** SummaryStrategy\n\n");
        sb.append("## 1. Core Concept Overview\n");
        sb.append(topic).append(" is a foundational pillar for mastering structured problem solving and real-world engineering workflows. ");
        sb.append("At the **").append(level.toLowerCase()).append("** level, focus on understanding *why* it exists, what trade-offs it solves, and where it fits into larger architectures.\n\n");
        sb.append("## 2. Key Principles & Takeaways\n");
        sb.append("- **Modularity & Clarity:** Break ").append(topic).append(" down into clear inputs, responsibilities, and outputs.\n");
        sb.append("- **Design Trade-offs:** Evaluate performance, maintainability, complexity, and scalability before applying it.\n");
        sb.append("- **Active Recall:** Summarize ").append(topic).append(" in 3 sentences without looking at your notes, then verify gaps.\n");
        sb.append("- **Real-World Pattern:** Connect theory directly to a project module, case study, or lab task.\n\n");
        if (context != null && !context.isBlank()) {
            sb.append("## 3. Highlights from Your Lecture Notes\n");
            String trimmed = context.length() > 500 ? context.substring(0, 500) + "..." : context;
            sb.append("> ").append(trimmed.replace("\n", "\n> ")).append("\n\n");
        }
        sb.append("## 4. Exam Revision Checklist\n");
        sb.append("- [ ] Define ").append(topic).append(" in your own words\n");
        sb.append("- [ ] List 2 advantages and 2 limitations\n");
        sb.append("- [ ] Sketch one practical example or diagram\n");
        return sb.toString();
    }

    @Override
    public String getStrategyName() { return "Summary"; }
}
