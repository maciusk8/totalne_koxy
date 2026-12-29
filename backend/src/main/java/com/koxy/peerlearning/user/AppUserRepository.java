package com.koxy.peerlearning.user;

import org.springframework.data.repository.ListCrudRepository;

import java.util.Optional;

public interface AppUserRepository extends ListCrudRepository<AppUser, Integer> {
    Optional<AppUser> findByFirstNameAndLastName(String firstName, String lastName);
}
