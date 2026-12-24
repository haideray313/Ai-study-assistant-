package com.mytutorial.aistudyassisstance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudyNoteRepository extends JpaRepository<StudyNote, Long> {
    List<StudyNote> findByUsernameOrderByGeneratedAtDesc(String username);
    Optional<StudyNote> findByIdAndUsername(Long id, String username);
    long countByUsername(String username);
}
