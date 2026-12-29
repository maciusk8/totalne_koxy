package com.koxy.peerlearning.qualifier;

import com.koxy.peerlearning.qualifier.type.QualifierType;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface QualifierRepository extends ListCrudRepository<Qualifier, Integer> {
    boolean existsByNameIgnoreCaseAndType(String name, QualifierType type);
    Optional<Qualifier> findByNameAndType(String name, QualifierType type);
}
