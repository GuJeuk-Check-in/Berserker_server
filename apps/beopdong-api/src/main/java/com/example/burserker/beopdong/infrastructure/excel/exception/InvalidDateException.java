package com.example.burserker.beopdong.infrastructure.excel.exception;

import com.example.burserker.beopdong.global.error.exception.BeopdongException;
import com.example.burserker.beopdong.global.error.exception.ErrorCode;

public class InvalidDateException extends BeopdongException {
    public static final BeopdongException EXCEPTION = new InvalidDateException();

    private InvalidDateException() {
        super(ErrorCode.INVALID_EXCEL_DATE);
    }
}
