package com.koxy.peerlearning.post.dto;

import com.koxy.peerlearning.post.answer.dto.AnswerDTO;
import com.koxy.peerlearning.qualifier.dto.QualifierDTO;
import com.koxy.peerlearning.user.dto.AppUserDTO;

import java.util.Date;
import java.util.List;

public class PostWithAnswersDTO extends PostDTO {

    private List<AnswerDTO> answers;

    public PostWithAnswersDTO(
            long id,
            AppUserDTO user,
            String title,
            String body,
            Date createdAt,
            Date updatedAt,
            List<QualifierDTO> qualifiers,
            List<AnswerDTO> answers
    ) {
        super(id, user, title, body, createdAt, updatedAt, answers.size(), qualifiers);
        this.answers = answers;
    }

    public List<AnswerDTO> getAnswers() {
        return answers;
    }

    public void setAnswers(List<AnswerDTO> answers) {
        this.answers = answers;
    }
}
