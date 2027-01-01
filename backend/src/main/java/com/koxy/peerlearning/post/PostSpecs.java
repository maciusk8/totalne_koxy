package com.koxy.peerlearning.post;

import com.koxy.peerlearning.qualifier.Qualifier_;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.PredicateSpecification;

import java.util.Collection;

public class PostSpecs {
    static PredicateSpecification<Post> hasAnyQualifier(Collection<Integer> qualifierIds) {
        return (from, _) -> from.join(Post_.qualifiers, JoinType.LEFT).get(Qualifier_.id).in(qualifierIds);
    }
}
