package com.koxy.peerlearning.post.answer.vote;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface VoteRepository extends ListCrudRepository<Vote, VoteId> {

    @Query("""
            SELECT new com.koxy.peerlearning.post.answer.vote.VoteCounts(
                COALESCE(SUM(CASE WHEN v.value = 1 THEN 1L ELSE 0L END), 0L),
                COALESCE(SUM(CASE WHEN v.value = -1 THEN 1L ELSE 0L END), 0L)
            )
            FROM Vote v
            WHERE v.id.answerId = :answerId
            """)
    VoteCounts countVotesByAnswerId(@Param("answerId") long answerId);

    @Query("""
            SELECT new com.koxy.peerlearning.post.answer.vote.AnswerVoteCounts(
                v.id.answerId,
                COALESCE(SUM(CASE WHEN v.value = 1 THEN 1L ELSE 0L END), 0L),
                COALESCE(SUM(CASE WHEN v.value = -1 THEN 1L ELSE 0L END), 0L)
            )
            FROM Vote v
            WHERE v.id.answerId IN :answerIds
            GROUP BY v.id.answerId
            """)
    List<AnswerVoteCounts> countVotesByAnswerIds(@Param("answerIds") Collection<Long> answerIds);
}
