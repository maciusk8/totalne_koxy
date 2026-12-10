package com.koxy.peerlearning.post;

import com.koxy.peerlearning.post.dto.CreatePostRequest;
import com.koxy.peerlearning.user.AppUser;
import com.koxy.peerlearning.user.AppUserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class PostService {
    private final PostRepository postRepository;
    private final AppUserRepository userRepository;

    private static final String USER_NOT_FOUND_MESSAGE = "User %s not found";

    public PostService(PostRepository postRepository, AppUserRepository userRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    public List<Post> findAll() {
        return this.postRepository.findAll();
    }

    public Optional<Post> findById(long id) {
        return this.postRepository.findById(id);
    }

    @Transactional
    public long create(CreatePostRequest request, long userId) {
        AppUser currentUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,  USER_NOT_FOUND_MESSAGE.formatted(userId)));

        Post post = new Post(request.title(), request.body(), currentUser);
        return postRepository.save(post).getId();
    }
}
