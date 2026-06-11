package com.masterclass.dto.category;

import com.masterclass.entity.Category;
import com.masterclass.entity.CategoryCode;

public record CategoryResponse(CategoryCode code, String name, String description) {

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(category.getCode(), category.getName(), category.getDescription());
    }
}
