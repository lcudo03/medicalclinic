package com.lcudo03.medicalclinic.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateUserDTO(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank String phoneNumber
) {
}