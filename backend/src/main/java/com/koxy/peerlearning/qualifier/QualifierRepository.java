package com.koxy.peerlearning.qualifier;

import com.koxy.peerlearning.qualifier.type.QualifierType;
import org.springframework.data.repository.ListCrudRepository;

import java.util.Optional;

public interface QualifierRepository extends ListCrudRepository<Qualifier, Long> {
    Optional<Qualifier> findByNameAndType(String name, QualifierType type);
}
