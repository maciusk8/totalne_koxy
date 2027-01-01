package com.koxy.peerlearning.post.answer.vote;

import com.koxy.peerlearning.api.generated.model.VoteSummaryDto;
import com.koxy.peerlearning.post.answer.Answer;
import com.koxy.peerlearning.post.answer.AnswerRepository;
import com.koxy.peerlearning.user.AppUser;
import com.koxy.peerlearning.user.AppUserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VoteServiceTest {

    @Mock
    private VoteRepository voteRepository;

    @Mock
    private AnswerRepository answerRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private VoteService voteService;

    @Test
    void vote_createsNewVoteAndReturnsCounts() {
        Answer answer = mock(Answer.class);
        when(answer.getId()).thenReturn(123L);
        AppUser user = mock(AppUser.class);
        when(user.getId()).thenReturn(7);

        when(answerRepository.findById(123L)).thenReturn(Optional.of(answer));
        when(appUserRepository.findById(7)).thenReturn(Optional.of(user));
        when(voteRepository.findById(new VoteId(7, 123L))).thenReturn(Optional.empty());
        when(voteRepository.countVotesByAnswerId(123L)).thenReturn(new VoteCounts(1L, 0L));

        VoteSummaryDto result = voteService.vote(123L, 7, 1);

        assertEquals(123L, result.answerId());
        assertEquals(1L, result.likes());
        assertEquals(0L, result.dislikes());
        assertEquals(1, result.userVote());
        verify(voteRepository).save(any(Vote.class));
    }

    @Test
    void vote_isIdempotentWhenSameValueRepeated() {
        Answer answer = mock(Answer.class);
        when(answer.getId()).thenReturn(123L);
        AppUser user = mock(AppUser.class);
        when(user.getId()).thenReturn(7);
        Vote existing = new Vote(user, answer, (short) 1);

        when(answerRepository.findById(123L)).thenReturn(Optional.of(answer));
        when(appUserRepository.findById(7)).thenReturn(Optional.of(user));
        when(voteRepository.findById(new VoteId(7, 123L))).thenReturn(Optional.of(existing));
        when(voteRepository.countVotesByAnswerId(123L)).thenReturn(new VoteCounts(1L, 0L));

        VoteSummaryDto result = voteService.vote(123L, 7, 1);

        assertEquals(1, result.userVote());
        verify(voteRepository, never()).save(any());
    }

    @Test
    void vote_updatesExistingVoteWhenValueChanges() {
        Answer answer = mock(Answer.class);
        when(answer.getId()).thenReturn(123L);
        AppUser user = mock(AppUser.class);
        when(user.getId()).thenReturn(7);
        Vote existing = new Vote(user, answer, (short) 1);

        when(answerRepository.findById(123L)).thenReturn(Optional.of(answer));
        when(appUserRepository.findById(7)).thenReturn(Optional.of(user));
        when(voteRepository.findById(new VoteId(7, 123L))).thenReturn(Optional.of(existing));
        when(voteRepository.countVotesByAnswerId(123L)).thenReturn(new VoteCounts(0L, 1L));

        VoteSummaryDto result = voteService.vote(123L, 7, -1);

        assertEquals((short) -1, existing.getValue());
        assertEquals(0L, result.likes());
        assertEquals(1L, result.dislikes());
        assertEquals(-1, result.userVote());
        verify(voteRepository).save(existing);
    }

    @Test
    void vote_throwsBadRequestForInvalidValue() {
        assertThrows(IllegalArgumentException.class, () -> voteService.vote(123L, 7, 0));
        assertThrows(IllegalArgumentException.class, () -> voteService.vote(123L, 7, 2));
        verifyNoInteractions(voteRepository);
    }

    @Test
    void vote_throwsNotFoundWhenAnswerMissing() {
        when(answerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> voteService.vote(999L, 7, 1));
        verifyNoInteractions(voteRepository);
    }

    @Test
    void removeVote_deletesExistingVote() {
        Vote existing = mock(Vote.class);
        when(answerRepository.existsById(123L)).thenReturn(true);
        when(appUserRepository.existsById(7)).thenReturn(true);
        when(voteRepository.findById(new VoteId(7, 123L))).thenReturn(Optional.of(existing));
        when(voteRepository.countVotesByAnswerId(123L)).thenReturn(new VoteCounts(0L, 0L));

        VoteSummaryDto result = voteService.removeVote(123L, 7);

        assertNull(result.userVote());
        assertEquals(0L, result.likes());
        assertEquals(0L, result.dislikes());
        verify(voteRepository).delete(existing);
    }

    @Test
    void removeVote_isIdempotentWhenVoteAbsent() {
        when(answerRepository.existsById(123L)).thenReturn(true);
        when(appUserRepository.existsById(7)).thenReturn(true);
        when(voteRepository.findById(new VoteId(7, 123L))).thenReturn(Optional.empty());
        when(voteRepository.countVotesByAnswerId(123L)).thenReturn(new VoteCounts(2L, 1L));

        VoteSummaryDto result = voteService.removeVote(123L, 7);

        assertNull(result.userVote());
        assertEquals(2L, result.likes());
        assertEquals(1L, result.dislikes());
        verify(voteRepository, never()).delete(any());
    }
}
