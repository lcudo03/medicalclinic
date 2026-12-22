package com.lcudo03.medicalclinic.dto;

public record FacilityDTO(
        Long id,
        String name,
        String city,
        String postalCode,
        String street,
        String buildingNumber
) {
}
