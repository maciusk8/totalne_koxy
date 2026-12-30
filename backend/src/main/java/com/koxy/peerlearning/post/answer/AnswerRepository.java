package com.koxy.peerlearning.post.answer;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AnswerRepository extends ListCrudRepository<Answer, Long> {
    Optional<Answer> findByIdAndPostId(long id, long postId);
}
