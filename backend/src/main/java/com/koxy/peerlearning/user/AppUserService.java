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
    public AppUser createUser(CreateUserRequest request) {
        if (request.firstName() == null || request.firstName().isBlank()
                || request.lastName() == null || request.lastName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "First name and last name are required");
        }
        AppUser user = new AppUser(request.firstName().trim(), request.lastName().trim());
        user.setEdition(requireQualifierOfType(request.editionId(), "EDITION"));
        if (request.currentSemesterId() != null) {
            user.setCurrentSemester(requireQualifierOfType(request.currentSemesterId(), "SEMESTER"));
        }
        return this.userRepository.save(user);
    }

    @Transactional
    public Optional<AppUser> updateSemester(long userId, Long semesterId) {
        return this.userRepository.findById(userId).map(user -> {
            user.setCurrentSemester(semesterId == null ? null : requireQualifierOfType(semesterId, "SEMESTER"));
            return this.userRepository.save(user);
        });
    }

    private Qualifier requireQualifierOfType(long qualifierId, String expectedType) {
        Qualifier qualifier = this.qualifierRepository.findById(qualifierId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Qualifier not found: " + qualifierId));
        if (!expectedType.equalsIgnoreCase(qualifier.getType().getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Qualifier " + qualifierId + " is not of type " + expectedType);
        }
        return qualifier;
    }
}
