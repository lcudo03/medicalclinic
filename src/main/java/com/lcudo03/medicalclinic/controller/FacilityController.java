package com.lcudo03.medicalclinic.controller;

import com.lcudo03.medicalclinic.dto.FacilityDTO;
import com.lcudo03.medicalclinic.dto.PageDTO;
import com.lcudo03.medicalclinic.service.FacilityService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/facilities")
public class FacilityController {

    private final FacilityService service;

    @Operation(summary = "Get facilities", description = "Returns a paginated list of all medical facilities")
    @GetMapping
    public PageDTO<FacilityDTO> getFacilities(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return PageDTO.from(service.getFacilities(page, size));
    }
}