package com.masterclass.service;

import com.masterclass.dto.category.CategoryResponse;
import com.masterclass.dto.common.PageResponse;
import com.masterclass.dto.lesson.LessonSummaryResponse;
import com.masterclass.entity.CategoryCode;
import com.masterclass.exception.ResourceNotFoundException;
import com.masterclass.repository.CategoryRepository;
import com.masterclass.repository.LessonRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final LessonRepository lessonRepository;

    public CategoryService(CategoryRepository categoryRepository, LessonRepository lessonRepository) {
        this.categoryRepository = categoryRepository;
        this.lessonRepository = lessonRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> listCategories() {
        return categoryRepository.findAll().stream().map(CategoryResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategory(CategoryCode code) {
        return CategoryResponse.from(findCategory(code));
    }

    @Transactional(readOnly = true)
    public PageResponse<LessonSummaryResponse> listLessons(CategoryCode code, int page, int size) {
        findCategory(code);
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "title"));
        Page<LessonSummaryResponse> mapped =
                lessonRepository.findByCategoryCode(code, pageable).map(LessonSummaryResponse::from);
        return PageResponse.from(mapped);
    }

    private com.masterclass.entity.Category findCategory(CategoryCode code) {
        return categoryRepository
                .findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + code));
    }
}
