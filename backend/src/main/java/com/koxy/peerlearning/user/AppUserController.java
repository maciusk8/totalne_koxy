package com.koxy.peerlearning.user;

import com.koxy.peerlearning.user.dto.AppUserDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
public class AppUserController {

    @GetMapping
    public List<AppUserDTO> getUsers() {
        return this.appUserService.getAllUsers().stream().map(AppUser::toDTO).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppUserDTO> getUser(@PathVariable("id") long id) {
        Optional<AppUserDTO> user = this.appUserService.getUserById(id).map(AppUser::toDTO);
        return ResponseEntity.of(user);
    }


    private final AppUserService appUserService;

    public AppUserController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }
}
