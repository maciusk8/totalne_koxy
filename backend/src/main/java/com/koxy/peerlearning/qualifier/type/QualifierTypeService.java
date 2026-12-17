package com.koxy.peerlearning.qualifier.type;

import com.koxy.peerlearning.exception.EntityAlreadyExistsException;
import com.koxy.peerlearning.qualifier.Qualifier;
import com.koxy.peerlearning.qualifier.QualifierRepository;
import com.koxy.peerlearning.qualifier.type.dto.AllQualifierTypesDTO;
import com.koxy.peerlearning.qualifier.type.dto.PostQualifierToQualifiersTypesRq;
import com.koxy.peerlearning.qualifier.type.dto.QualifierTypeDTO;
import com.koxy.peerlearning.qualifier.type.dto.QualifierTypeRq;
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
    public QualifierTypeDTO save(QualifierTypeRq rq) {
        if (qualifierTypeRepository.existsByNameIgnoreCase(rq.name())) {
            throw new EntityAlreadyExistsException("QualifierType already exists");
        }
        return qualifierTypeMapper.toDTO(qualifierTypeRepository.save(new QualifierType(rq.name())));
    }

    @Transactional(readOnly = true)
    public QualifierTypeDTO get(long id) {
        return qualifierTypeRepository
                .findById(id)
                .map(qualifierTypeMapper::toDTO)
                .orElseThrow(() -> new EntityNotFoundException("QualifierType not found"));
    }

    @Transactional(readOnly = true)
    public AllQualifierTypesDTO getAll() {
        return new AllQualifierTypesDTO(
                qualifierTypeRepository
                        .findAll()
                        .stream()
                        .map(qualifierTypeMapper::toDTO)
                        .toList()
        );
    }
    @Transactional
    public QualifierTypeDTO saveQualifier(long qualifierTypeId, PostQualifierToQualifiersTypesRq rq) {
        QualifierType type = qualifierTypeRepository
                .findById(qualifierTypeId)
                .orElseThrow(() -> new EntityNotFoundException("QualifierType not found"));

        if (qualifierRepository.existsByNameIgnoreCaseAndType(rq.name(), type)) {
            throw new EntityAlreadyExistsException("Qualifier already exists for this type");
        }

        Qualifier saved = qualifierRepository.save(new Qualifier(rq.name(), type));

        type.addQualifier(saved);

        return qualifierTypeMapper.toDTO(type);
    }
}
