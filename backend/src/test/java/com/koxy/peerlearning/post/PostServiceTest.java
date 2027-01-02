package com.koxy.peerlearning.post;

import com.koxy.peerlearning.api.generated.model.CreatePostRequest;
import com.koxy.peerlearning.api.generated.model.PostDto;
import com.koxy.peerlearning.api.generated.model.QualifierDto;
import com.koxy.peerlearning.exception.ForbiddenActionException;
import com.koxy.peerlearning.post.answer.AnswerMapper;
import com.koxy.peerlearning.post.answer.vote.VoteService;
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
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.PredicateSpecification;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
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
            new AnswerMapper(),
            mock(VoteService.class)
    );

    @InjectMocks
    private PostService postService;

    @Test
    void create_savesPostWithQualifiersAndReturnsDto() {
        // given
        AppUser user = new AppUser("Jan", "Kowalski");
        Qualifier qualifier = new Qualifier("Technologie Obiektowe", new QualifierType("SUBJECT"));

        CreatePostRequest request = new CreatePostRequest("  Pytanie  ", "  Treść pytania  ", Set.of(10));
        when(userRepository.findById(1)).thenReturn(Optional.of(user));
        when(qualifierRepository.findAllById(Set.of(10))).thenReturn(List.of(qualifier));
        when(postRepository.save(any(Post.class))).thenAnswer(inv -> inv.getArgument(0));

        // when
        PostDto result = postService.create(request, 1);

        // then
        assertThat(result)
                .returns("Pytanie", PostDto::title)
                .returns("Treść pytania", PostDto::body);
        assertThat(result.qualifiers())
                .extracting(QualifierDto::name)
                .containsExactly("Technologie Obiektowe");
        verify(postRepository).save(any(Post.class));
    }

    @Test
    void create_throwsNotFoundWhenUserMissing() {
        // given
        when(userRepository.findById(99)).thenReturn(Optional.empty());
        CreatePostRequest request = new CreatePostRequest("Tytuł", "Treść", Set.of(1));

        // when & then
        assertThatExceptionOfType(EntityNotFoundException.class)
                .isThrownBy(() -> postService.create(request, 99));
    }

    @Test
    void create_throwsBadRequestWhenAnyQualifierMissing() {
        // given
        AppUser user = mock(AppUser.class);
        Qualifier qualifier = mock(Qualifier.class);
        when(userRepository.findById(1)).thenReturn(Optional.of(user));
        when(qualifierRepository.findAllById(Set.of(1, 2))).thenReturn(List.of(qualifier));
        CreatePostRequest request = new CreatePostRequest("Tytuł", "Treść", Set.of(1, 2));

        // when & then
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> postService.create(request, 1));
        verify(postRepository, never()).save(any());
    }

    @Test
    void delete_deletesPostWhenOwnedByUser() {
        // given
        AppUser owner = mock(AppUser.class);
        when(owner.getId()).thenReturn(1);
        Post post = new Post("Tytuł", "Treść", owner, Set.of());
        when(postRepository.findById(5L)).thenReturn(Optional.of(post));

        // when
        postService.delete(5L, 1);

        // then
        verify(postRepository).delete(post);
    }

    @Test
    void delete_throwsForbiddenWhenUserIsNotOwner() {
        // given
        AppUser owner = mock(AppUser.class);
        when(owner.getId()).thenReturn(1);
        Post post = new Post("Tytuł", "Treść", owner, Set.of());
        when(postRepository.findById(5L)).thenReturn(Optional.of(post));

        // when & then
        assertThatExceptionOfType(ForbiddenActionException.class)
                .isThrownBy(() -> postService.delete(5L, 2));
        verify(postRepository, never()).delete(any(Post.class));
    }

    @Test
    void delete_throwsNotFoundWhenPostMissing() {
        // given
        when(postRepository.findById(99L)).thenReturn(Optional.empty());

        // when & then
        assertThatExceptionOfType(EntityNotFoundException.class)
                .isThrownBy(() -> postService.delete(99L, 1));
    }

    @Test
    void findFilteredAndSorted_withEmptyOrNullQualifierIds_returnsAllSortedWithoutRepoLookup() {
        // given
        Post post1 = new Post("P1", "Body", mock(AppUser.class), Set.of());
        Post post2 = new Post("P2", "Body", mock(AppUser.class), Set.of());
        when(postRepository.findAll(any(Sort.class))).thenReturn(List.of(post1, post2));

        // when
        List<Post> fromNull = postService.findFilteredAndSorted(null, PostService.SortMode.BY_ANSWERS, false);
        List<Post> fromEmpty = postService.findFilteredAndSorted(List.of(), PostService.SortMode.BY_ANSWERS, false);

        // then
        assertThat(fromNull)
                .extracting(Post::getTitle)
                .containsExactly("P1", "P2");
        assertThat(fromEmpty)
                .extracting(Post::getTitle)
                .containsExactly("P1", "P2");
        verifyNoInteractions(qualifierRepository);
    }

    @Test
    void findFilteredAndSorted_withUnknownQualifierId_returnsEmptyListWithoutQueryingPosts() {
        // given
        when(qualifierRepository.findAllById(Set.of(999))).thenReturn(List.of());

        // when
        List<Post> result = postService.findFilteredAndSorted(List.of(999), PostService.SortMode.BY_ANSWERS, false);

        // then
        assertThat(result).isEmpty();
        verifyNoInteractions(postRepository);
    }

    @Test
    @SuppressWarnings("unchecked")
    void findFilteredAndSorted_withValidQualifierIds_delegatesToPostRepositorySpecification() {
        // given
        Qualifier subject = mockQualifier(1, 100);
        Qualifier lab1 = mockQualifier(10, 200);
        Post matching = new Post("Match", "Body", mock(AppUser.class), Set.of(subject, lab1));

        when(qualifierRepository.findAllById(Set.of(1, 10))).thenReturn(List.of(subject, lab1));
        when(postRepository.findBy(any(PredicateSpecification.class), any())).thenReturn(List.of(matching));

        // when
        List<Post> result = postService.findFilteredAndSorted(List.of(1, 10), PostService.SortMode.BY_ANSWERS, false);

        // then
        assertThat(result)
                .extracting(Post::getTitle)
                .containsExactly("Match");
        verify(postRepository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    void groupQualifierIdsByType_groupsSameTypeTogetherAndSeparatesDifferentTypes() {
        // given
        Qualifier lab1 = mockQualifier(10, 200);
        Qualifier lab2 = mockQualifier(11, 200);
        Qualifier subject = mockQualifier(1, 100);

        // when
        List<Set<Integer>> groups = postService.groupQualifierIdsByType(List.of(lab1, subject, lab2));

        // then
        assertThat(groups).containsExactly(Set.of(10, 11), Set.of(1));
    }

    private static Qualifier mockQualifier(int id, int typeId) {
        QualifierType type = mock(QualifierType.class);
        when(type.getId()).thenReturn(typeId);
        Qualifier qualifier = mock(Qualifier.class);
        when(qualifier.getId()).thenReturn(id);
        when(qualifier.getType()).thenReturn(type);
        return qualifier;
    }
}
