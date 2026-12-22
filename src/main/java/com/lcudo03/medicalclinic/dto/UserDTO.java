package com.lcudo03.medicalclinic.dto;

public record UserDTO(
        Long id,
        String email,
        String firstName,
        String lastName,
        String phoneNumber
) {
}