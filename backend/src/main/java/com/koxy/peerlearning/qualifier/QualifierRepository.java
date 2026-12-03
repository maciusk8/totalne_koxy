package com.koxy.peerlearning.qualifier;

import org.springframework.data.repository.ListCrudRepository;

import java.util.Optional;

public interface QualifierRepository extends ListCrudRepository<Qualifier, Long> {
    Optional<Qualifier> findByNameIgnoreCaseAndType_NameIgnoreCase(String name, String typeName);
}
