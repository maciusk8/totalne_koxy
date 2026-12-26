package com.koxy.peerlearning.qualifier;

import com.koxy.peerlearning.api.generated.model.QualifierDto;
import com.koxy.peerlearning.qualifier.type.QualifierTypeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QualifierService {
    private static final String UNKNOWN_QUALIFIER_TYPE_MESSAGE = "Unknown qualifier type: %s";

    private final QualifierRepository qualifierRepository;
    private final QualifierTypeRepository qualifierTypeRepository;
    private final QualifierMapper qualifierMapper;

    public QualifierService(
            QualifierRepository qualifierRepository,
            QualifierTypeRepository qualifierTypeRepository,
            QualifierMapper qualifierMapper
    ) {
        this.qualifierRepository = qualifierRepository;
        this.qualifierTypeRepository = qualifierTypeRepository;
        this.qualifierMapper = qualifierMapper;
    }

    public List<QualifierDto> getAll() {
        return qualifierRepository.findAll().stream().map(qualifierMapper::toDTO).toList();
    }
}
