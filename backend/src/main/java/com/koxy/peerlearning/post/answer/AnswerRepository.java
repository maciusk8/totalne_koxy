package com.koxy.peerlearning.post.answer;

import org.springframework.data.repository.ListCrudRepository;

import java.util.List;

public interface AnswerRepository extends ListCrudRepository<Answer, Long> {
    List<Answer> findByUserIdOrderByCreatedAtDesc(long userId);
}
