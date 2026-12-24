package com.mytutorial.aistudyassisstance;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "study_notes")
public class StudyNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(name = "generated_at")
    private LocalDateTime generatedAt = LocalDateTime.now();

    // Extended Enterprise metadata (nullable-safe)
    @Column(length = 40)
    private String toolType = "SUMMARY";

    @Column(length = 150)
    private String topic;

    @Column(length = 80)
    private String courseTag = "General";

    @Column(length = 25)
    private String difficulty = "INTERMEDIATE";

    private Boolean pinned = false;

    private Boolean favorite = false;

    private Integer wordCount = 0;

    private Integer estimatedMinutes = 2;

    public StudyNote() {}

    public StudyNote(String username, String title, String content) {
        this.username = username;
        this.title = title;
        this.content = content;
        recomputeStats();
    }

    public void recomputeStats() {
        if (content == null || content.isBlank()) {
            this.wordCount = 0;
            this.estimatedMinutes = 1;
            return;
        }
        int words = content.trim().split("\\s+").length;
        this.wordCount = words;
        this.estimatedMinutes = Math.max(1, (int) Math.ceil(words / 180.0));
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; recomputeStats(); }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }
    public String getToolType() { return toolType != null ? toolType : "SUMMARY"; }
    public void setToolType(String toolType) { this.toolType = toolType; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public String getCourseTag() { return courseTag != null && !courseTag.isBlank() ? courseTag : "General"; }
    public void setCourseTag(String courseTag) { this.courseTag = courseTag; }
    public String getDifficulty() { return difficulty != null ? difficulty : "INTERMEDIATE"; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public Boolean getPinned() { return Boolean.TRUE.equals(pinned); }
    public void setPinned(Boolean pinned) { this.pinned = pinned; }
    public Boolean getFavorite() { return Boolean.TRUE.equals(favorite); }
    public void setFavorite(Boolean favorite) { this.favorite = favorite; }
    public Integer getWordCount() { return wordCount != null ? wordCount : 0; }
    public void setWordCount(Integer wordCount) { this.wordCount = wordCount; }
    public Integer getEstimatedMinutes() { return estimatedMinutes != null ? estimatedMinutes : 1; }
    public void setEstimatedMinutes(Integer estimatedMinutes) { this.estimatedMinutes = estimatedMinutes; }
}
