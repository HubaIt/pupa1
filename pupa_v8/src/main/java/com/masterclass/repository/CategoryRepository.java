package com.masterclass.repository;

import com.masterclass.entity.Category;
import com.masterclass.entity.CategoryCode;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findByCode(CategoryCode code);
}
