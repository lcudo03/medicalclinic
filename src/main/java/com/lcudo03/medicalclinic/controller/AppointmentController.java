package com.lcudo03.medicalclinic.controller;

import com.lcudo03.medicalclinic.dto.*;
import com.lcudo03.medicalclinic.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService service;

    @Operation(summary = "Get appointments", description = "Returns informations about all appointments")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Appointments retrieved successfully")})
    @GetMapping("/appointments")
    public PageDTO<AppointmentDTO> getAppointments(@RequestParam int page, int size) {
        return PageDTO.from(service.getAppointments(page, size));
    }

    @Operation(summary = "Get appointment by ID", description = "Returns information about the appointment specified by it's ID")
    @GetMapping("/appointments/{id}")
    public AppointmentDTO getAppointment(@PathVariable Long id) {
        return service.getAppointment(id);
    }

    @Operation(summary = "Create appointment", description = "Creates a new appointment for the specified doctor")
    @PostMapping("/doctors/{doctorId}/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentDTO createAppointment(@PathVariable Long doctorId, @Valid @RequestBody CreateAppointmentDTO dto) {
        return service.createAppointment(doctorId, dto);
    }

    @Operation(summary = "Update appointment", description = "Updates the start and end time of an existing appointment")
    @PutMapping("/appointments/{id}")
    public AppointmentDTO updateAppointment(@PathVariable Long id, @Valid @RequestBody CreateAppointmentDTO dto) {
        return service.updateAppointment(id, dto);
    }

    @Operation(summary = "Delete appointment", description = "Deletes an appointment specified by its ID")
    @DeleteMapping("/appointments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAppointment(@PathVariable Long id) {
        service.deleteAppointment(id);
    }

    @Operation(summary = "Book appointment", description = "Books an available appointment for the specified patient")
    @PostMapping("/appointments/{id}/book")
    public AppointmentDTO bookAppointment(@PathVariable Long id, @Valid @RequestBody BookAppointmentDTO dto) {
        return service.bookAppointment(id, dto);
    }

}