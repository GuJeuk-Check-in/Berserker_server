package com.example.burserker.beopdong.domain.purpose.service;

import com.example.burserker.beopdong.domain.purpose.domain.Purpose;
import com.example.burserker.beopdong.domain.purpose.domain.repository.PurposeRepository;
import com.example.burserker.beopdong.domain.purpose.facade.PurposeFacade;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.burserker.beopdong.domain.purpose.exception.PurposeNotModifiableException;

import com.example.burserker.beopdong.domain.log.domain.repository.VisitPurposeRepository;
import com.example.burserker.beopdong.domain.purpose.domain.repository.PurposeUsageRepository;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DeletePurposeService {

    private final PurposeRepository purposeRepository;
    private final PurposeFacade purposeFacade;
    private final VisitPurposeRepository visitPurposeRepository;
    private final PurposeUsageRepository purposeUsageRepository;

    @Transactional
    public void execute(Long organId, Long purposeId) {
        Purpose purpose = purposeFacade.getPurposeById(purposeId);

        if (purpose.isLocked()) {
            throw PurposeNotModifiableException.EXCEPTION;
        }

        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Seoul"));
        if (visitPurposeRepository.existsActivePurpose(purposeId, now.minusHours(3), now)
                || purposeUsageRepository.existsByPurposeIdAndCompletedFalseAndEndAtAfter(purposeId, now)) {
            throw PurposeNotModifiableException.IN_USE_EXCEPTION;
        }

        int purposeIndex = purpose.getPurposeIndex();

        purpose.markDeleted();

        List<Purpose> purposes =
                purposeRepository.findAllByOrganIdAndDeletedFalseAndPurposeIndexGreaterThan(
                        organId,
                        purposeIndex
                );

        for (Purpose p : purposes) {
            p.updatePurposeIndex(p.getPurposeIndex() - 1);
        }
    }
}