package com.mytutorial.aistudyassisstance;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "quiz_attempts")
public class QuizAttempt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String username;

    @Column(nullable = false, length = 150)
    private String topic;

    private Integer score = 0;

    private Integer totalQuestions = 5;

    private Integer percentage = 0;

    @Column(length = 25)
    private String difficulty = "INTERMEDIATE";

    private LocalDateTime attemptedAt = LocalDateTime.now();

    public QuizAttempt() {}

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public Integer getScore() { return score != null ? score : 0; }
    public void setScore(Integer score) { this.score = score; }
    public Integer getTotalQuestions() { return totalQuestions != null ? totalQuestions : 5; }
    public void setTotalQuestions(Integer totalQuestions) { this.totalQuestions = totalQuestions; }
    public Integer getPercentage() { return percentage != null ? percentage : 0; }
    public void setPercentage(Integer percentage) { this.percentage = percentage; }
    public String getDifficulty() { return difficulty != null ? difficulty : "INTERMEDIATE"; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public LocalDateTime getAttemptedAt() { return attemptedAt; }
}
