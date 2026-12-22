
package com.lcudo03.medicalclinic.service;

import com.lcudo03.medicalclinic.dto.FacilityDTO;
import com.lcudo03.medicalclinic.model.Facility;
import com.lcudo03.medicalclinic.repository.FacilityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class FacilityService {
    private final FacilityRepository facilityRepository;

    @Transactional(readOnly = true)
    public Page<FacilityDTO> getFacilities(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return facilityRepository.findAll(pageable).map(this::toDTO);
    }

    private FacilityDTO toDTO(Facility facility) {
        return new FacilityDTO(
                facility.getId(),
                facility.getName(),
                facility.getCity(),
                facility.getPostalCode(),
                facility.getStreet(),
                facility.getBuildingNumber()
        );
    }
}
