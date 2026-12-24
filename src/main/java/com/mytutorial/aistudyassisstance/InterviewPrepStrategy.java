package com.mytutorial.aistudyassisstance;

import org.springframework.stereotype.Component;

@Component("interview")
public class InterviewPrepStrategy implements StudyContentStrategy {
    @Override
    public String generateContent(String topic) {
        return "# Viva & Interview Prep: " + topic + "\n\n" +
                "**Q1: Explain " + topic + " as if I'm a beginner.**\n" +
                "- *Model Answer:* Start with the real-world problem it solves, give a relatable analogy, then summarize the core mechanism in two sentences without jargon.\n\n" +
                "**Q2: How did you apply " + topic + " in your own project?**\n" +
                "- *Model Answer:* Name the exact class/module, explain why you chose this approach over an alternative, and mention one measurable improvement (cleaner code, faster response, or easier testing).\n\n" +
                "**Q3: What is the biggest limitation or risk of " + topic + "?**\n" +
                "- *Model Answer:* Highlight a realistic trade-off (such as added boilerplate, memory overhead, or setup complexity) and explain how you mitigate it.\n\n" +
                "**Q4: Follow-up probe — How would you scale this for 100x more users?**\n" +
                "- *Model Answer:* Discuss caching, async/non-blocking processing, stateless design, database indexing, and clean observability.";
    }

    @Override
    public String getStrategyName() { return "Interview Prep"; }
}
