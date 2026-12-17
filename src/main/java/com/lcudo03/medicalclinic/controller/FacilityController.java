package com.lcudo03.medicalclinic.controller;

import com.lcudo03.medicalclinic.dto.FacilityDTO;
import com.lcudo03.medicalclinic.service.FacilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/facilities")
public class FacilityController {

    private final FacilityService service;

    @GetMapping
    public List<FacilityDTO> getFacilities() {
        return service.getFacilities();
    }
}