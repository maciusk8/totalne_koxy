package com.koxy.peerlearning.post;

import com.koxy.peerlearning.api.generated.model.CreatePostRequest;
import com.koxy.peerlearning.api.generated.model.PostDto;
import com.koxy.peerlearning.api.generated.model.UpdatePostRequest;
import com.koxy.peerlearning.exception.ForbiddenActionException;
import com.koxy.peerlearning.qualifier.Qualifier;
import com.koxy.peerlearning.qualifier.QualifierRepository;
import com.koxy.peerlearning.user.AppUser;
import com.koxy.peerlearning.user.AppUserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;


@Service
public class PostService {
    private final PostRepository postRepository;
    private final AppUserRepository userRepository;
    private final QualifierRepository qualifierRepository;
    private final PostMapper postMapper;

    private static final String USER_NOT_FOUND_MESSAGE = "User %s not found";
    private static final String POST_NOT_FOUND_MESSAGE = "Post %s not found";
    private static final String POST_FORBIDDEN_MESSAGE = "User %s cannot delete post %s";
    private static final String QUALIFIER_ERROR_MESSAGE = "One or more qualifiers not found";

    public enum SortMode {
        BY_CREATION_DATE,
        BY_UPDATE_DATE,
        BY_ANSWERS,
    }

    public PostService(PostRepository postRepository, AppUserRepository userRepository, QualifierRepository qualifierRepository, PostMapper postMapper) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.qualifierRepository = qualifierRepository;
        this.postMapper = postMapper;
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

    public List<Post> findFilteredAndSorted(@Nullable List<Integer> qualifierIds, SortMode sortMode, boolean ascending) {
        if (qualifierIds == null || qualifierIds.isEmpty()) {
            return this.findAllSorted(sortMode, ascending);
        }

        Set<Integer> uniqueIds = new LinkedHashSet<>(qualifierIds);
        List<Qualifier> resolvedQualifiers = qualifierRepository.findAllById(uniqueIds);
        if (resolvedQualifiers.size() < uniqueIds.size()) {
            return List.of();
        }

        PredicateSpecification<Post> ps = PredicateSpecification.unrestricted();
        for (Set<Integer> group : groupQualifierIdsByType(resolvedQualifiers)) {
            ps = ps.and(PostSpecs.hasAnyQualifier(group));
        }

        return this.postRepository.findBy(ps, q ->
                q.sortBy(this.getSort(sortMode, ascending))
                        .all()
        );
    }

    List<Set<Integer>> groupQualifierIdsByType(List<Qualifier> resolvedQualifiers) {
        Map<Integer, Set<Integer>> byType = new LinkedHashMap<>();
        for (Qualifier qualifier : resolvedQualifiers) {
            byType.computeIfAbsent(qualifier.getType().getId(), ignored -> new LinkedHashSet<>())
                    .add(qualifier.getId());
        }
        return new ArrayList<>(byType.values());
    }

    public List<Post> findAll() {
        return this.postRepository.findAll();
    }

    public Optional<Post> findById(long id) {
        return this.postRepository.findById(id);
    }

    @Transactional
    public PostDto create(CreatePostRequest request, int userId) {
        AppUser currentUser = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(USER_NOT_FOUND_MESSAGE.formatted(userId)));

        Set<Qualifier> qualifiers = resolveQualifiers(request.qualifierIds());
        Post post = new Post(request.title().trim(), request.body().trim(), currentUser, qualifiers);
        return postMapper.toDTO(postRepository.save(post));
    }

    private Set<Qualifier> resolveQualifiers(Set<Integer> qualifierIds) {
        if (qualifierIds == null || qualifierIds.isEmpty()) {
            return Set.of();
        }

        List<Qualifier> qualifiers = qualifierRepository.findAllById(qualifierIds);
        if (qualifiers.size() != qualifierIds.size()) {
            throw new IllegalArgumentException(QUALIFIER_ERROR_MESSAGE);
        }
        return new HashSet<>(qualifiers);
    }

    @Transactional
    public void delete(long id, int userId) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(POST_NOT_FOUND_MESSAGE.formatted(id)));
        if (post.getUser().getId() != userId) {
            throw new ForbiddenActionException(POST_FORBIDDEN_MESSAGE.formatted(userId, id));
        }
        postRepository.delete(post);
    }

    @Transactional
    public PostDto update(long id, int userId, UpdatePostRequest request) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(POST_NOT_FOUND_MESSAGE.formatted(id)));
        if (post.getUser().getId() != userId) {
            throw new ForbiddenActionException(POST_FORBIDDEN_MESSAGE.formatted(userId, id));
        }
        if (request.title() != null) {
            post.setTitle(request.title());
        }
        if (request.body() != null) {
            post.setBody(request.body());
        }
        if (request.qualifierIds() != null) {
            post.setQualifiers(resolveQualifiers(request.qualifierIds()));
        }
        return postMapper.toDTO(post);
    }
}
