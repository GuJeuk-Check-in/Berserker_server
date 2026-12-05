package com.example.burserker.beopdong.domain.purpose.service;

import com.example.burserker.beopdong.domain.purpose.domain.Purpose;
import com.example.burserker.beopdong.domain.purpose.exception.PurposeAlreadyExistsException;
import com.example.burserker.beopdong.domain.purpose.facade.PurposeFacade;
import com.example.burserker.beopdong.domain.purpose.domain.repository.PurposeRepository;
import com.example.burserker.beopdong.domain.organ.facade.OrganFacade;
import com.example.burserker.beopdong.domain.purpose.presentation.dto.request.PurposeRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.burserker.beopdong.domain.purpose.exception.PurposeNotModifiableException;

@Service
@RequiredArgsConstructor
public class UpdatePurposeService {
    private final PurposeFacade purposeFacade;
    private final PurposeRepository purposeRepository;
    private final OrganFacade organFacade;

    @Transactional
    public void execute(Long purposeId, PurposeRequest request) {
        Purpose purpose = purposeFacade.getPurposeById(purposeId);

        if (purpose.isLocked()) {
            throw PurposeNotModifiableException.EXCEPTION;
        }

        Long organId = purpose.getOrgan().getId();
        organFacade.getOrganWithLock(organId);
        String purposeName = request.purposeName().trim();
        if (purposeRepository.existsDuplicateName(organId, purposeName, purposeId)) {
            throw PurposeAlreadyExistsException.EXCEPTION;
        }

        purpose.updatePurpose(purposeName);
    }
}
