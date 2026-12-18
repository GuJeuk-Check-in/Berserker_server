package com.example.burserker.gujeuk.domain.purpose.presentation.dto.response;

import com.example.burserker.gujeuk.domain.purpose.domain.Purpose;
import lombok.Builder;

@Builder
public record PurposeResponse(
        Long id,
        String purpose,
        boolean subInclude,
        String description
) {
    public static PurposeResponse from(Purpose purpose) {
        return PurposeResponse.builder()
                .id(purpose.getId())
                .purpose(purpose.getPurposeName())
                .subInclude(purpose.isSubInclude())
                .description(purpose.getDescription())
                .build();
    }
}
