package com.mytutorial.aistudyassisstance;

public interface StudyContentStrategy {
    String generateContent(String topic);
    String getStrategyName();
}