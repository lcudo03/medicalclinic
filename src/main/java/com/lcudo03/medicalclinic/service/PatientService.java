package com.lcudo03.medicalclinic.service;

import com.lcudo03.medicalclinic.dto.ChangePassword;
import com.lcudo03.medicalclinic.dto.CreatePatientDTO;
import com.lcudo03.medicalclinic.dto.PatientDTO;
import com.lcudo03.medicalclinic.dto.UpdatePatientDTO;
import com.lcudo03.medicalclinic.exception.PatientAlreadyExistsException;
import com.lcudo03.medicalclinic.exception.PatientNotFoundException;
import com.lcudo03.medicalclinic.mapper.PatientMapper;
import com.lcudo03.medicalclinic.model.Patient;
import com.lcudo03.medicalclinic.repository.PatientRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientService {
    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;

    @Transactional
    public List<PatientDTO> getPatients() {
        return patientMapper.toDTOList(patientRepository.findAll());
    }

    @Transactional
    public PatientDTO getPatient(String email) {
        return patientMapper.toDTO(findByEmail(email));
    }

    @Transactional
    public PatientDTO addPatient(CreatePatientDTO dto) {
        Patient patient = patientMapper.toPatient(dto);
        if (patientRepository.findById(patient.getEmail()).isPresent()) {
            throw new PatientAlreadyExistsException(patient.getEmail());
        }
        Patient savedPatient = patientRepository.save(patient);
        return patientMapper.toDTO(savedPatient);
    }

    @Transactional
    public void removePatient(String email) {
        patientRepository.delete(findByEmail(email));
    }

    @Transactional
    public PatientDTO modifyPatient(String email, UpdatePatientDTO dto) {
        Patient patient = findByEmail(email);
        patientMapper.updatePatient(dto, patient);
        return patientMapper.toDTO(patient);
    }

    @Transactional
    public void changePassword(String email, ChangePassword request) {
        Patient patient = findByEmail(email);
        patient.setPassword(request.newPassword());
        patientRepository.save(patient);

    }

    private Patient findByEmail(String email) {
        return patientRepository.findById(email)
                .orElseThrow(() -> new PatientNotFoundException(email));
    }

}