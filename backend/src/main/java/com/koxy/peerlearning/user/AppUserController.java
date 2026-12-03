package com.koxy.peerlearning.user;

import com.koxy.peerlearning.post.answer.Answer;
import com.koxy.peerlearning.post.answer.AnswerService;
import com.koxy.peerlearning.post.answer.dto.AnswerDTO;
import com.koxy.peerlearning.user.dto.AppUserDTO;
import com.koxy.peerlearning.user.dto.CreateUserRequest;
import com.koxy.peerlearning.user.dto.UpdateSemesterRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
public class AppUserController {

    private final AppUserService appUserService;
    private final AnswerService answerService;

    public AppUserController(AppUserService appUserService, AnswerService answerService) {
        this.appUserService = appUserService;
        this.answerService = answerService;
    }

    @GetMapping
    public List<AppUserDTO> getUsers() {
        return this.appUserService.getAllUsers().stream().map(AppUser::toDTO).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppUserDTO> getUser(@PathVariable("id") long id) {
        Optional<AppUserDTO> user = this.appUserService.getUserById(id).map(AppUser::toDTO);
        return ResponseEntity.of(user);
    }

    @PostMapping
    public ResponseEntity<AppUserDTO> createUser(@RequestBody CreateUserRequest request) {
        AppUser created = this.appUserService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created.toDTO());
    }

    @PatchMapping("/{id}/semester")
    public ResponseEntity<AppUserDTO> updateSemester(
            @PathVariable("id") long id,
            @RequestBody UpdateSemesterRequest request
    ) {
        Optional<AppUserDTO> updated = this.appUserService
                .updateSemester(id, request.currentSemesterId())
                .map(AppUser::toDTO);
        return ResponseEntity.of(updated);
    }

    @GetMapping("/{id}/answers")
    public List<AnswerDTO> getUserAnswers(@PathVariable("id") long id) {
        return this.answerService.findByUserId(id).stream().map(Answer::toDTO).toList();
    }
}
