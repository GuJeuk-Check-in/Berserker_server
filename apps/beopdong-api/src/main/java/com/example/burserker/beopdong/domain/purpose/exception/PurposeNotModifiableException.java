package com.example.burserker.beopdong.domain.purpose.exception;

import com.example.burserker.beopdong.global.error.exception.BeopdongException;
import com.example.burserker.beopdong.global.error.exception.ErrorCode;

public class PurposeNotModifiableException extends BeopdongException {
    public static final BeopdongException EXCEPTION = new PurposeNotModifiableException();

    public static final BeopdongException IN_USE_EXCEPTION =
            new PurposeNotModifiableException("사용 중인 이용대장은 삭제할 수 없습니다.");

    private PurposeNotModifiableException(String message) {
        super(ErrorCode.PURPOSE_NOT_MODIFIABLE, message);
    }

    private PurposeNotModifiableException() {
        super(ErrorCode.PURPOSE_NOT_MODIFIABLE);
    }
}