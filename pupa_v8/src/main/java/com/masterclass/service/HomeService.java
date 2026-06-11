package com.masterclass.service;

import com.masterclass.dto.category.CategoryResponse;
import com.masterclass.dto.category.HomeResponse;
import com.masterclass.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HomeService {

    private final CategoryRepository categoryRepository;

    public HomeService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public HomeResponse getHome() {
        return new HomeResponse(categoryRepository.findAll().stream().map(CategoryResponse::from).toList());
    }
}
