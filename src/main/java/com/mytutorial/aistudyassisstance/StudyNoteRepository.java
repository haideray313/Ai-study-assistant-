package com.mytutorial.aistudyassisstance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudyNoteRepository extends JpaRepository<StudyNote, Long> {
    List<StudyNote> findByUsernameOrderByGeneratedAtDesc(String username);
}