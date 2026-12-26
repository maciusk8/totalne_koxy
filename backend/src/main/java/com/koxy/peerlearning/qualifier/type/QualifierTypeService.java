package com.koxy.peerlearning.qualifier.type;

import com.koxy.peerlearning.api.generated.model.AllQualifierTypesDto;
import com.koxy.peerlearning.api.generated.model.CreateQualifierForTypeRequest;
import com.koxy.peerlearning.api.generated.model.CreateQualifierTypeRequest;
import com.koxy.peerlearning.api.generated.model.QualifierTypeDto;
import com.koxy.peerlearning.exception.EntityAlreadyExistsException;
import com.koxy.peerlearning.qualifier.Qualifier;
import com.koxy.peerlearning.qualifier.QualifierRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QualifierTypeService {
    private final QualifierTypeRepository qualifierTypeRepository;

    private final QualifierRepository qualifierRepository;

    private final QualifierTypeMapper qualifierTypeMapper;

    public QualifierTypeService(QualifierTypeRepository qualifierTypeRepository,
                                QualifierRepository qualifierRepository,
                                QualifierTypeMapper qualifierTypeMapper) {
        this.qualifierTypeRepository = qualifierTypeRepository;
        this.qualifierRepository = qualifierRepository;
        this.qualifierTypeMapper = qualifierTypeMapper;
    }

    @Transactional
    public QualifierTypeDto save(CreateQualifierTypeRequest rq) {
        String name = rq.name().trim();
        if (qualifierTypeRepository.existsByNameIgnoreCase(name)) {
            throw new EntityAlreadyExistsException("QualifierType already exists");
        }
        return qualifierTypeMapper.toDTO(qualifierTypeRepository.save(new QualifierType(name)));
    }

    @Transactional(readOnly = true)
    public QualifierTypeDto get(long id) {
        return qualifierTypeRepository
                .findById(id)
                .map(qualifierTypeMapper::toDTO)
                .orElseThrow(() -> new EntityNotFoundException("QualifierType not found"));
    }

    @Transactional(readOnly = true)
    public AllQualifierTypesDto getAll() {
        return new AllQualifierTypesDto(
                qualifierTypeRepository
                        .findAll()
                        .stream()
                        .map(qualifierTypeMapper::toDTO)
                        .toList()
        );
    }

    @Transactional
    public QualifierTypeDto saveQualifier(long qualifierTypeId, CreateQualifierForTypeRequest rq) {
        String name = rq.name().trim();
        QualifierType type = qualifierTypeRepository
                .findById(qualifierTypeId)
                .orElseThrow(() -> new EntityNotFoundException("QualifierType not found"));

        if (qualifierRepository.existsByNameIgnoreCaseAndType(name, type)) {
            throw new EntityAlreadyExistsException("Qualifier already exists for this type");
        }

        Qualifier saved = qualifierRepository.save(new Qualifier(name, type));

        type.addQualifier(saved);

        return qualifierTypeMapper.toDTO(type);
    }
}
