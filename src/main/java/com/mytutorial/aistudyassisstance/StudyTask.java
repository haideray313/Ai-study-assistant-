package com.mytutorial.aistudyassisstance;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "study_tasks")
public class StudyTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String username;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(length = 800)
    private String description;

    @Column(length = 80)
    private String courseTag = "General";

    @Column(length = 20)
    private String priority = "MEDIUM"; // LOW, MEDIUM, HIGH

    @Column(length = 20)
    private String status = "TODO"; // TODO, IN_PROGRESS, DONE

    private LocalDate dueDate;

    private Integer estimatedMinutes = 30;

    private LocalDateTime createdAt = LocalDateTime.now();

    public StudyTask() {}

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCourseTag() { return courseTag != null && !courseTag.isBlank() ? courseTag : "General"; }
    public void setCourseTag(String courseTag) { this.courseTag = courseTag; }
    public String getPriority() { return priority != null ? priority : "MEDIUM"; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getStatus() { return status != null ? status : "TODO"; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public Integer getEstimatedMinutes() { return estimatedMinutes != null ? estimatedMinutes : 30; }
    public void setEstimatedMinutes(Integer estimatedMinutes) { this.estimatedMinutes = estimatedMinutes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
