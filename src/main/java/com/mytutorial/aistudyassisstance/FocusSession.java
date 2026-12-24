package com.mytutorial.aistudyassisstance;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "focus_sessions")
public class FocusSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String username;

    @Column(length = 120)
    private String subject = "General Study";

    private Integer durationMinutes = 25;

    @Column(length = 30)
    private String mode = "POMODORO";

    private LocalDateTime completedAt = LocalDateTime.now();

    public FocusSession() {}

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getSubject() { return subject != null && !subject.isBlank() ? subject : "General Study"; }
    public void setSubject(String subject) { this.subject = subject; }
    public Integer getDurationMinutes() { return durationMinutes != null ? durationMinutes : 25; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
    public String getMode() { return mode != null ? mode : "POMODORO"; }
    public void setMode(String mode) { this.mode = mode; }
    public LocalDateTime getCompletedAt() { return completedAt; }
}
