package com.masterclass.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.masterclass.entity.User;
import com.masterclass.entity.UserRole;
import com.masterclass.exception.BadRequestException;
import com.masterclass.repository.FavoriteRepository;
import com.masterclass.repository.LessonRepository;
import com.masterclass.repository.UserRepository;
import com.masterclass.security.UserPrincipal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceTest {

    @Mock
    private FavoriteRepository favoriteRepository;

    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private FavoriteService favoriteService;

    @Test
    void addFailsWhenAlreadyFavorite() {
        UserPrincipal principal = new UserPrincipal(user(1L));
        when(favoriteRepository.existsByUserIdAndLessonId(1L, 5L)).thenReturn(true);
        assertThrows(BadRequestException.class, () -> favoriteService.add(principal, 5L));
    }

    private static User user(Long id) {
        User u = mock(User.class);
        when(u.getId()).thenReturn(id);
        when(u.getEmail()).thenReturn("u@test.com");
        when(u.getPasswordHash()).thenReturn("hash");
        when(u.getDisplayName()).thenReturn("U");
        when(u.getRole()).thenReturn(UserRole.USER);
        return u;
    }
}
