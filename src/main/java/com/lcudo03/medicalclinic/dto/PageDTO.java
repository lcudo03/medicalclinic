package com.lcudo03.medicalclinic.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public record PageDTO<T>(List<T> content, int page, int size) {

    public static <T> PageDTO<T> from(Page<T> page) {
        return new PageDTO<>(page.getContent(), page.getNumber(), page.getSize());
    }
}