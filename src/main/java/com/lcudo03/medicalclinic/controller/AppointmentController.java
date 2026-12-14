package com.lcudo03.medicalclinic.controller;

import com.lcudo03.medicalclinic.dto.*;
import com.lcudo03.medicalclinic.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService service;

    @GetMapping("/appointments")
    public List<AppointmentDTO> getAppointments() {
        return service.getAppointments();
    }

    @GetMapping("/appointments/{id}")
    public AppointmentDTO getAppointment(@PathVariable Long id) {
        return service.getAppointment(id);
    }

    @PostMapping("/doctors/{doctorId}/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentDTO createAppointment(@PathVariable Long doctorId, @Valid @RequestBody CreateAppointmentDTO dto) {
        return service.createAppointment(doctorId, dto);
    }

    @PutMapping("/appointments/{id}")
    public AppointmentDTO updateAppointment(@PathVariable Long id, @Valid @RequestBody CreateAppointmentDTO dto) {
        return service.updateAppointment(id, dto);
    }

    @DeleteMapping("/appointments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAppointment(@PathVariable Long id) {
        service.deleteAppointment(id);
    }

    @PostMapping("/appointments/{id}/book")
    public AppointmentDTO bookAppointment(@PathVariable Long id, @Valid @RequestBody BookAppointmentDTO dto) {
        return service.bookAppointment(id, dto);
    }

    @GetMapping("/appointments")
    public List<AppointmentDTO> getAppointments(@RequestParam(required = false) Boolean available, @RequestParam(required = false) Long doctorId, @RequestParam(required = false) Long patientId) {
        return service.getAppointments(available, doctorId, patientId);
    }
}