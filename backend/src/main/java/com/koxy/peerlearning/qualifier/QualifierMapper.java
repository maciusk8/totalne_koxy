package com.koxy.peerlearning.qualifier;

import com.koxy.peerlearning.api.generated.model.QualifierDto;
import com.koxy.peerlearning.qualifier.type.QualifierTypeMapper;
import org.springframework.stereotype.Component;

@Component
public class QualifierMapper {

    private final QualifierTypeMapper qualifierTypeMapper;

    public QualifierMapper(QualifierTypeMapper qualifierTypeMapper) {
        this.qualifierTypeMapper = qualifierTypeMapper;
    }

    public QualifierDto toDTO(Qualifier qualifier) {
        return new QualifierDto(
                qualifier.getId(),
                qualifier.getName(),
                qualifierTypeMapper.toDTO(qualifier.getType())
        );
    }
}
