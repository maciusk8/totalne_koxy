package com.koxy.peerlearning.user;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AppUserService {
    private final AppUserRepository userRepository;

    public AppUserService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<AppUser> getAllUsers() {
        return this.userRepository.findAll();
    }

    public AppUser getUserById(int id) {
        return this.userRepository.findById(id).orElse(null);
    }

    public AppUser addUser(AppUser appUser) {
        return this.userRepository.save(appUser);
    }
}
