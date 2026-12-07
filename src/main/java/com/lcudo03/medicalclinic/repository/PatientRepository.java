package com.lcudo03.medicalclinic.repository;

import com.lcudo03.medicalclinic.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, String> {
}

