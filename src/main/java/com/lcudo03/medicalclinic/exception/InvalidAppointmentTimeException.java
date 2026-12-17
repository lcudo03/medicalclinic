package com.lcudo03.medicalclinic.exception;

import org.springframework.http.HttpStatus;

public class InvalidAppointmentTimeException extends MedicalClinicException {

    public InvalidAppointmentTimeException() {
        super("Invalid appointment time", HttpStatus.BAD_REQUEST);
    }
}