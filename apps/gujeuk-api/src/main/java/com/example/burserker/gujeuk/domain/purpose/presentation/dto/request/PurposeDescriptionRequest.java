package com.example.burserker.gujeuk.domain.purpose.presentation.dto.request;

import jakarta.validation.constraints.Size;

public record PurposeDescriptionRequest(
        @Size(max = 100, message = "방문목적 설명은 100자 이하로 입력해주세요.")
        String description
) {
}
