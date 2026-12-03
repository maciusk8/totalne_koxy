package com.koxy.peerlearning.qualifier.type;

import com.koxy.peerlearning.post.Post;
import org.springframework.data.repository.ListCrudRepository;

public interface QualifierTypeRepository extends ListCrudRepository<Post, Long> {
}
