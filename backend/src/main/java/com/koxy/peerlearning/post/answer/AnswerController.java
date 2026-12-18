package com.koxy.peerlearning.post.answer;

import com.koxy.peerlearning.post.answer.dto.AnswerDTO;
import com.koxy.peerlearning.post.answer.dto.AnswerRq;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/posts")
public class AnswerController {
    private final AnswerService answerService;

    public AnswerController(AnswerService answerService) {
        this.answerService = answerService;
    }

    @PostMapping("/{postId}/answers")
    public ResponseEntity<AnswerDTO> answerPost(@PathVariable long postId, @Valid @RequestBody AnswerRq answerRq) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(answerService.save(postId, answerRq));
    }

}
