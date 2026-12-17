package com.koxy.peerlearning.post;

import com.koxy.peerlearning.post.dto.CreatePostRequest;
import com.koxy.peerlearning.post.dto.PostDTO;
import com.koxy.peerlearning.qualifier.Qualifier;
import com.koxy.peerlearning.qualifier.QualifierMapper;
import com.koxy.peerlearning.qualifier.QualifierRepository;
import com.koxy.peerlearning.user.AppUser;
import com.koxy.peerlearning.user.AppUserRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;


@Service
public class PostService {
    private final PostRepository postRepository;
    private final AppUserRepository userRepository;
    private final QualifierRepository qualifierRepository;
    private final QualifierMapper qualifierMapper;

    private static final String USER_NOT_FOUND_MESSAGE = "User %s not found";
    private static final String POST_NOT_FOUND_MESSAGE = "Post %s not found";
    private static final String POST_FORBIDDEN_MESSAGE = "User %s cannot delete post %s";
    private static final String QUALIFIER_ERROR_MESSAGE = "One or more qualifiers not found";

    public enum SortMode {
        BY_CREATION_DATE,
        BY_UPDATE_DATE,
        BY_ANSWERS,
    }

    public PostService(PostRepository postRepository, AppUserRepository userRepository, QualifierRepository qualifierRepository, QualifierMapper qualifierMapper) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.qualifierRepository = qualifierRepository;
        this.qualifierMapper = qualifierMapper;
    }

    private Sort getSort(SortMode sortMode, boolean ascending) {
        Sort s = Sort.by(
                switch (sortMode) {
                    case BY_CREATION_DATE -> "createdAt";
                    case BY_UPDATE_DATE -> "updatedAt";
                    case BY_ANSWERS -> "answerCount";
                }
        );
        if (ascending) {
            return s.ascending();
        }
        return s.descending();
    }

    public List<Post> findAllSorted(SortMode sortMode, boolean ascending) {
        return this.postRepository.findAll(getSort(sortMode, ascending));
    }

    // TODO
    // Can it be performed on the database?
    public List<Post> findFilteredAndSorted(int @Nullable [] subjectQids, int @Nullable [] lecturerQids, int @Nullable [] editionQids, SortMode sortMode, boolean ascending) {
        return this.findAllSorted(sortMode, ascending).stream().filter(post -> {
            if (subjectQids != null && !post.hasQualifierWithAnyId(subjectQids)) {
                return false;
            }
            if (lecturerQids != null && !post.hasQualifierWithAnyId(lecturerQids)) {
                return false;
            }
            if (editionQids != null && !post.hasQualifierWithAnyId(editionQids)) {
                return false;
            }
            return true;
        }).toList();
    }

    public List<Post> findAll() {
        return this.postRepository.findAll();
    }

    public Optional<Post> findById(long id) {
        return this.postRepository.findById(id);
    }

    @Transactional
    public PostDTO create(CreatePostRequest request, long userId) {
        AppUser currentUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, USER_NOT_FOUND_MESSAGE.formatted(userId)));

        List<Qualifier> qualifiers = resolveQualifiers(request.qualifierIds());
        Post post = new Post(request.title().trim(), request.body().trim(), currentUser, qualifiers);
        return postRepository.save(post).toDTO(qualifierMapper);
    }

    private List<Qualifier> resolveQualifiers(List<Long> qualifierIds) {
        if (qualifierIds == null || qualifierIds.isEmpty()) {
            return List.of();
        }

        Set<Long> uniqueIds = new HashSet<>(qualifierIds);
        List<Qualifier> qualifiers = qualifierRepository.findAllById(uniqueIds);
        if (qualifiers.size() != uniqueIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, QUALIFIER_ERROR_MESSAGE);
        }
        return qualifiers;
    }

    @Transactional
    public void delete(long id, long userId) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, POST_NOT_FOUND_MESSAGE.formatted(id)));
        if (post.getUser().getId() != userId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, POST_FORBIDDEN_MESSAGE.formatted(userId, id));
        }
        postRepository.delete(post);
    }
}
