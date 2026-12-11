package com.koxy.peerlearning.user;

import com.koxy.peerlearning.qualifier.Qualifier;
import com.koxy.peerlearning.qualifier.QualifierRepository;
import com.koxy.peerlearning.user.dto.CreateUserRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class AppUserService {
    private static final String QUALIFIER_NOT_FOUND_MESSAGE = "Qualifier %s not found";

    private final AppUserRepository userRepository;
    private final QualifierRepository qualifierRepository;

    public AppUserService(AppUserRepository userRepository, QualifierRepository qualifierRepository) {
        this.userRepository = userRepository;
        this.qualifierRepository = qualifierRepository;
    }

    public List<AppUser> getAllUsers() {
        return this.userRepository.findAll();
    }

    public Optional<AppUser> getUserById(long id) {
        return this.userRepository.findById(id);
    }

    @Transactional
    public AppUser findOrCreate(CreateUserRequest request) {
        String firstName = request.firstName().trim();
        String lastName = request.lastName().trim();
        return userRepository.findByFirstNameAndLastName(firstName, lastName)
                .orElseGet(() -> {
                    Qualifier edition = resolveQualifier(request.editionId());
                    Qualifier semester = resolveQualifier(request.currentSemesterId());
                    return userRepository.save(new AppUser(firstName, lastName, edition, semester));
                });
    }

    private Qualifier resolveQualifier(Long id) {
        if (id == null) return null;
        return qualifierRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, QUALIFIER_NOT_FOUND_MESSAGE.formatted(id)));
    }
}
