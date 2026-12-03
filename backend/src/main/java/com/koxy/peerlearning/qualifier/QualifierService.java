package com.koxy.peerlearning.qualifier;

import com.koxy.peerlearning.qualifier.type.QualifierType;
import com.koxy.peerlearning.qualifier.type.QualifierTypeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class QualifierService {
    private final QualifierRepository qualifierRepository;
    private final QualifierTypeRepository qualifierTypeRepository;

    public QualifierService(
            QualifierRepository qualifierRepository,
            QualifierTypeRepository qualifierTypeRepository
    ) {
        this.qualifierRepository = qualifierRepository;
        this.qualifierTypeRepository = qualifierTypeRepository;
    }

    public List<Qualifier> findAll() {
        return this.qualifierRepository.findAll();
    }

    public List<Qualifier> findAllById(List<Long> ids) {
        return this.qualifierRepository.findAllById(ids);
    }

    public Qualifier createOrGet(String name, String typeName) {
        if (name == null || name.isBlank() || typeName == null || typeName.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Qualifier name and type are required");
        }
        String trimmed = name.trim();
        return this.qualifierRepository
                .findByNameIgnoreCaseAndType_NameIgnoreCase(trimmed, typeName)
                .orElseGet(() -> {
                    QualifierType type = this.qualifierTypeRepository
                            .findByNameIgnoreCase(typeName)
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown qualifier type: " + typeName));
                    return this.qualifierRepository.save(new Qualifier(trimmed, type));
                });
    }
}
