package com.lcudo03.medicalclinic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreatePatientDTO(
        @NotNull Long userId,
        @NotBlank String idCardNo,
        @NotNull LocalDate birthday
) {
}