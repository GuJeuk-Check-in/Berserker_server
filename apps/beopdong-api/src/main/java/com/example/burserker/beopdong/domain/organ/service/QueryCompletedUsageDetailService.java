package com.example.burserker.beopdong.domain.organ.service;

import com.example.burserker.beopdong.domain.log.domain.PurposeLog;
import com.example.burserker.beopdong.domain.log.domain.enums.PurposeState;
import com.example.burserker.beopdong.domain.log.domain.repository.PurposeLogRepository;
import com.example.burserker.beopdong.domain.log.exception.PurposeLogNotFoundException;
import com.example.burserker.beopdong.domain.organ.presentation.dto.response.CompletedUsageDetailResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class QueryCompletedUsageDetailService {
    private final PurposeLogRepository purposeLogRepository;

    @Transactional(readOnly = true)
    public CompletedUsageDetailResponse execute(Long id) {
        PurposeLog usage = purposeLogRepository.findById(id)
                .filter(record -> record.getPurposeState() == PurposeState.SUCCESS)
                .orElseThrow(() -> PurposeLogNotFoundException.EXCEPTION);
        return CompletedUsageDetailResponse.from(usage);
    }
}
