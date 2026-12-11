package com.example.taxifleet.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;

/** Format standard des listes paginées renvoyées par l'API. */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages) {

    public static <T> PageResponse<T> of(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
