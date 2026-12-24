package com.mytutorial.aistudyassisstance;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    // Enterprise Profile & Gamification fields (nullable-safe for existing SQL Server rows)
    @Column(length = 100)
    private String displayName;

    @Column(length = 120)
    private String email;

    @Column(length = 120)
    private String university;

    @Column(length = 100)
    private String major;

    @Column(length = 30)
    private String role = "STUDENT";

    @Column(length = 20)
    private String themePreference = "dark";

    private Integer dailyGoalMinutes = 60;

    private Integer streakDays = 1;

    private Integer xpPoints = 0;

    private LocalDate lastStudyDate;

    public User() {}

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.displayName = username;
    }

    public String getAvatarInitials() {
        String src = (displayName != null && !displayName.isBlank()) ? displayName : username;
        if (src == null || src.isBlank()) return "ST";
        String[] parts = src.trim().split("\\s+");
        if (parts.length >= 2) return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        return src.substring(0, Math.min(2, src.length())).toUpperCase();
    }

    public int getLevel() {
        int xp = xpPoints != null ? xpPoints : 0;
        return 1 + (xp / 200);
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getDisplayName() { return displayName != null && !displayName.isBlank() ? displayName : username; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getUniversity() { return university; }
    public void setUniversity(String university) { this.university = university; }
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }
    public String getRole() { return role != null ? role : "STUDENT"; }
    public void setRole(String role) { this.role = role; }
    public String getThemePreference() { return themePreference != null ? themePreference : "dark"; }
    public void setThemePreference(String themePreference) { this.themePreference = themePreference; }
    public Integer getDailyGoalMinutes() { return dailyGoalMinutes != null ? dailyGoalMinutes : 60; }
    public void setDailyGoalMinutes(Integer dailyGoalMinutes) { this.dailyGoalMinutes = dailyGoalMinutes; }
    public Integer getStreakDays() { return streakDays != null ? streakDays : 1; }
    public void setStreakDays(Integer streakDays) { this.streakDays = streakDays; }
    public Integer getXpPoints() { return xpPoints != null ? xpPoints : 0; }
    public void setXpPoints(Integer xpPoints) { this.xpPoints = xpPoints; }
    public LocalDate getLastStudyDate() { return lastStudyDate; }
    public void setLastStudyDate(LocalDate lastStudyDate) { this.lastStudyDate = lastStudyDate; }
}
