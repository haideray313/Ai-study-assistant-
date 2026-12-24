package com.mytutorial.aistudyassisstance;

import org.springframework.stereotype.Component;

@Component("quiz")
public class QuizStrategy implements StudyContentStrategy {
    @Override
    public String generateContent(String topic) {
        return "# Practice Quiz: " + topic + "\n\n" +
                "**Q1.** What is the primary objective when applying **" + topic + "** in software/academic projects?\n" +
                "- A) Maximizing unnecessary complexity\n" +
                "- B) Improving structure, maintainability, and clarity\n" +
                "- C) Hardcoding values everywhere\n" +
                "- D) Removing all validation checks\n" +
                "*Answer: B — Clear structure reduces errors and speeds up iteration.*\n\n" +
                "**Q2.** Which study technique delivers the highest long-term retention for **" + topic + "**?\n" +
                "- A) Passive re-reading once\n" +
                "- B) Highlighting every sentence\n" +
                "- C) Active recall + spaced repetition + hands-on practice\n" +
                "- D) Cramming 10 minutes before the exam\n" +
                "*Answer: C — Testing yourself forces memory retrieval and strengthens neural pathways.*\n\n" +
                "**Q3.** Which engineering principle pairs best with **" + topic + "**?\n" +
                "- A) Tight coupling across every file\n" +
                "- B) Separation of concerns & modular design\n" +
                "- C) Single giant monolithic function\n" +
                "- D) Global mutable state everywhere\n" +
                "*Answer: B — Modularity allows independent testing and upgrades.*\n\n" +
                "**Q4.** How do you verify true mastery of **" + topic + "**?\n" +
                "- A) Copying code without reading it\n" +
                "- B) Explaining it simply and building a working example from scratch\n" +
                "- C) Skipping edge-case testing\n" +
                "- D) Avoiding documentation\n" +
                "*Answer: B — The Feynman technique reveals real gaps quickly.*";
    }

    @Override
    public String getStrategyName() { return "Quiz"; }
}
