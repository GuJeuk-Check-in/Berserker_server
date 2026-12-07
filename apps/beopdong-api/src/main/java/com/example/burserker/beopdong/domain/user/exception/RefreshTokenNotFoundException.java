package com.example.burserker.beopdong.domain.user.exception;

import com.example.burserker.beopdong.global.error.exception.ErrorCode;
import com.example.burserker.beopdong.global.error.exception.BeopdongException;

public class RefreshTokenNotFoundException extends BeopdongException {
    public static final BeopdongException EXCEPTION = new RefreshTokenNotFoundException();

    public RefreshTokenNotFoundException() {
        super(ErrorCode.REFRESH_TOKEN_NOT_FOUND);
    }
}
