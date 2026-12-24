package com.mytutorial.aistudyassisstance;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "course_resources")
public class CourseResource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String username;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(nullable = false, length = 1000)
    private String url;

    @Column(length = 80)
    private String courseTag = "General";

    @Column(length = 30)
    private String category = "ARTICLE"; // VIDEO, ARTICLE, BOOK, DOC, TOOL

    @Column(length = 500)
    private String notes;

    private LocalDateTime addedAt = LocalDateTime.now();

    public CourseResource() {}

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getCourseTag() { return courseTag != null ? courseTag : "General"; }
    public void setCourseTag(String courseTag) { this.courseTag = courseTag; }
    public String getCategory() { return category != null ? category : "ARTICLE"; }
    public void setCategory(String category) { this.category = category; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getAddedAt() { return addedAt; }
}
