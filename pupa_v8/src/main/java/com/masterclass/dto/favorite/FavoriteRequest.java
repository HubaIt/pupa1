package com.masterclass.dto.favorite;

import jakarta.validation.constraints.NotNull;

public record FavoriteRequest(@NotNull Long lessonId) {}
