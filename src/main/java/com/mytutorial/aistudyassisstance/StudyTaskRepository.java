package com.mytutorial.aistudyassisstance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudyTaskRepository extends JpaRepository<StudyTask, Long> {
    List<StudyTask> findByUsernameOrderByCreatedAtDesc(String username);
    Optional<StudyTask> findByIdAndUsername(Long id, String username);
}
