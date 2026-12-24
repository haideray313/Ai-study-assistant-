package com.mytutorial.aistudyassisstance;

import org.springframework.stereotype.Component;

@Component("studyplan")
public class StudyPlanStrategy implements StudyContentStrategy {
    @Override
    public String generateContent(String topic) {
        return "# 7-Day Mastery Roadmap: " + topic + "\n\n" +
                "**Day 1 — Foundations (45 min)**\n" +
                "- Read introductory overview and define core vocabulary for " + topic + ".\n" +
                "- Write a 5-bullet summary in your own words.\n\n" +
                "**Day 2 — Core Mechanisms (60 min)**\n" +
                "- Study the architecture, rules, and primary workflows behind " + topic + ".\n" +
                "- Create a simple block diagram or concept outline.\n\n" +
                "**Day 3 — Guided Practice (60 min)**\n" +
                "- Follow 2–3 worked examples step by step.\n" +
                "- Note every decision point and why a specific choice was made.\n\n" +
                "**Day 4 — Active Recall Drill (45 min)**\n" +
                "- Review your Flashcard deck for " + topic + ".\n" +
                "- Flag weak cards and re-explain them out loud.\n\n" +
                "**Day 5 — Mini Project / Lab Application (90 min)**\n" +
                "- Build a small real-world exercise applying " + topic + ".\n" +
                "- Document 1 bug/mistake you hit and how you fixed it.\n\n" +
                "**Day 6 — Timed Mock Assessment (45 min)**\n" +
                "- Complete the Quiz Simulator without notes.\n" +
                "- Review wrong answers and revisit weak subtopics.\n\n" +
                "**Day 7 — Final Synthesis & Review (30 min)**\n" +
                "- Condense everything into a 1-page Cheat Sheet.\n" +
                "- Rest well before exam or presentation day!";
    }

    @Override
    public String getStrategyName() { return "Study Plan"; }
}
