package com.koxy.peerlearning.qualifier.type.dto;

import jakarta.validation.constraints.NotBlank;
//these records are temporary we will add smth to automate dto generation

public record PostQualifierToQualifiersTypesRq(
        @NotBlank
        String name
) {
        @Override
        public String name() {
                return name.trim();
        }
}
