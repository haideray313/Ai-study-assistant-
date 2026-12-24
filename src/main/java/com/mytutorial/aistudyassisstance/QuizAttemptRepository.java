package com.mytutorial.aistudyassisstance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findByUsernameOrderByAttemptedAtDesc(String username);
}
