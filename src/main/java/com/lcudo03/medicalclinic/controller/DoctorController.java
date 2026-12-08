package com.lcudo03.medicalclinic.controller;

import com.lcudo03.medicalclinic.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/doctors")
public class DoctorController {
    private final DoctorService service;

    @PostMapping("/{doctorId}/facilities/{facilityId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assignFacility(@PathVariable Long doctorId, @PathVariable Long facilityId) {
        service.assignFacility(doctorId, facilityId);
    }
}