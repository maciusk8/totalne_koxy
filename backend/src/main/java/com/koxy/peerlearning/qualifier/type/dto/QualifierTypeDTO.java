package com.koxy.peerlearning.qualifier.type.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record QualifierTypeDTO(
        @Positive
        long id,
        @NotBlank
        String name,
        List<QualifierItem> qualifiers
) {
    public record QualifierItem(
            long id,
            String name
    ) {
    }
}
