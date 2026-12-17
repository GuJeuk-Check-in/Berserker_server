package com.example.burserker.gujeuk.domain.purpose.exception;

import com.example.burserker.gujeuk.global.error.exception.ErrorCode;
import com.example.burserker.gujeuk.global.error.exception.GujeukException;

public class SubPurposeFixedException extends GujeukException {
    public static final GujeukException EXCEPTION = new SubPurposeFixedException();

    private SubPurposeFixedException() {
        super(ErrorCode.SUB_PURPOSE_FIXED);
    }
}
