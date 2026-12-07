
package com.lcudo03.medicalclinic.service;

import com.lcudo03.medicalclinic.dto.ChangePassword;
import com.lcudo03.medicalclinic.dto.CreatePatientDTO;
import com.lcudo03.medicalclinic.dto.PatientDTO;
import com.lcudo03.medicalclinic.dto.UpdatePatientDTO;
import com.lcudo03.medicalclinic.exception.PatientNotFoundException;
import com.lcudo03.medicalclinic.mapper.PatientMapper;
import com.lcudo03.medicalclinic.model.Patient;
import com.lcudo03.medicalclinic.model.User;
import com.lcudo03.medicalclinic.repository.PatientRepository;
import com.lcudo03.medicalclinic.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;
    private final PatientMapper patientMapper;

    @Transactional(readOnly = true)
    public List<PatientDTO> getPatients() {
        return patientMapper.toDTOList(patientRepository.findAll());
    }

    @Transactional(readOnly = true)
    public PatientDTO getPatient(String email) {
        return patientMapper.toDTO(findByEmail(email));
    }

    @Transactional
    public PatientDTO addPatient(CreatePatientDTO dto) {
        User user = userRepository.findById(dto.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (patientRepository.existsByUser_Id(user.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User already has a patient profile");
        }

        Patient patient = new Patient();
        patient.setUser(user);
        patient.setIdCardNo(dto.idCardNo());
        patient.setBirthday(dto.birthday());

        return patientMapper.toDTO(patientRepository.save(patient));
    }

    @Transactional
    public void removePatient(String email) {
        patientRepository.delete(findByEmail(email));
    }

    @Transactional
    public PatientDTO modifyPatient(String email, UpdatePatientDTO dto) {
        Patient patient = findByEmail(email);
        patientMapper.updatePatient(dto, patient);
        return patientMapper.toDTO(patientRepository.save(patient));
    }

    @Transactional
    public void changePassword(String email, ChangePassword request) {
        User user = findByEmail(email).getUser();

        if (!user.getPassword().equals(request.oldPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Incorrect old password");
        }

        user.setPassword(request.newPassword());
        userRepository.save(user);
    }

    private Patient findByEmail(String email) {
        return patientRepository.findByUser_Email(email)
                .orElseThrow(() -> new PatientNotFoundException(email));
    }
}
