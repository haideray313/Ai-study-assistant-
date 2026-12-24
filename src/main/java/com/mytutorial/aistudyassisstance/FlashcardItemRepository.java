package com.mytutorial.aistudyassisstance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FlashcardItemRepository extends JpaRepository<FlashcardItem, Long> {
    List<FlashcardItem> findByUsernameOrderByCreatedAtDesc(String username);
    Optional<FlashcardItem> findByIdAndUsername(Long id, String username);
}
