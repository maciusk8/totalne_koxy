package com.koxy.peerlearning.qualifier.type;

import com.koxy.peerlearning.api.generated.model.QualifierItemDto;
import com.koxy.peerlearning.api.generated.model.QualifierTypeDto;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class QualifierTypeMapper {

    public QualifierTypeDto toDTO(QualifierType type) {
        List<QualifierItemDto> items = type.getQualifiers() == null
                ? List.of()
                : type.getQualifiers().stream()
                        .map(q -> new QualifierItemDto(q.getId(), q.getName()))
                        .toList();
        return new QualifierTypeDto(type.getId(), type.getName(), items);
    }
}
