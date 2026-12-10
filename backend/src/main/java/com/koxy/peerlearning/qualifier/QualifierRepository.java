package com.koxy.peerlearning.qualifier;

import com.koxy.peerlearning.qualifier.type.QualifierType;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QualifierRepository extends ListCrudRepository<Qualifier, Long> {
    boolean existsByNameIgnoreCaseAndType(String name, QualifierType type);
}
