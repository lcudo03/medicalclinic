package com.lcudo03.medicalclinic.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateAppointmentDTO(@NotNull LocalDateTime startAt, @NotNull LocalDateTime endAt) {
}
