package com.example.burserker.beopdong.domain.purpose.presentation.dto.response;

import com.example.burserker.beopdong.domain.purpose.domain.PcSeatPolicy;

import java.util.List;

public record PurposeListResponse(
        List<PurposeResponse> purposes,
        List<Integer> disabled
) {
    public static PurposeListResponse from(List<PurposeResponse> purposes) {
        return new PurposeListResponse(purposes, PcSeatPolicy.getDisabledSeats());
    }
}
