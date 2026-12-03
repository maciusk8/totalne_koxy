package com.koxy.peerlearning.qualifier.type;

import org.springframework.data.repository.ListCrudRepository;

import java.util.Optional;

public interface QualifierTypeRepository extends ListCrudRepository<QualifierType, Long> {
    Optional<QualifierType> findByNameIgnoreCase(String name);
}
