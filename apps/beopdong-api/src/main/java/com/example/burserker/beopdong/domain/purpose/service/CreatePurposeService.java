package com.example.burserker.beopdong.domain.purpose.service;

import com.example.burserker.beopdong.domain.organ.domain.Organ;
import com.example.burserker.beopdong.domain.organ.facade.OrganFacade;
import com.example.burserker.beopdong.domain.purpose.domain.Purpose;
import com.example.burserker.beopdong.domain.purpose.exception.PurposeAlreadyExistsException;
import com.example.burserker.beopdong.domain.purpose.domain.repository.PurposeRepository;
import com.example.burserker.beopdong.domain.purpose.presentation.dto.request.PurposeRequest;
import com.example.burserker.beopdong.domain.purpose.presentation.dto.response.PurposeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreatePurposeService {

    private final PurposeRepository purposeRepository;
    private final OrganFacade organFacade;

    @Transactional
    public PurposeResponse execute(Long organId, PurposeRequest request) {
        Organ organ = organFacade.getOrganWithLock(organId);
        String purposeName = request.purposeName().trim();
        if (purposeRepository.existsDuplicateName(organId, purposeName, null)) {
            throw PurposeAlreadyExistsException.EXCEPTION;
        }

        int purposeIndex =
                purposeRepository.findFirstByOrganIdAndDeletedFalseOrderByPurposeIndexDesc(organId)
                                .map(purpose -> purpose.getPurposeIndex() + 1)
                                        .orElse(1);

        Purpose purpose = purposeRepository.save(
                Purpose.builder()
                        .purposeName(purposeName)
                        .purposeIndex(purposeIndex)
                        .organ(organ)
                        .build()
        );
        return PurposeResponse.from(purpose);
    }
}