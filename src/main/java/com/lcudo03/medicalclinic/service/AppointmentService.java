package com.lcudo03.medicalclinic.service;

import com.lcudo03.medicalclinic.exception.*;
import com.lcudo03.medicalclinic.dto.*;
import com.lcudo03.medicalclinic.model.*;
import com.lcudo03.medicalclinic.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public List<AppointmentDTO> getAppointments() {
        return appointmentRepository.findAll().stream().map(this::toDTO).toList();
    }

    public AppointmentDTO getAppointment(Long id) {
        return toDTO(findAppointment(id));
    }

    public AppointmentDTO createAppointment(Long doctorId, CreateAppointmentDTO dto) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));
        checkTime(doctorId, null, dto.startAt(), dto.endAt());
        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setStartAt(dto.startAt());
        appointment.setEndAt(dto.endAt());
        return toDTO(appointmentRepository.save(appointment));
    }

    public AppointmentDTO updateAppointment(Long id, CreateAppointmentDTO dto) {
        Appointment appointment = findAppointment(id);
        checkTime(appointment.getDoctor().getId(), id, dto.startAt(), dto.endAt());
        appointment.setStartAt(dto.startAt());
        appointment.setEndAt(dto.endAt());
        return toDTO(appointmentRepository.save(appointment));
    }

    public void deleteAppointment(Long id) {
        appointmentRepository.delete(findAppointment(id));
    }

    public List<AppointmentDTO> getAvailableAppointments(Long doctorId) {
        return appointmentRepository.findByDoctor_Id(doctorId).stream()
                .filter(a -> a.getPatient() == null && a.getStartAt().isAfter(now()))
                .map(this::toDTO).toList();
    }

    public AppointmentDTO bookAppointment(Long id, BookAppointmentDTO dto) {
        Appointment appointment = findAppointment(id);
        if (appointment.getPatient() != null || !appointment.getStartAt().isAfter(now())) {
            throw new AppointmentConflictException("Appointment unavailable");
        }
        Patient patient = patientRepository.findById(dto.patientId())
                .orElseThrow(() -> new PatientNotFoundException(dto.patientId()));
        appointment.setPatient(patient);
        return toDTO(appointmentRepository.save(appointment));
    }

    public List<AppointmentDTO> getPatientAppointments(Long patientId) {
        if (!patientRepository.existsById(patientId)) {
            throw new PatientNotFoundException(patientId);
        }
        return appointmentRepository.findByPatient_Id(patientId).stream().map(this::toDTO).toList();
    }

    private Appointment findAppointment(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new AppointmentNotFoundException(id));
    }

    private void checkTime(Long doctorId, Long ignoredId, LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !start.isAfter(now()) || !end.isAfter(start)) {
            throw new InvalidAppointmentTimeException();
        }
        boolean taken = appointmentRepository.findByDoctor_Id(doctorId).stream()
                .anyMatch(a -> !a.getId().equals(ignoredId)
                        && a.getStartAt().isBefore(end)
                        && a.getEndAt().isAfter(start));
        if (taken) {
            throw new AppointmentConflictException("Appointment time already taken");
        }
    }

    private LocalDateTime now() {
        return LocalDateTime.now(ZoneId.of("Europe/Warsaw"));
    }

    private AppointmentDTO toDTO(Appointment a) {
        Long patientId = a.getPatient() == null ? null : a.getPatient().getId();
        return new AppointmentDTO(a.getId(), a.getStartAt(), a.getEndAt(), a.getDoctor().getId(), patientId);
    }
}