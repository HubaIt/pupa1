package com.masterclass.repository;

import com.masterclass.entity.Favorite;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    @Query("SELECT f FROM Favorite f JOIN FETCH f.lesson l JOIN FETCH l.category WHERE f.user.id = :userId ORDER BY f.createdAt DESC")
    List<Favorite> findAllByUserIdWithLesson(@Param("userId") Long userId);

    Optional<Favorite> findByUserIdAndLessonId(Long userId, Long lessonId);

    boolean existsByUserIdAndLessonId(Long userId, Long lessonId);

    void deleteByUserIdAndLessonId(Long userId, Long lessonId);
}
