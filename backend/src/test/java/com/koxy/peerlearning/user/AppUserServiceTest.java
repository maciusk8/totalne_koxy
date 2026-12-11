package com.koxy.peerlearning.user;

import com.koxy.peerlearning.qualifier.Qualifier;
import com.koxy.peerlearning.qualifier.QualifierRepository;
import com.koxy.peerlearning.user.dto.CreateUserRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppUserServiceTest {

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private QualifierRepository qualifierRepository;

    @InjectMocks
    private AppUserService appUserService;

    @Test
    void getAllUsers_returnsAllUsers() {
        // given
        AppUser user = new AppUser("Jan", "Kowalski");
        when(userRepository.findAll()).thenReturn(List.of(user));

        // when
        List<AppUser> result = appUserService.getAllUsers();

        // then
        assertEquals(1, result.size());
        assertEquals("Jan Kowalski", result.get(0).getName());
    }

    @Test
    void findOrCreate_returnsExistingUserWithoutSaving() {
        // given
        AppUser existing = new AppUser("Jan", "Kowalski");
        when(userRepository.findByFirstNameAndLastName("Jan", "Kowalski")).thenReturn(Optional.of(existing));

        // when
        AppUser result = appUserService.findOrCreate(new CreateUserRequest("  Jan  ", "  Kowalski  ", null, null));

        // then
        assertSame(existing, result);
        verify(userRepository, never()).save(any());
    }

    @Test
    void findOrCreate_createsNewUserWithOptionalQualifiers() {
        // given
        Qualifier edition = mock(Qualifier.class);
        Qualifier semester = mock(Qualifier.class);
        when(userRepository.findByFirstNameAndLastName("Anna", "Nowak")).thenReturn(Optional.empty());
        when(qualifierRepository.findById(10L)).thenReturn(Optional.of(edition));
        when(qualifierRepository.findById(20L)).thenReturn(Optional.of(semester));
        when(userRepository.save(any(AppUser.class))).thenAnswer(inv -> inv.getArgument(0));

        // when
        AppUser result = appUserService.findOrCreate(new CreateUserRequest("Anna", "Nowak", 10L, 20L));

        // then
        assertEquals("Anna Nowak", result.getName());
        assertSame(edition, result.getEdition());
        assertSame(semester, result.getCurrentSemester());
        verify(userRepository).save(any(AppUser.class));
    }

    @Test
    void findOrCreate_throwsBadRequestWhenQualifierMissing() {
        // given
        when(userRepository.findByFirstNameAndLastName("Anna", "Nowak")).thenReturn(Optional.empty());
        when(qualifierRepository.findById(99L)).thenReturn(Optional.empty());

        // when & then
        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> appUserService.findOrCreate(new CreateUserRequest("Anna", "Nowak", 99L, null))
        );
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(userRepository, never()).save(any());
    }
}
