package com.koxy.peerlearning.qualifier;

import com.koxy.peerlearning.qualifier.dto.CreateQualifierRequest;
import com.koxy.peerlearning.qualifier.dto.QualifierDTO;
import com.koxy.peerlearning.qualifier.type.QualifierType;
import com.koxy.peerlearning.qualifier.type.QualifierTypeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class QualifierService {
    private static final String UNKNOWN_QUALIFIER_TYPE_MESSAGE = "Unknown qualifier type: %s";

    private final QualifierRepository qualifierRepository;
    private final QualifierTypeRepository qualifierTypeRepository;

    public QualifierService(QualifierRepository qualifierRepository, QualifierTypeRepository qualifierTypeRepository) {
        this.qualifierRepository = qualifierRepository;
        this.qualifierTypeRepository = qualifierTypeRepository;
    }

    public List<QualifierDTO> getAll() {
        return qualifierRepository.findAll().stream().map(Qualifier::toDTO).toList();
    }

    @Transactional
    public QualifierDTO create(CreateQualifierRequest request) {
        QualifierType type = qualifierTypeRepository.findByName(request.type().trim().toUpperCase())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        UNKNOWN_QUALIFIER_TYPE_MESSAGE.formatted(request.type())
                ));

        String name = request.name().trim();
        return qualifierRepository.findByNameAndType(name, type)
                .orElseGet(() -> qualifierRepository.save(new Qualifier(name, type)))
                .toDTO();
    }
}
