package com.koxy.peerlearning.post.answer;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnswerService {
    private final AnswerRepository answerRepository;

    public AnswerService(AnswerRepository answerRepository) {
        this.answerRepository = answerRepository;
    }

    public List<Answer> findByUserId(long userId) {
        return this.answerRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Answer save(Answer answer) {
        return this.answerRepository.save(answer);
    }
}
