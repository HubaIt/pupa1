package com.masterclass.controller;

import com.masterclass.dto.category.CategoryResponse;
import com.masterclass.dto.common.PageResponse;
import com.masterclass.dto.lesson.LessonSummaryResponse;
import com.masterclass.entity.CategoryCode;
import com.masterclass.service.CategoryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<CategoryResponse> list() {
        return categoryService.listCategories();
    }

    @GetMapping("/{code}")
    public CategoryResponse get(@PathVariable CategoryCode code) {
        return categoryService.getCategory(code);
    }

    @GetMapping("/{code}/lessons")
    public PageResponse<LessonSummaryResponse> lessons(
            @PathVariable CategoryCode code,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return categoryService.listLessons(code, page, size);
    }
}
