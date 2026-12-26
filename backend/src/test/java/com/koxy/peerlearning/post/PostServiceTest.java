package com.koxy.peerlearning.post;

import com.koxy.peerlearning.api.generated.model.CreatePostRequest;
import com.koxy.peerlearning.api.generated.model.PostDto;
import com.koxy.peerlearning.exception.ForbiddenActionException;
import com.koxy.peerlearning.post.answer.AnswerMapper;
import com.koxy.peerlearning.qualifier.Qualifier;
import com.koxy.peerlearning.qualifier.QualifierMapper;
import com.koxy.peerlearning.qualifier.QualifierRepository;
import com.koxy.peerlearning.qualifier.type.QualifierType;
import com.koxy.peerlearning.qualifier.type.QualifierTypeMapper;
import com.koxy.peerlearning.user.AppUser;
import com.koxy.peerlearning.user.AppUserMapper;
import com.koxy.peerlearning.user.AppUserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private QualifierRepository qualifierRepository;

    @Spy
    private PostMapper postMapper = new PostMapper(
            new AppUserMapper(),
            new QualifierMapper(new QualifierTypeMapper()),
            new AnswerMapper()
    );

    @InjectMocks
    private PostService postService;

    @Test
    void create_savesPostWithQualifiersAndReturnsDto() {
        // given
        AppUser user = new AppUser("Jan", "Kowalski");
        Qualifier qualifier = new Qualifier("Technologie Obiektowe", new QualifierType("SUBJECT"));

        CreatePostRequest request = new CreatePostRequest("  Pytanie  ", "  Treść pytania  ", List.of(10L, 10L));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(qualifierRepository.findAllById(Set.of(10L))).thenReturn(List.of(qualifier));
        when(postRepository.save(any(Post.class))).thenAnswer(inv -> inv.getArgument(0));

        // when
        PostDto result = postService.create(request, 1L);

        // then
        assertEquals("Pytanie", result.title());
        assertEquals("Treść pytania", result.body());
        assertEquals(1, result.qualifiers().size());
        assertEquals("Technologie Obiektowe", result.qualifiers().get(0).name());
        verify(postRepository).save(any(Post.class));
    }

    @Test
    void create_throwsNotFoundWhenUserMissing() {
        // given
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        CreatePostRequest request = new CreatePostRequest("Tytuł", "Treść", List.of(1L));

        // when & then
        assertThrows(EntityNotFoundException.class, () -> postService.create(request, 99L));
    }

    @Test
    void create_throwsBadRequestWhenAnyQualifierMissing() {
        // given
        AppUser user = mock(AppUser.class);
        Qualifier qualifier = mock(Qualifier.class);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(qualifierRepository.findAllById(Set.of(1L, 2L))).thenReturn(List.of(qualifier));
        CreatePostRequest request = new CreatePostRequest("Tytuł", "Treść", List.of(1L, 2L));

        // when & then
        assertThrows(IllegalArgumentException.class, () -> postService.create(request, 1L));
        verify(postRepository, never()).save(any());
    }

    @Test
    void delete_deletesPostWhenOwnedByUser() {
        // given
        AppUser owner = mock(AppUser.class);
        when(owner.getId()).thenReturn(1L);
        Post post = new Post("Tytuł", "Treść", owner, List.of());
        when(postRepository.findById(5L)).thenReturn(Optional.of(post));

        // when
        postService.delete(5L, 1L);

        // then
        verify(postRepository).delete(post);
    }

    @Test
    void delete_throwsForbiddenWhenUserIsNotOwner() {
        // given
        AppUser owner = mock(AppUser.class);
        when(owner.getId()).thenReturn(1L);
        Post post = new Post("Tytuł", "Treść", owner, List.of());
        when(postRepository.findById(5L)).thenReturn(Optional.of(post));

        // when & then
        assertThrows(ForbiddenActionException.class, () -> postService.delete(5L, 2L));
        verify(postRepository, never()).delete(any());
    }

    @Test
    void delete_throwsNotFoundWhenPostMissing() {
        // given
        when(postRepository.findById(99L)).thenReturn(Optional.empty());

        // when & then
        assertThrows(EntityNotFoundException.class, () -> postService.delete(99L, 1L));
    }
}
