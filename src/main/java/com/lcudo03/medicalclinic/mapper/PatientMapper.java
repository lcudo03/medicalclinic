
package com.lcudo03.medicalclinic.mapper;

import com.lcudo03.medicalclinic.dto.*;
import com.lcudo03.medicalclinic.model.Patient;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PatientMapper {

    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    @Mapping(target = "phoneNumber", source = "user.phoneNumber")

    PatientDTO toDTO(Patient patient);
    List<PatientDTO> toDTOList(List<Patient> patients);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    void updatePatient(UpdatePatientDTO dto, @MappingTarget Patient patient);
}
