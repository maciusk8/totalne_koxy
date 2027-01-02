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
            SELECT COUNT(CASE WHEN v.value = 1 THEN 1 END) AS likes,
                   COUNT(CASE WHEN v.value = -1 THEN 1 END) AS dislikes
            FROM Vote v
            WHERE v.id.answerId = :answerId
            """)
    VoteCounts countVotesByAnswerId(@Param("answerId") long answerId);

    @Query("""
            SELECT v.id.answerId AS answerId,
                   COUNT(CASE WHEN v.value = 1 THEN 1 END) AS likes,
                   COUNT(CASE WHEN v.value = -1 THEN 1 END) AS dislikes
            FROM Vote v
            WHERE v.id.answerId IN :answerIds
            GROUP BY v.id.answerId
            """)
    List<AnswerVoteCounts> countVotesByAnswerIds(@Param("answerIds") Collection<Long> answerIds);
}
