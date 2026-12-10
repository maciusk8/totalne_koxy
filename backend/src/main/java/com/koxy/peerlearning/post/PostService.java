package com.koxy.peerlearning.post;

import com.koxy.peerlearning.post.dto.CreatePostRequest;
import com.koxy.peerlearning.post.dto.PostDTO;
import com.koxy.peerlearning.qualifier.Qualifier;
import com.koxy.peerlearning.qualifier.QualifierRepository;
import com.koxy.peerlearning.user.AppUser;
import com.koxy.peerlearning.user.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

@Service
public class PostService {
    private final PostRepository postRepository;
    private final AppUserRepository userRepository;
    private final QualifierRepository qualifierRepository;

    private static final String USER_NOT_FOUND_MESSAGE = "User %s not found";
    private static final String POST_NOT_FOUND_MESSAGE = "Post %s not found";
    private static final String QUALIFIER_ERROR_MESSAGE = "One or more qualifiers not found";

    public PostService(PostRepository postRepository, AppUserRepository userRepository, QualifierRepository qualifierRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.qualifierRepository = qualifierRepository;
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

        List<Long> distinctIds = request.qualifierIds().stream().distinct().toList();
        List<Qualifier> qualifiers = qualifierRepository.findAllById(distinctIds);
        if (qualifiers.size() != new HashSet<>(distinctIds).size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, QUALIFIER_ERROR_MESSAGE);
        }

        Post post = new Post(request.title().trim(), request.body().trim(), currentUser, qualifiers);
        return postRepository.save(post).toDTO();
    }

    @Transactional
    public void delete(long id) {
        if (!postRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, POST_NOT_FOUND_MESSAGE.formatted(id));
        }
        postRepository.deleteById(id);
    }
}
