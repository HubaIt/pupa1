package com.masterclass.repository;

import com.masterclass.entity.CategoryCode;
import com.masterclass.entity.Lesson;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    @Query("SELECT l FROM Lesson l WHERE l.category.code = :code")
    Page<Lesson> findByCategoryCode(@Param("code") CategoryCode code, Pageable pageable);

    @Query(
            """
            SELECT l FROM Lesson l JOIN l.category c
            WHERE lower(l.productName) LIKE lower(concat('%', :product, '%'))
               OR lower(l.title) LIKE lower(concat('%', :product, '%'))
            """)
    Page<Lesson> searchByProduct(@Param("product") String product, Pageable pageable);
}
