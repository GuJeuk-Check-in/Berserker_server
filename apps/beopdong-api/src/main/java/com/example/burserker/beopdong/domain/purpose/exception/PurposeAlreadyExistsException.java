package com.example.burserker.beopdong.domain.purpose.exception;

import com.example.burserker.beopdong.global.error.exception.BeopdongException;
import com.example.burserker.beopdong.global.error.exception.ErrorCode;

public class PurposeAlreadyExistsException extends BeopdongException {

    public static final BeopdongException EXCEPTION = new PurposeAlreadyExistsException();

    private PurposeAlreadyExistsException() {
        super(ErrorCode.PURPOSE_ALREADY_EXISTS);
    }
}
