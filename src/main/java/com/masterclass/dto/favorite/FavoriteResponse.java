package com.masterclass.dto.favorite;

import com.masterclass.dto.lesson.LessonSummaryResponse;
import com.masterclass.entity.Favorite;
import java.time.Instant;

public record FavoriteResponse(Long id, LessonSummaryResponse lesson, Instant addedAt) {

    public static FavoriteResponse from(Favorite favorite) {
        return new FavoriteResponse(
                favorite.getId(), LessonSummaryResponse.from(favorite.getLesson()), favorite.getCreatedAt());
    }
}
