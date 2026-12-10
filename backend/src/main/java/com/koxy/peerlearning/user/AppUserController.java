package com.koxy.peerlearning.user;

import com.koxy.peerlearning.user.dto.AppUserDTO;
import com.koxy.peerlearning.user.dto.CreateUserRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
public class AppUserController {
    private final AppUserService appUserService;

    public AppUserController(AppUserService appUserService) {
        this.appUserService = appUserService;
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
    @ResponseStatus(HttpStatus.CREATED)
    public AppUserDTO loginOrCreate(@Valid @RequestBody CreateUserRequest request) {
        return this.appUserService.findOrCreate(request).toDTO();
    }
}
