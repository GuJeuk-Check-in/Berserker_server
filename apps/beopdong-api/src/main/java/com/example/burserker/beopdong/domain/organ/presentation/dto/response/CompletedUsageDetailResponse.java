package com.example.burserker.beopdong.domain.organ.presentation.dto.response;

import com.example.burserker.beopdong.domain.log.domain.PurposeLog;

import java.time.LocalDate;
import java.time.LocalTime;

public record CompletedUsageDetailResponse(
        Long id,
        String purpose,
        String name,
        Integer count,
        LocalDate visitDate,
        LocalTime startTime,
        LocalTime endTime,
        Integer seat,
        String usePurpose
) {
    public static CompletedUsageDetailResponse from(PurposeLog usage) {
        return new CompletedUsageDetailResponse(
                usage.getId(),
                usage.getPurpose().getPurposeName(),
                usage.getName(),
                usage.getCount(),
                usage.getStartAt().toLocalDate(),
                usage.getStartAt().toLocalTime().withNano(0),
                usage.getEndAt().toLocalTime().withNano(0),
                usage.getSeat(),
                usage.getUsePurpose()
        );
    }
}
