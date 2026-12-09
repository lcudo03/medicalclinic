package com.lcudo03.medicalclinic.dto;

import jakarta.validation.constraints.NotNull;

public record BookAppointmentDTO(@NotNull Long patientId) {
}