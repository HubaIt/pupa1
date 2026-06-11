package com.masterclass.dto.lesson;

import com.masterclass.entity.CategoryCode;
import com.masterclass.entity.Lesson;

public record LessonSummaryResponse(
        Long id,
        String title,
        String productName,
        CategoryCode categoryCode,
        String categoryName) {

    public static LessonSummaryResponse from(Lesson lesson) {
        return new LessonSummaryResponse(
                lesson.getId(),
                lesson.getTitle(),
                lesson.getProductName(),
                lesson.getCategory().getCode(),
                lesson.getCategory().getName());
    }
}
