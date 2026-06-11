package com.masterclass.service;

import com.masterclass.dto.favorite.FavoriteResponse;
import com.masterclass.entity.Favorite;
import com.masterclass.entity.Lesson;
import com.masterclass.exception.BadRequestException;
import com.masterclass.exception.ResourceNotFoundException;
import com.masterclass.repository.FavoriteRepository;
import com.masterclass.repository.LessonRepository;
import com.masterclass.repository.UserRepository;
import com.masterclass.security.UserPrincipal;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FavoriteService {

    private static final Logger log = LoggerFactory.getLogger(FavoriteService.class);

    private final FavoriteRepository favoriteRepository;
    private final LessonRepository lessonRepository;
    private final UserRepository userRepository;

    public FavoriteService(
            FavoriteRepository favoriteRepository,
            LessonRepository lessonRepository,
            UserRepository userRepository) {
        this.favoriteRepository = favoriteRepository;
        this.lessonRepository = lessonRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<FavoriteResponse> list(UserPrincipal principal) {
        return favoriteRepository.findAllByUserIdWithLesson(principal.getId()).stream()
                .map(FavoriteResponse::from)
                .toList();
    }

    @Transactional
    public FavoriteResponse add(UserPrincipal principal, Long lessonId) {
        if (favoriteRepository.existsByUserIdAndLessonId(principal.getId(), lessonId)) {
            throw new BadRequestException("Lesson already in favorites");
        }
        Lesson lesson = lessonRepository
                .findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found: " + lessonId));
        var user = userRepository
                .findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setLesson(lesson);
        favorite = favoriteRepository.save(favorite);
        log.info("Добавлено в избранное: userId={}, lessonId={}", principal.getId(), lessonId);
        return FavoriteResponse.from(favorite);
    }

    @Transactional
    public void remove(UserPrincipal principal, Long lessonId) {
        if (!favoriteRepository.existsByUserIdAndLessonId(principal.getId(), lessonId)) {
            throw new ResourceNotFoundException("Favorite not found for lesson: " + lessonId);
        }
        favoriteRepository.deleteByUserIdAndLessonId(principal.getId(), lessonId);
        log.info("Удалено из избранного: userId={}, lessonId={}", principal.getId(), lessonId);
    }
}
