package com.masterclass.service;

import com.masterclass.dto.common.PageResponse;
import com.masterclass.dto.lesson.LessonRequest;
import com.masterclass.dto.lesson.LessonResponse;
import com.masterclass.dto.lesson.LessonSummaryResponse;
import com.masterclass.dto.lesson.LessonUpdateRequest;
import com.masterclass.entity.Category;
import com.masterclass.entity.Lesson;
import com.masterclass.exception.ResourceNotFoundException;
import com.masterclass.repository.CategoryRepository;
import com.masterclass.repository.LessonRepository;
import com.masterclass.util.RutubeUrls;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LessonService {

    private static final Logger log = LoggerFactory.getLogger(LessonService.class);

    private final LessonRepository lessonRepository;
    private final CategoryRepository categoryRepository;

    public LessonService(LessonRepository lessonRepository, CategoryRepository categoryRepository) {
        this.lessonRepository = lessonRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public LessonResponse getLesson(Long id) {
        return LessonResponse.from(findLesson(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<LessonSummaryResponse> searchByProduct(String product, int page, int size) {
        String term = blankToNull(product);
        if (term == null) {
            throw new com.masterclass.exception.BadRequestException("Search query is required");
        }
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "productName"));
        Page<LessonSummaryResponse> mapped =
                lessonRepository.searchByProduct(term, pageable).map(LessonSummaryResponse::from);
        return PageResponse.from(mapped);
    }

    @Transactional
    public LessonResponse createLesson(LessonRequest request) {
        Category category = categoryRepository
                .findByCode(request.categoryCode())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + request.categoryCode()));
        Lesson lesson = new Lesson();
        lesson.setCategory(category);
        applyLessonData(lesson, request.title(), request.productName(), request.rutubeVideoId());
        lesson = lessonRepository.save(lesson);
        log.info("Создан урок id={}, product={}", lesson.getId(), lesson.getProductName());
        return LessonResponse.from(lesson);
    }

    @Transactional
    public LessonResponse updateLesson(Long id, LessonUpdateRequest request) {
        Lesson lesson = findLesson(id);
        if (request.categoryCode() != null) {
            Category category = categoryRepository
                    .findByCode(request.categoryCode())
                    .orElseThrow(
                            () -> new ResourceNotFoundException("Category not found: " + request.categoryCode()));
            lesson.setCategory(category);
        }
        String title = request.title() != null ? request.title() : lesson.getTitle();
        String productName = request.productName() != null ? request.productName() : lesson.getProductName();
        String videoId = request.rutubeVideoId() != null ? request.rutubeVideoId() : lesson.getRutubeVideoId();
        applyLessonData(lesson, title, productName, videoId);
        lesson = lessonRepository.save(lesson);
        log.info("Обновлён урок id={}", lesson.getId());
        return LessonResponse.from(lesson);
    }

    @Transactional
    public void deleteLesson(Long id) {
        if (!lessonRepository.existsById(id)) {
            throw new ResourceNotFoundException("Lesson not found: " + id);
        }
        lessonRepository.deleteById(id);
        log.info("Удалён урок id={}", id);
    }

    private void applyLessonData(Lesson lesson, String title, String productName, String videoId) {
        lesson.setTitle(title.trim());
        lesson.setProductName(productName.trim());
        lesson.setRutubeVideoId(videoId.trim());
        lesson.setEmbedUrl(RutubeUrls.buildEmbedUrl(videoId.trim()));
    }

    private Lesson findLesson(Long id) {
        return lessonRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found: " + id));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
