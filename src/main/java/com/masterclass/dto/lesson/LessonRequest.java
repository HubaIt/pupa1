package com.masterclass.dto.lesson;

import com.masterclass.entity.CategoryCode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LessonRequest(
        @NotNull CategoryCode categoryCode,
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 200) String productName,
        @NotBlank @Size(max = 64) String rutubeVideoId) {}
