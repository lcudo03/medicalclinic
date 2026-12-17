package com.lcudo03.medicalclinic;

import com.lcudo03.medicalclinic.dto.*;
import com.lcudo03.medicalclinic.exception.PatientNotFoundException;
import com.lcudo03.medicalclinic.service.PatientService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:medicalclinic_test")
@AutoConfigureMockMvc
class PatientControllerTest {

    @MockitoBean
    private PatientService service;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getPatients_DataCorrect_PatientsReturned() throws Exception {
        // given
        PatientDTO patient1 = new PatientDTO("jan@gmail.com", "ABC123", "Jan", "Kowalski", "123456789", LocalDate.of(2000, 1, 1));
        PatientDTO patient2 = new PatientDTO("anna@gmail.com", "DEF456", "Anna", "Nowak", "987654321", LocalDate.of(2001, 2, 2));
        when(service.getPatients(0, 10)).thenReturn(new PageImpl<>(List.of(patient1, patient2), PageRequest.of(0, 10), 2));

        // when and then
        mockMvc.perform(get("/patients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].firstName").value("Jan"))
                .andExpect(jsonPath("$.content[1].firstName").value("Anna"))
                .andExpect(jsonPath("$.content[0].password").doesNotExist())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10));
    }

    @Test
    void getPatient_PatientExists_PatientReturned() throws Exception {
        // given
        String email = "jan@gmail.com";
        PatientDTO patient = new PatientDTO(email, "ABC123", "Jan", "Kowalski", "123456789", LocalDate.of(2000, 1, 1));
        when(service.getPatient(email)).thenReturn(patient);

        // when and then
        mockMvc.perform(get("/patients/{email}", email))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.firstName").value("Jan"))
                .andExpect(jsonPath("$.lastName").value("Kowalski"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void addPatient_ValidData_PatientCreated() throws Exception {
        // given
        CreatePatientDTO request = new CreatePatientDTO(1L, "ABC123", LocalDate.of(2000, 1, 1));
        PatientDTO response = new PatientDTO("jan@gmail.com", "ABC123", "Jan", "Kowalski", "123456789", LocalDate.of(2000, 1, 1));
        when(service.addPatient(request)).thenReturn(response);

        // when and then
        mockMvc.perform(post("/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("jan@gmail.com"))
                .andExpect(jsonPath("$.idCardNo").value("ABC123"))
                .andExpect(jsonPath("$.firstName").value("Jan"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void modifyPatient_ValidData_PatientUpdated() throws Exception {
        // given
        String email = "jan@gmail.com";
        UpdatePatientDTO request = new UpdatePatientDTO("XYZ789", LocalDate.of(1999, 5, 15));
        PatientDTO response = new PatientDTO(email, "XYZ789", "Jan", "Kowalski", "123456789", LocalDate.of(1999, 5, 15));
        when(service.modifyPatient(email, request)).thenReturn(response);

        // when and then
        mockMvc.perform(put("/patients/{email}", email)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.firstName").value("Jan"))
                .andExpect(jsonPath("$.lastName").value("Kowalski"))
                .andExpect(jsonPath("$.idCardNo").value("XYZ789"))
                .andExpect(jsonPath("$.birthday").value("1999-05-15"));
    }

    @Test
    void removePatient_PatientExists_PatientRemoved() throws Exception {
        // given
        String email = "jan@gmail.com";

        // when and then
        mockMvc.perform(delete("/patients/{email}", email))
                .andExpect(status().isNoContent());
        verify(service).removePatient(email);
    }

    @Test
    void changePassword_ValidData_PasswordChanged() throws Exception {
        // given
        String email = "jan@gmail.com";
        ChangePassword request = new ChangePassword("password123", "newPassword123");

        // when and then
        mockMvc.perform(patch("/patients/{email}/password", email)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNoContent());
        verify(service).changePassword(email, request);
    }

    @Test
    void getPatient_PatientNotFound_NotFoundReturned() throws Exception {
        // given
        String email = "unknown@gmail.com";
        when(service.getPatient(email)).thenThrow(new PatientNotFoundException(email));

        // when and then
        mockMvc.perform(get("/patients/{email}", email))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void addPatient_UserAlreadyHasPatient_ConflictReturned() throws Exception {
        // given
        CreatePatientDTO request = new CreatePatientDTO(1L, "ABC123", LocalDate.of(2000, 1, 1));
        when(service.addPatient(request)).thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "User already has a patient profile"));

        // when and then
        mockMvc.perform(post("/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void addPatient_InvalidData_BadRequestReturned() throws Exception {
        // given
        CreatePatientDTO request = new CreatePatientDTO(null, "ABC123", LocalDate.of(2000, 1, 1));

        // when and then
        mockMvc.perform(post("/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
        verify(service, never()).addPatient(any(CreatePatientDTO.class));
    }
}