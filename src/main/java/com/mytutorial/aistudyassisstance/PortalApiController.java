package com.mytutorial.aistudyassisstance;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class PortalApiController {

    private final Instant startedAt = Instant.now();

    @Autowired private UserRepository userRepository;
    @Autowired private StudyNoteRepository noteRepository;
    @Autowired private StudyTaskRepository taskRepository;
    @Autowired private FlashcardItemRepository flashcardRepository;
    @Autowired private FocusSessionRepository focusRepository;
    @Autowired private QuizAttemptRepository quizRepository;
    @Autowired private CourseResourceRepository resourceRepository;
    @Autowired private BackgroundStudyService backgroundStudyService;
    @Autowired private StudyToolFactory studyToolFactory;

    private String currentUsername(HttpSession session) {
        return (String) session.getAttribute("loggedInUser");
    }

    // =========================================================================
    // 1. AI NOTES & STRATEGY GENERATOR
    // =========================================================================

    @GetMapping("/notes")
    public ResponseEntity<?> listNotes(@RequestParam(required = false) String q,
                                       @RequestParam(required = false) String type,
                                       @RequestParam(required = false) Boolean favOnly,
                                       HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        List<StudyNote> all = noteRepository.findByUsernameOrderByGeneratedAtDesc(u);
        List<StudyNote> filtered = all.stream()
                .filter(n -> q == null || q.isBlank()
                        || n.getTitle().toLowerCase().contains(q.toLowerCase())
                        || n.getContent().toLowerCase().contains(q.toLowerCase())
                        || n.getCourseTag().toLowerCase().contains(q.toLowerCase()))
                .filter(n -> type == null || type.isBlank() || "ALL".equalsIgnoreCase(type)
                        || n.getToolType().equalsIgnoreCase(type))
                .filter(n -> !Boolean.TRUE.equals(favOnly) || Boolean.TRUE.equals(n.getFavorite()))
                .sorted(Comparator.comparing(StudyNote::getPinned).reversed()
                        .thenComparing(StudyNote::getGeneratedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
        return ResponseEntity.ok(filtered);
    }

    @PostMapping("/notes/generate")
    public ResponseEntity<?> generateNote(@RequestBody Map<String, String> body, HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        String toolType = body.getOrDefault("toolType", "summary");
        String topic = body.getOrDefault("topic", "").trim();
        if (topic.isBlank()) return ResponseEntity.badRequest().body(Map.of("error", "Please enter a study topic."));

        String courseTag = body.getOrDefault("courseTag", "General");
        String difficulty = body.getOrDefault("difficulty", "INTERMEDIATE");
        String context = body.getOrDefault("context", "");

        try {
            StudyNote saved = backgroundStudyService.buildAndSave(u, toolType, topic, courseTag, difficulty, context);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/notes/manual")
    public ResponseEntity<?> createManualNote(@RequestBody Map<String, String> body, HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        String title = body.getOrDefault("title", "").trim();
        String content = body.getOrDefault("content", "").trim();
        if (title.isBlank() || content.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Title and content are required."));
        }
        StudyNote note = new StudyNote(u, title, content);
        note.setToolType("MANUAL");
        note.setTopic(title);
        note.setCourseTag(body.getOrDefault("courseTag", "General"));
        note.setDifficulty(body.getOrDefault("difficulty", "INTERMEDIATE"));
        note.recomputeStats();
        StudyNote saved = noteRepository.save(note);
        backgroundStudyService.awardXp(u, 15);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/notes/{id}")
    public ResponseEntity<?> updateNote(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        Optional<StudyNote> opt = noteRepository.findByIdAndUsername(id, u);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        StudyNote n = opt.get();
        if (body.containsKey("title")) n.setTitle(String.valueOf(body.get("title")));
        if (body.containsKey("content")) n.setContent(String.valueOf(body.get("content")));
        if (body.containsKey("courseTag")) n.setCourseTag(String.valueOf(body.get("courseTag")));
        if (body.containsKey("pinned")) n.setPinned(Boolean.TRUE.equals(body.get("pinned")));
        if (body.containsKey("favorite")) n.setFavorite(Boolean.TRUE.equals(body.get("favorite")));
        return ResponseEntity.ok(noteRepository.save(n));
    }

    @DeleteMapping("/notes/{id}")
    public ResponseEntity<?> deleteNote(@PathVariable Long id, HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        Optional<StudyNote> opt = noteRepository.findByIdAndUsername(id, u);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        noteRepository.delete(opt.get());
        return ResponseEntity.ok(Map.of("deleted", true));
    }

    @GetMapping("/notes/export")
    public ResponseEntity<byte[]> exportNotes(HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        List<StudyNote> notes = noteRepository.findByUsernameOrderByGeneratedAtDesc(u);
        StringBuilder sb = new StringBuilder("# ScholarAI Study Pack — ").append(u).append("\n\n");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (StudyNote n : notes) {
            sb.append("## ").append(n.getTitle()).append("\n")
              .append("*Course: ").append(n.getCourseTag()).append(" | Type: ").append(n.getToolType())
              .append(" | Level: ").append(n.getDifficulty())
              .append(" | Saved: ").append(n.getGeneratedAt() != null ? n.getGeneratedAt().format(fmt) : "")
              .append("*\n\n")
              .append(n.getContent()).append("\n\n");
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(ContentDisposition.attachment().filename("ScholarAI_StudyPack.md").build());
        headers.setContentType(MediaType.parseMediaType("text/markdown; charset=UTF-8"));
        return new ResponseEntity<>(sb.toString().getBytes(StandardCharsets.UTF_8), headers, HttpStatus.OK);
    }

    // =========================================================================
    // 2. STUDY PLANNER & KANBAN TASKS
    // =========================================================================

    @GetMapping("/tasks")
    public ResponseEntity<?> listTasks(HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return ResponseEntity.ok(taskRepository.findByUsernameOrderByCreatedAtDesc(u));
    }

    @PostMapping("/tasks")
    public ResponseEntity<?> createTask(@RequestBody Map<String, Object> body, HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        String title = String.valueOf(body.getOrDefault("title", "")).trim();
        if (title.isBlank()) return ResponseEntity.badRequest().body(Map.of("error", "Task title is required."));

        StudyTask task = new StudyTask();
        task.setUsername(u);
        task.setTitle(title);
        task.setDescription(body.get("description") != null ? String.valueOf(body.get("description")) : "");
        task.setCourseTag(body.get("courseTag") != null ? String.valueOf(body.get("courseTag")) : "General");
        task.setPriority(String.valueOf(body.getOrDefault("priority", "MEDIUM")).toUpperCase());
        task.setStatus(String.valueOf(body.getOrDefault("status", "TODO")).toUpperCase());
        if (body.get("dueDate") != null && !String.valueOf(body.get("dueDate")).isBlank()) {
            task.setDueDate(LocalDate.parse(String.valueOf(body.get("dueDate"))));
        }
        if (body.get("estimatedMinutes") != null) {
            try { task.setEstimatedMinutes(Integer.parseInt(String.valueOf(body.get("estimatedMinutes")))); } catch (Exception ignored) {}
        }
        return ResponseEntity.ok(taskRepository.save(task));
    }

    @PutMapping("/tasks/{id}")
    public ResponseEntity<?> updateTask(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        Optional<StudyTask> opt = taskRepository.findByIdAndUsername(id, u);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        StudyTask t = opt.get();
        String prevStatus = t.getStatus();
        if (body.containsKey("status")) t.setStatus(String.valueOf(body.get("status")).toUpperCase());
        if (body.containsKey("title")) t.setTitle(String.valueOf(body.get("title")));
        if (body.containsKey("priority")) t.setPriority(String.valueOf(body.get("priority")).toUpperCase());
        if (body.containsKey("courseTag")) t.setCourseTag(String.valueOf(body.get("courseTag")));

        StudyTask saved = taskRepository.save(t);
        if (!"DONE".equals(prevStatus) && "DONE".equals(saved.getStatus())) {
            backgroundStudyService.awardXp(u, 20);
        }
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable Long id, HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        Optional<StudyTask> opt = taskRepository.findByIdAndUsername(id, u);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        taskRepository.delete(opt.get());
        return ResponseEntity.ok(Map.of("deleted", true));
    }

    // =========================================================================
    // 3. INTERACTIVE FLASHCARDS (SPACED REPETITION)
    // =========================================================================

    @GetMapping("/flashcards")
    public ResponseEntity<?> listFlashcards(HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return ResponseEntity.ok(flashcardRepository.findByUsernameOrderByCreatedAtDesc(u));
    }

    @PostMapping("/flashcards")
    public ResponseEntity<?> createFlashcard(@RequestBody Map<String, String> body, HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        String front = body.getOrDefault("frontText", "").trim();
        String back = body.getOrDefault("backText", "").trim();
        if (front.isBlank() || back.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Front and back text are required."));
        }
        FlashcardItem card = new FlashcardItem();
        card.setUsername(u);
        card.setDeckName(body.getOrDefault("deckName", "General Deck"));
        card.setCourseTag(body.getOrDefault("courseTag", "General"));
        card.setFrontText(front);
        card.setBackText(back);
        return ResponseEntity.ok(flashcardRepository.save(card));
    }

    @PostMapping("/flashcards/{id}/review")
    public ResponseEntity<?> reviewFlashcard(@PathVariable Long id, @RequestBody Map<String, String> body, HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        Optional<FlashcardItem> opt = flashcardRepository.findByIdAndUsername(id, u);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        FlashcardItem card = opt.get();
        String rating = body.getOrDefault("rating", "GOOD").toUpperCase();
        int lvl = card.getMasteryLevel();
        if ("AGAIN".equals(rating)) lvl = Math.max(0, lvl - 1);
        else if ("GOOD".equals(rating)) lvl = Math.min(5, lvl + 1);
        else if ("MASTERED".equals(rating)) lvl = 5;

        card.setMasteryLevel(lvl);
        card.setReviewCount(card.getReviewCount() + 1);
        card.setLastReviewedAt(LocalDateTime.now());
        flashcardRepository.save(card);
        backgroundStudyService.awardXp(u, 5);
        return ResponseEntity.ok(card);
    }

    @DeleteMapping("/flashcards/{id}")
    public ResponseEntity<?> deleteFlashcard(@PathVariable Long id, HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        Optional<FlashcardItem> opt = flashcardRepository.findByIdAndUsername(id, u);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        flashcardRepository.delete(opt.get());
        return ResponseEntity.ok(Map.of("deleted", true));
    }

    // =========================================================================
    // 4. FOCUS SESSIONS & QUIZ ATTEMPTS
    // =========================================================================

    @GetMapping("/focus")
    public ResponseEntity<?> listFocus(HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return ResponseEntity.ok(focusRepository.findByUsernameOrderByCompletedAtDesc(u));
    }

    @PostMapping("/focus")
    public ResponseEntity<?> logFocus(@RequestBody Map<String, Object> body, HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        FocusSession fs = new FocusSession();
        fs.setUsername(u);
        fs.setSubject(String.valueOf(body.getOrDefault("subject", "Deep Study")));
        fs.setMode(String.valueOf(body.getOrDefault("mode", "POMODORO")).toUpperCase());
        int mins = 25;
        try { mins = Integer.parseInt(String.valueOf(body.getOrDefault("durationMinutes", 25))); } catch (Exception ignored) {}
        fs.setDurationMinutes(Math.max(1, mins));
        FocusSession saved = focusRepository.save(fs);
        backgroundStudyService.awardXp(u, mins);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/quizzes")
    public ResponseEntity<?> listQuizzes(HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return ResponseEntity.ok(quizRepository.findByUsernameOrderByAttemptedAtDesc(u));
    }

    @PostMapping("/quizzes")
    public ResponseEntity<?> logQuiz(@RequestBody Map<String, Object> body, HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        QuizAttempt qa = new QuizAttempt();
        qa.setUsername(u);
        qa.setTopic(String.valueOf(body.getOrDefault("topic", "General CS")));
        qa.setDifficulty(String.valueOf(body.getOrDefault("difficulty", "INTERMEDIATE")));
        int score = Integer.parseInt(String.valueOf(body.getOrDefault("score", 0)));
        int total = Math.max(1, Integer.parseInt(String.valueOf(body.getOrDefault("totalQuestions", 5))));
        qa.setScore(score);
        qa.setTotalQuestions(total);
        qa.setPercentage((int) Math.round((score * 100.0) / total));
        QuizAttempt saved = quizRepository.save(qa);
        backgroundStudyService.awardXp(u, 15 + score * 5);
        return ResponseEntity.ok(saved);
    }

    // =========================================================================
    // 5. COURSE RESOURCE LIBRARY
    // =========================================================================

    @GetMapping("/resources")
    public ResponseEntity<?> listResources(HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return ResponseEntity.ok(resourceRepository.findByUsernameOrderByAddedAtDesc(u));
    }

    @PostMapping("/resources")
    public ResponseEntity<?> createResource(@RequestBody Map<String, String> body, HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        String title = body.getOrDefault("title", "").trim();
        String url = body.getOrDefault("url", "").trim();
        if (title.isBlank() || url.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Title and URL are required."));
        }
        CourseResource r = new CourseResource();
        r.setUsername(u);
        r.setTitle(title);
        r.setUrl(url);
        r.setCourseTag(body.getOrDefault("courseTag", "General"));
        r.setCategory(body.getOrDefault("category", "ARTICLE").toUpperCase());
        r.setNotes(body.getOrDefault("notes", ""));
        return ResponseEntity.ok(resourceRepository.save(r));
    }

    @DeleteMapping("/resources/{id}")
    public ResponseEntity<?> deleteResource(@PathVariable Long id, HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        Optional<CourseResource> opt = resourceRepository.findByIdAndUsername(id, u);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        resourceRepository.delete(opt.get());
        return ResponseEntity.ok(Map.of("deleted", true));
    }

    // =========================================================================
    // 6. ANALYTICS, PROFILE & SYSTEM DIAGNOSTICS
    // =========================================================================

    @GetMapping("/analytics")
    public ResponseEntity<?> getAnalytics(HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        User user = userRepository.findByUsername(u).orElseGet(() -> new User(u, ""));
        List<StudyNote> notes = noteRepository.findByUsernameOrderByGeneratedAtDesc(u);
        List<StudyTask> tasks = taskRepository.findByUsernameOrderByCreatedAtDesc(u);
        List<FlashcardItem> cards = flashcardRepository.findByUsernameOrderByCreatedAtDesc(u);
        List<FocusSession> focus = focusRepository.findByUsernameOrderByCompletedAtDesc(u);
        List<QuizAttempt> quizzes = quizRepository.findByUsernameOrderByAttemptedAtDesc(u);

        int totalFocusMins = focus.stream().mapToInt(FocusSession::getDurationMinutes).sum();
        long doneTasks = tasks.stream().filter(t -> "DONE".equals(t.getStatus())).count();
        long masteredCards = cards.stream().filter(c -> c.getMasteryLevel() >= 4).count();
        double avgQuiz = quizzes.isEmpty() ? 0 : quizzes.stream().mapToInt(QuizAttempt::getPercentage).average().orElse(0);

        Map<String, Long> byStrategy = notes.stream()
                .collect(Collectors.groupingBy(StudyNote::getToolType, LinkedHashMap::new, Collectors.counting()));

        Map<String, Integer> weeklyFocus = new LinkedHashMap<>();
        DateTimeFormatter df = DateTimeFormatter.ofPattern("MMM dd");
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            int mins = focus.stream()
                    .filter(f -> f.getCompletedAt() != null && f.getCompletedAt().toLocalDate().equals(d))
                    .mapToInt(FocusSession::getDurationMinutes).sum();
            weeklyFocus.put(d.format(df), mins);
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("totalNotes", notes.size());
        out.put("totalTasks", tasks.size());
        out.put("doneTasks", doneTasks);
        out.put("taskCompletionRate", tasks.isEmpty() ? 0 : Math.round((doneTasks * 100.0) / tasks.size()));
        out.put("totalFlashcards", cards.size());
        out.put("masteredCards", masteredCards);
        out.put("totalFocusMinutes", totalFocusMins);
        out.put("avgQuizPercent", Math.round(avgQuiz));
        out.put("xpPoints", user.getXpPoints());
        out.put("level", user.getLevel());
        out.put("streakDays", user.getStreakDays());
        out.put("dailyGoalMinutes", user.getDailyGoalMinutes());
        out.put("byStrategy", byStrategy);
        out.put("weeklyFocus", weeklyFocus);
        out.put("recentQuizzes", quizzes.stream().limit(6).collect(Collectors.toList()));
        return ResponseEntity.ok(out);
    }

    @PostMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody Map<String, Object> body, HttpSession session) {
        String u = currentUsername(session);
        if (u == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        User user = userRepository.findByUsername(u).orElseThrow();
        if (body.containsKey("displayName")) user.setDisplayName(String.valueOf(body.get("displayName")));
        if (body.containsKey("email")) user.setEmail(String.valueOf(body.get("email")));
        if (body.containsKey("university")) user.setUniversity(String.valueOf(body.get("university")));
        if (body.containsKey("major")) user.setMajor(String.valueOf(body.get("major")));
        if (body.containsKey("themePreference")) {
            String th = String.valueOf(body.get("themePreference"));
            if ("dark".equals(th) || "light".equals(th)) user.setThemePreference(th);
        }
        if (body.containsKey("dailyGoalMinutes")) {
            try { user.setDailyGoalMinutes(Math.max(10, Integer.parseInt(String.valueOf(body.get("dailyGoalMinutes"))))); } catch (Exception ignored) {}
        }
        userRepository.save(user);
        return ResponseEntity.ok(Map.of(
                "message", "Profile updated!",
                "displayName", user.getDisplayName(),
                "avatarInitials", user.getAvatarInitials(),
                "themePreference", user.getThemePreference()
        ));
    }

    @GetMapping("/system/status")
    public ResponseEntity<?> systemStatus(HttpSession session) {
        if (currentUsername(session) == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        Runtime rt = Runtime.getRuntime();
        long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
        long maxMb = rt.maxMemory() / (1024 * 1024);
        Duration up = Duration.between(startedAt, Instant.now());

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("javaVersion", System.getProperty("java.version"));
        out.put("osName", System.getProperty("os.name"));
        out.put("cpuCores", rt.availableProcessors());
        out.put("activeThreads", Thread.activeCount());
        out.put("heapUsedMb", usedMb);
        out.put("heapMaxMb", maxMb);
        out.put("heapPercent", maxMb > 0 ? Math.round((usedMb * 100.0) / maxMb) : 0);
        out.put("uptime", String.format("%dh %dm %ds", up.toHours(), up.toMinutesPart(), up.toSecondsPart()));
        out.put("strategies", studyToolFactory.listAvailableStrategies());
        out.put("totalUsers", userRepository.count());
        out.put("totalNotes", noteRepository.count());
        out.put("totalTasks", taskRepository.count());
        out.put("totalFlashcards", flashcardRepository.count());
        out.put("totalFocusSessions", focusRepository.count());
        return ResponseEntity.ok(out);
    }
}
