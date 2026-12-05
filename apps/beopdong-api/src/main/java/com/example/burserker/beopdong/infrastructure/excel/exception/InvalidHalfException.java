package com.example.burserker.beopdong.infrastructure.excel.exception;

import com.example.burserker.beopdong.global.error.exception.BeopdongException;
import com.example.burserker.beopdong.global.error.exception.ErrorCode;

public class InvalidHalfException extends BeopdongException {
    public static final BeopdongException EXCEPTION = new InvalidHalfException();

    private InvalidHalfException() {
        super(ErrorCode.INVALID_EXCEL_HALF);
    }
}
