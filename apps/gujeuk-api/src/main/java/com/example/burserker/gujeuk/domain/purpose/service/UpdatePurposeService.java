package com.example.burserker.gujeuk.domain.purpose.service;

import com.example.burserker.gujeuk.domain.organ.facade.OrganFacade;
import com.example.burserker.gujeuk.domain.purpose.domain.repository.PurposeRepository;
import com.example.burserker.gujeuk.domain.purpose.exception.PurposeAlreadyExistException;
import com.example.burserker.gujeuk.domain.purpose.facade.PurposeFacade;
import com.example.burserker.gujeuk.domain.purpose.presentation.dto.request.PurposeRequest;
import com.example.burserker.gujeuk.domain.purpose.domain.Purpose;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdatePurposeService {
    private final PurposeRepository purposeRepository;
    private final PurposeFacade purposeFacade;
    private final OrganFacade organFacade;

    @Transactional
    public void execute(Long organId, Long id, PurposeRequest purposeRequest) {
        // 잠금 조회를 첫 쿼리로 두어, 이후 일반 조회가 잠금 획득 뒤의 스냅샷을 보도록 한다.
        Purpose purpose = purposeFacade.getPurposeWithLock(id, organId);

        organFacade.getOrganById(organId);

        if (purposeRepository.existsByOrganIdAndPurposeNameAndIdNot(organId, purposeRequest.purpose(), id)) {
            throw PurposeAlreadyExistException.EXCEPTION;
        }

        purpose.updatePurpose(purposeRequest.purpose());
    }
}
