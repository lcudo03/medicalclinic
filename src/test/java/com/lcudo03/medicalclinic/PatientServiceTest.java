package com.lcudo03.medicalclinic;

import com.lcudo03.medicalclinic.dto.*;
import com.lcudo03.medicalclinic.exception.PatientNotFoundException;
import com.lcudo03.medicalclinic.mapper.PatientMapper;
import com.lcudo03.medicalclinic.model.Patient;
import com.lcudo03.medicalclinic.model.User;
import com.lcudo03.medicalclinic.repository.PatientRepository;
import com.lcudo03.medicalclinic.repository.UserRepository;
import com.lcudo03.medicalclinic.service.PatientService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

public class PatientServiceTest {
    PatientService patientService;
    PatientRepository patientRepository;
    UserRepository userRepository;
    PatientMapper patientMapper;

    @BeforeEach
    void setup() {
        patientRepository = Mockito.mock(PatientRepository.class);
        userRepository = Mockito.mock(UserRepository.class);
        patientMapper = Mappers.getMapper(PatientMapper.class);
        patientService = new PatientService(patientRepository, userRepository, patientMapper);
    }

    @Test
    void getPatients_DataCorrect_PatientsReturned() {
        // given
        Patient patient1 = createPatient(createUser(1L, "jan@gmail.com", "Jan", "Nowacki"));
        Patient patient2 = createPatient(createUser(2L, "anna@gmail.com", "Anna", "Nowak"));
        when(patientRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(patient1, patient2)));

        // when
        Page<PatientDTO> page = patientService.getPatients(0, 10);
        List<PatientDTO> result = page.getContent();

