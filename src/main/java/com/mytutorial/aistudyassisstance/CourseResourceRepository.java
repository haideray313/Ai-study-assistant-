package com.mytutorial.aistudyassisstance;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CourseResourceRepository extends JpaRepository<CourseResource, Long> {
    List<CourseResource> findByUsernameOrderByAddedAtDesc(String username);
    Optional<CourseResource> findByIdAndUsername(Long id, String username);
}
