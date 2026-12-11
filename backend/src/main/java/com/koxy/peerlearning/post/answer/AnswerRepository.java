package com.koxy.peerlearning.post.answer;

import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnswerRepository extends ListCrudRepository<Answer, Long> {
}
