package com.example.burserker.gujeuk.domain.purpose.presentation.dto.response;

import com.example.burserker.gujeuk.domain.purpose.domain.Purpose;
import lombok.Builder;

import java.util.List;

@Builder
public record PurposeWithSubResponse(
        Long purposeId,
        String purpose,
        boolean subInclude,
        String description,
        List<SubPurposeResponse> subPurposes
) {
    public static PurposeWithSubResponse of(Purpose purpose, List<SubPurposeResponse> subPurposes) {
        return PurposeWithSubResponse.builder()
                .purposeId(purpose.getId())
                .purpose(purpose.getPurposeName())
                .subInclude(purpose.isSubInclude())
                .description(purpose.getDescription())
                .subPurposes(subPurposes)
                .build();
    }
}
