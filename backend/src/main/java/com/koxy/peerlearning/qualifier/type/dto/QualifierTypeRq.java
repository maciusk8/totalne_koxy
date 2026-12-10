package com.koxy.peerlearning.qualifier.type.dto;

import jakarta.validation.constraints.NotBlank;

public record QualifierTypeRq(
        @NotBlank
        String name
) {
    @Override
    public String name() {
        return name.trim();
    }

}
