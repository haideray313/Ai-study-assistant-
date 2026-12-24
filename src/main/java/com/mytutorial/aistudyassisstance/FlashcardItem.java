package com.mytutorial.aistudyassisstance;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "flashcard_items")
public class FlashcardItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String username;

    @Column(nullable = false, length = 100)
    private String deckName = "General Deck";

    @Column(length = 80)
    private String courseTag = "General";

    @Column(nullable = false, length = 1000)
    private String frontText;

    @Column(nullable = false, length = 2000)
    private String backText;

    private Integer masteryLevel = 0; // 0 to 5

    private Integer reviewCount = 0;

    private LocalDateTime lastReviewedAt;

    private LocalDateTime createdAt = LocalDateTime.now();

    public FlashcardItem() {}

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getDeckName() { return deckName != null && !deckName.isBlank() ? deckName : "General Deck"; }
    public void setDeckName(String deckName) { this.deckName = deckName; }
    public String getCourseTag() { return courseTag != null ? courseTag : "General"; }
    public void setCourseTag(String courseTag) { this.courseTag = courseTag; }
    public String getFrontText() { return frontText; }
    public void setFrontText(String frontText) { this.frontText = frontText; }
    public String getBackText() { return backText; }
    public void setBackText(String backText) { this.backText = backText; }
    public Integer getMasteryLevel() { return masteryLevel != null ? masteryLevel : 0; }
    public void setMasteryLevel(Integer masteryLevel) { this.masteryLevel = Math.max(0, Math.min(5, masteryLevel)); }
    public Integer getReviewCount() { return reviewCount != null ? reviewCount : 0; }
    public void setReviewCount(Integer reviewCount) { this.reviewCount = reviewCount; }
    public LocalDateTime getLastReviewedAt() { return lastReviewedAt; }
    public void setLastReviewedAt(LocalDateTime lastReviewedAt) { this.lastReviewedAt = lastReviewedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
