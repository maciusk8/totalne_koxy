package com.koxy.peerlearning.user;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AppUserService {
    private final AppUserRepository userRepository;

    public AppUserService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<AppUser> getAllUsers() {
        return this.userRepository.findAll();
    }

    public Optional<AppUser> getUserById(long id) {
        return this.userRepository.findById(id);
    }

    public AppUser addUser(AppUser appUser) {
        return this.userRepository.save(appUser);
    }
}