        // then
        Assertions.assertAll(
                () -> Assertions.assertEquals(2, result.size()),
                () -> Assertions.assertEquals("jan@gmail.com", result.get(0).email()),
                () -> Assertions.assertEquals("Jan", result.get(0).firstName()),
                () -> Assertions.assertEquals("Nowacki", result.get(0).lastName()),
                () -> Assertions.assertEquals("anna@gmail.com", result.get(1).email()),
                () -> Assertions.assertEquals("Anna", result.get(1).firstName()),
                () -> Assertions.assertEquals("Nowak", result.get(1).lastName())
        );
    }

    @Test
    void getPatient_PatientExists_PatientReturned() {
        // given
        String email = "jan@gmail.com";
        Patient patient = createPatient(createUser(1L, email, "Jan", "Kowalski"));
        when(patientRepository.findByUser_Email(email)).thenReturn(Optional.of(patient));

        // when
        PatientDTO result = patientService.getPatient(email);

        // then
        Assertions.assertAll(
                () -> Assertions.assertEquals(email, result.email()),
                () -> Assertions.assertEquals("ABC123", result.idCardNo()),
                () -> Assertions.assertEquals("Jan", result.firstName()),
                () -> Assertions.assertEquals("Kowalski", result.lastName()),
                () -> Assertions.assertEquals(LocalDate.of(2000, 1, 1), result.birthday())
        );
    }

    @Test
    void addPatient_ValidData_PatientAdded() {
        // given
        User user = createUser(1L, "jan@gmail.com", "Jan", "Kowalski");
        CreatePatientDTO dto = new CreatePatientDTO(1L, "ABC123", LocalDate.of(2000, 1, 1));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(patientRepository.existsByUser_Id(1L)).thenReturn(false);
        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        PatientDTO result = patientService.addPatient(dto);

        // then
        Assertions.assertAll(
                () -> Assertions.assertEquals("jan@gmail.com", result.email()),
                () -> Assertions.assertEquals("ABC123", result.idCardNo()),
                () -> Assertions.assertEquals("Jan", result.firstName()),
                () -> Assertions.assertEquals("Kowalski", result.lastName())
        );
        verify(patientRepository).save(any(Patient.class));
    }

    @Test
    void modifyPatient_ValidData_PatientUpdated() {
        // given
        String email = "jan@gmail.com";
        Patient patient = createPatient(createUser(1L, email, "Jan", "Kowalski"));
        UpdatePatientDTO dto = new UpdatePatientDTO("XYZ789", LocalDate.of(1999, 5, 15));
        when(patientRepository.findByUser_Email(email)).thenReturn(Optional.of(patient));
        when(patientRepository.save(patient)).thenReturn(patient);

        // when
        PatientDTO result = patientService.modifyPatient(email, dto);

        // then
        Assertions.assertAll(
                () -> Assertions.assertEquals(email, result.email()),
                () -> Assertions.assertEquals("XYZ789", result.idCardNo()),
                () -> Assertions.assertEquals(LocalDate.of(1999, 5, 15), result.birthday()),
                () -> Assertions.assertEquals("Jan", result.firstName())
        );
        verify(patientRepository).save(patient);
    }

    @Test
    void removePatient_PatientExists_PatientRemoved() {
        // given
        String email = "grzegorz@gmail.com";
        Patient patient = createPatient(createUser(1L, email, "Grzegorz", "Kowalski"));
        when(patientRepository.findByUser_Email(email)).thenReturn(Optional.of(patient));

        // when
        patientService.removePatient(email);

        // then
        verify(patientRepository).delete(patient);
    }

    @Test
    void changePassword_PatientExists_PasswordChanged() {
        // given
        String email = "grzegorz@gmail.com";
        User user = createUser(1L, email, "Grzegorz", "Kowalski");
        Patient patient = createPatient(user);
        ChangePassword request = new ChangePassword("password123", "newPassword123");
        when(patientRepository.findByUser_Email(email)).thenReturn(Optional.of(patient));

        // when
        patientService.changePassword(email, request);

        // then
        Assertions.assertEquals("newPassword123", user.getPassword());
        verify(userRepository).save(user);
    }

    @Test
    void getPatient_PatientNotFound_ExceptionThrown() {
        // given
        String email = "undefined@gmail.com";
        when(patientRepository.findByUser_Email(email)).thenReturn(Optional.empty());

        // when
        PatientNotFoundException exception = Assertions.assertThrows(PatientNotFoundException.class, () -> patientService.getPatient(email));

        // then
        Assertions.assertEquals("Patient with email " + email + " not found", exception.getMessage());
    }

    @Test
    void addPatient_UserAlreadyHasPatient_ExceptionThrown() {
        // given
        User user = createUser(1L, "grzegorz@gmail.com", "Grzegorz", "Kowalski");
        CreatePatientDTO dto = new CreatePatientDTO(1L, "ABC123", LocalDate.of(2000, 1, 1));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(patientRepository.existsByUser_Id(1L)).thenReturn(true);

        // when
        ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class, () -> patientService.addPatient(dto));

        // then
        Assertions.assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    void addPatient_UserNotFound_ExceptionThrown() {
        // given
        CreatePatientDTO dto = new CreatePatientDTO(99L, "ABC123", LocalDate.of(2000, 1, 1));
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // when
        ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class, () -> patientService.addPatient(dto));

        // then
        Assertions.assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    void removePatient_PatientNotFound_ExceptionThrown() {
        // given
        String email = "unknown@gmail.com";
        when(patientRepository.findByUser_Email(email)).thenReturn(Optional.empty());

        // when
        PatientNotFoundException exception = Assertions.assertThrows(PatientNotFoundException.class, () -> patientService.removePatient(email));

        // then
        Assertions.assertEquals("Patient with email " + email + " not found", exception.getMessage());
        verify(patientRepository, never()).delete(any(Patient.class));
    }

    @Test
    void modifyPatient_PatientNotFound_ExceptionThrown() {
        // given
        String email = "unknown@gmail.com";
        UpdatePatientDTO dto = new UpdatePatientDTO("XYZ789", LocalDate.of(1999, 5, 15));
        when(patientRepository.findByUser_Email(email)).thenReturn(Optional.empty());

        // when
        PatientNotFoundException exception = Assertions.assertThrows(PatientNotFoundException.class, () -> patientService.modifyPatient(email, dto));

        // then
        Assertions.assertEquals("Patient with email " + email + " not found", exception.getMessage());
        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    void changePassword_PatientNotFound_ExceptionThrown() {
        // given
        String email = "unknown@gmail.com";
        ChangePassword request = new ChangePassword("password123", "newPassword123");
        when(patientRepository.findByUser_Email(email)).thenReturn(Optional.empty());

        // when
        PatientNotFoundException exception = Assertions.assertThrows(PatientNotFoundException.class, () -> patientService.changePassword(email, request));

        // then
        Assertions.assertEquals("Patient with email " + email + " not found", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void changePassword_IncorrectOldPassword_ExceptionThrown() {
        // given
        String email = "jan@gmail.com";
        User user = createUser(1L, email, "Jan", "Kowalski");
        Patient patient = createPatient(user);
        ChangePassword request = new ChangePassword("wrongPassword", "newPassword123");
        when(patientRepository.findByUser_Email(email)).thenReturn(Optional.of(patient));

        // when
        ResponseStatusException exception = Assertions.assertThrows(ResponseStatusException.class, () -> patientService.changePassword(email, request));

        // then
        Assertions.assertAll(
                () -> Assertions.assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode()),
                () -> Assertions.assertEquals("password123", user.getPassword())
        );
        verify(userRepository, never()).save(any(User.class));
    }

    private User createUser(Long id, String email, String firstName, String lastName) {
        User user = new User();
        user.setId(id);
        user.setEmail(email);
        user.setPassword("password123");
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPhoneNumber("123456789");
        return user;
    }

    private Patient createPatient(User user) {
        Patient patient = new Patient();
        patient.setUser(user);
        patient.setIdCardNo("ABC123");
        patient.setBirthday(LocalDate.of(2000, 1, 1));
        return patient;
    }
}