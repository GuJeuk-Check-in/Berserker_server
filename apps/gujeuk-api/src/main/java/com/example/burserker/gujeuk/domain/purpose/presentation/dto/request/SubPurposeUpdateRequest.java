package com.example.burserker.gujeuk.domain.purpose.presentation.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubPurposeUpdateRequest(
        @Size(min = 1, max = 30, message = "하위 방문목적은 1~30자로 입력해주세요.")
        @NotBlank(message = "하위 방문목적을 입력해주세요.")
        String subPurpose
) {
}
