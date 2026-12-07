package com.example.burserker.beopdong.domain.organ.service.auth;

import com.example.burserker.beopdong.domain.organ.domain.repository.RefreshTokenRepository;
import com.example.burserker.beopdong.domain.organ.presentation.dto.response.TokenResponse;
import com.example.burserker.beopdong.domain.user.exception.RefreshTokenNotFoundException;
import com.example.burserker.beopdong.global.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReissueService {
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenRepository refreshTokenRepository;

    @Transactional
    public TokenResponse execute(Authentication authentication) {
        String organName = authentication.getName();

        refreshTokenRepository.findByOrganName(organName)
                .orElseThrow(() -> RefreshTokenNotFoundException.EXCEPTION);

        return jwtTokenProvider.receiveToken(organName);
    }
}
