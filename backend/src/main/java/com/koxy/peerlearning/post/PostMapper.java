package com.koxy.peerlearning.post;

import com.koxy.peerlearning.api.generated.model.PostDetailsDto;
import com.koxy.peerlearning.api.generated.model.PostDto;
import com.koxy.peerlearning.post.answer.AnswerMapper;
import com.koxy.peerlearning.qualifier.QualifierMapper;
import com.koxy.peerlearning.user.AppUserMapper;
import org.springframework.stereotype.Component;

@Component
public class PostMapper {

    private final AppUserMapper appUserMapper;
    private final QualifierMapper qualifierMapper;
    private final AnswerMapper answerMapper;

    public PostMapper(
            AppUserMapper appUserMapper,
            QualifierMapper qualifierMapper,
            AnswerMapper answerMapper
    ) {
        this.appUserMapper = appUserMapper;
        this.qualifierMapper = qualifierMapper;
        this.answerMapper = answerMapper;
    }

    public PostDto toDTO(Post post) {
        return new PostDto(
                post.getId(),
                appUserMapper.toDTO(post.getUser()),
                post.getTitle(),
                post.getBody(),
                post.getCreationDate(),
                post.getUpdateDate(),
                post.getAnswerCount(),
                post.getQualifiers().stream().map(qualifierMapper::toDTO).toList()
        );
    }

    public PostDetailsDto toDetailsDTO(Post post) {
        return new PostDetailsDto(
                toDTO(post),
                post.getAnswers().stream().map(answerMapper::toDTO).toList()
        );
    }
}
