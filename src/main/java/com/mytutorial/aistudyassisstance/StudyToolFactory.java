package com.mytutorial.aistudyassisstance;

import com.mytutorial.aistudyassisstance.StudyContentStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class StudyToolFactory {

    @Autowired
    private Map<String, StudyContentStrategy> strategyMap;

    public StudyContentStrategy getStrategy(String type) {
        StudyContentStrategy strategy = strategyMap.get(type.toLowerCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Invalid study tool type: " + type);
        }
        return strategy;
    }
}