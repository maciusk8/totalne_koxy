package com.koxy.peerlearning.qualifier.type;

import com.koxy.peerlearning.qualifier.type.dto.QualifierTypeDTO;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class QualifierTypeMapper {

    public QualifierTypeDTO toDTO(QualifierType type) {
        List<QualifierTypeDTO.QualifierItem> items = type.getQualifiers() == null
                ? List.of()
                : type.getQualifiers().stream()
                        .map(q -> new QualifierTypeDTO.QualifierItem(q.getId(), q.getName()))
                        .toList();
        return new QualifierTypeDTO(type.getId(), type.getName(), items);
    }
}
