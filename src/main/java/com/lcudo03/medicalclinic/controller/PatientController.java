package com.lcudo03.medicalclinic.controller;

import com.lcudo03.medicalclinic.dto.*;
import com.lcudo03.medicalclinic.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/patients")
public class PatientController {

    private final PatientService service;

    @GetMapping
    public PageDTO<PatientDTO> getPatients(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return PageDTO.from(service.getPatients(page, size));
    }

    @GetMapping("/{email}")
    public PatientDTO getPatient(@PathVariable String email) {
        return service.getPatient(email);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatientDTO addPatient(@Valid @RequestBody CreatePatientDTO dto) {
        return service.addPatient(dto);
    }

    @PutMapping("/{email}")
    public PatientDTO modifyPatient(@PathVariable String email, @Valid @RequestBody UpdatePatientDTO dto) {
        return service.modifyPatient(email, dto);
    }

    @DeleteMapping("/{email}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removePatient(@PathVariable String email) {
        service.removePatient(email);
    }

    @PatchMapping("/{email}/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@PathVariable String email, @Valid @RequestBody ChangePassword request) {
        service.changePassword(email, request);
    }
}