package com.masterclass.dto.lesson;

import com.masterclass.entity.CategoryCode;
import com.masterclass.entity.Lesson;

public record LessonResponse(
        Long id,
        String title,
        String productName,
        String rutubeVideoId,
        String embedUrl,
        CategoryCode categoryCode,
        String categoryName) {

    public static LessonResponse from(Lesson lesson) {
        return new LessonResponse(
                lesson.getId(),
                lesson.getTitle(),
                lesson.getProductName(),
                lesson.getRutubeVideoId(),
                lesson.getEmbedUrl(),
                lesson.getCategory().getCode(),
                lesson.getCategory().getName());
    }
}
