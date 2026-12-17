package com.koxy.peerlearning.qualifier;

import com.koxy.peerlearning.qualifier.dto.QualifierDTO;
import com.koxy.peerlearning.qualifier.type.QualifierTypeMapper;
import org.springframework.stereotype.Component;

@Component
public class QualifierMapper {

    private final QualifierTypeMapper qualifierTypeMapper;

    public QualifierMapper(QualifierTypeMapper qualifierTypeMapper) {
        this.qualifierTypeMapper = qualifierTypeMapper;
    }

    public QualifierDTO toDTO(Qualifier qualifier) {
        return new QualifierDTO(
                qualifier.getId(),
                qualifier.getName(),
                qualifierTypeMapper.toDTO(qualifier.getType())
        );
    }
}
