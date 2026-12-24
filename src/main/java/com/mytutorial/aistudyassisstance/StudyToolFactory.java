package com.mytutorial.aistudyassisstance;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class StudyToolFactory {

    @Autowired
    private Map<String, StudyContentStrategy> strategyMap;

    public StudyContentStrategy getStrategy(String type) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Study tool type is required.");
        }
        StudyContentStrategy strategy = strategyMap.get(type.trim().toLowerCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Invalid study tool type: " + type);
        }
        return strategy;
    }

    public List<Map<String, String>> listAvailableStrategies() {
        List<Map<String, String>> result = new ArrayList<>();
        for (Map.Entry<String, StudyContentStrategy> e : strategyMap.entrySet()) {
            Map<String, String> item = new LinkedHashMap<>();
            item.put("key", e.getKey());
            item.put("name", e.getValue().getStrategyName());
            item.put("className", e.getValue().getClass().getSimpleName());
            result.add(item);
        }
        return result;
    }
}
