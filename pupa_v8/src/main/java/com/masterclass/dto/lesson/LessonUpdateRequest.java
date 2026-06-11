package com.masterclass.dto.lesson;

import com.masterclass.entity.CategoryCode;
import jakarta.validation.constraints.Size;

public record LessonUpdateRequest(
        CategoryCode categoryCode,
        @Size(max = 200) String title,
        @Size(max = 200) String productName,
        @Size(max = 64) String rutubeVideoId) {}
