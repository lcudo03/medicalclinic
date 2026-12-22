package com.lcudo03.medicalclinic.controller;

import com.lcudo03.medicalclinic.dto.*;
import com.lcudo03.medicalclinic.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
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

    @Operation(summary = "Get patients", description = "Returns informations about patients" )
    @GetMapping
    public PageDTO<PatientDTO> getPatients(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return PageDTO.from(service.getPatients(page, size));
    }

    @Operation(summary = "Get patient by email", description = "Returns information about the patient specified by their email")
    @GetMapping("/{email}")
    public PatientDTO getPatient(@PathVariable String email) {
        return service.getPatient(email);
    }

    @Operation(summary = "Create patient", description = "Creates a new patient using the provided personal information")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatientDTO addPatient(@Valid @RequestBody CreatePatientDTO dto) {
        return service.addPatient(dto);
    }

    @Operation(summary = "Update patient", description = "Updates the personal information of an existing patient")
    @PutMapping("/{email}")
    public PatientDTO modifyPatient(@PathVariable String email, @Valid @RequestBody UpdatePatientDTO dto) {
        return service.modifyPatient(email, dto);
    }

    @Operation(summary = "Delete patient", description = "Deletes the patient specified by their email")
    @DeleteMapping("/{email}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removePatient(@PathVariable String email) {
        service.removePatient(email);
    }

    @Operation(summary = "Change patient password", description = "Changes the password of the patient specified by their email")
    @PatchMapping("/{email}/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@PathVariable String email, @Valid @RequestBody ChangePassword request) {
        service.changePassword(email, request);
    }
}