package com.koxy.peerlearning.user;

import com.koxy.peerlearning.api.generated.api.UsersApi;
import com.koxy.peerlearning.api.generated.model.AppUserDto;
import com.koxy.peerlearning.api.generated.model.CreateUserRequest;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AppUserController implements UsersApi {
    private final AppUserService appUserService;
    private final AppUserMapper appUserMapper;

    public AppUserController(AppUserService appUserService, AppUserMapper appUserMapper) {
        this.appUserService = appUserService;
        this.appUserMapper = appUserMapper;
    }

    @Override
    public List<AppUserDto> getUsers() {
        return this.appUserService.getAllUsers().stream().map(appUserMapper::toDTO).toList();
    }

    @Override
    public AppUserDto getUser(Integer id) {
        return this.appUserService.getUserById(id)
                .map(appUserMapper::toDTO)
                .orElseThrow(() -> new EntityNotFoundException("User " + id + " not found"));
    }

    @Override
    public AppUserDto loginOrCreateUser(CreateUserRequest body) {
        return appUserMapper.toDTO(this.appUserService.findOrCreate(body));
    }
}
