package com.lcudo03.medicalclinic.dto;

import java.time.LocalDateTime;

public record AppointmentDTO(Long id, LocalDateTime startAt, LocalDateTime endAt, Long doctorId, Long patientId) {
}