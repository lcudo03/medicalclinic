
package com.lcudo03.medicalclinic.service;

import com.lcudo03.medicalclinic.model.Doctor;
import com.lcudo03.medicalclinic.model.Facility;
import com.lcudo03.medicalclinic.repository.DoctorRepository;
import com.lcudo03.medicalclinic.repository.FacilityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class DoctorService {
    private final DoctorRepository doctorRepository;
    private final FacilityRepository facilityRepository;

    @Transactional
    public void assignFacility(Long doctorId, Long facilityId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));
        Facility facility = facilityRepository.findById(facilityId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Facility not found"));
        doctor.addFacility(facility);
        doctorRepository.save(doctor);
    }
}