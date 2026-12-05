package com.example.burserker.beopdong.domain.log.presentation.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record OrganLogListResponse(
        List<LogPreview> content,
        PageableResponse pageable,
        long totalElements,
        int totalPages,
        boolean last
) {
    public record LogPreview(Long id, String name, LocalDate visitDate,
                             @JsonFormat(pattern = "HH:mm") LocalTime visitTime,
                             List<Long> purpose, boolean checkedOut) {
    }

    public record PageableResponse(int pageNumber, int pageSize) {
    }
}
