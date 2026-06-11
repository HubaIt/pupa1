package com.masterclass.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.masterclass.dto.lesson.LessonRequest;
import com.masterclass.entity.Category;
import com.masterclass.entity.CategoryCode;
import com.masterclass.entity.Lesson;
import com.masterclass.exception.BadRequestException;
import com.masterclass.repository.CategoryRepository;
import com.masterclass.repository.LessonRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LessonServiceTest {

    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private LessonService lessonService;

    @Test
    void searchRequiresQuery() {
        assertThrows(BadRequestException.class, () -> lessonService.searchByProduct("  ", 0, 10));
    }

    @Test
    void createLessonSetsProductNameAndEmbedUrl() {
        Category category = new Category();
        category.setCode(CategoryCode.KNITTING);
        when(categoryRepository.findByCode(CategoryCode.KNITTING)).thenReturn(Optional.of(category));
        when(lessonRepository.save(any(Lesson.class))).thenAnswer(inv -> inv.getArgument(0));

        lessonService.createLesson(new LessonRequest(
                CategoryCode.KNITTING, "Шапка", "вязаная шапка", "abc123"));

        ArgumentCaptor<Lesson> captor = ArgumentCaptor.forClass(Lesson.class);
        verify(lessonRepository).save(captor.capture());
        assertEquals("вязаная шапка", captor.getValue().getProductName());
        assertEquals("https://rutube.ru/play/embed/abc123/", captor.getValue().getEmbedUrl());
    }
}
