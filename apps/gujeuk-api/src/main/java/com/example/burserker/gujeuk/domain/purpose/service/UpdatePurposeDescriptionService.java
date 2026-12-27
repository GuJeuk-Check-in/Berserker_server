package com.example.burserker.gujeuk.domain.purpose.service;

import com.example.burserker.gujeuk.domain.purpose.domain.Purpose;
import com.example.burserker.gujeuk.domain.purpose.facade.PurposeFacade;
import com.example.burserker.gujeuk.domain.purpose.presentation.dto.request.PurposeDescriptionRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdatePurposeDescriptionService {
    private final PurposeFacade purposeFacade;

    @Transactional
    public void execute(Long organId, Long id, PurposeDescriptionRequest request) {
        Purpose purpose = purposeFacade.getPurposeByIdAndOrganId(id, organId);
        purpose.updateDescription(request.description());
    }
}
