package com.example.burserker.beopdong.infrastructure.excel.exception;

import com.example.burserker.beopdong.global.error.exception.BeopdongException;
import com.example.burserker.beopdong.global.error.exception.ErrorCode;

public class ExcelGenerationException extends BeopdongException {
    public static final BeopdongException EXCEPTION = new ExcelGenerationException();

    private ExcelGenerationException() {
        super(ErrorCode.EXCEL_GENERATION_FAILED);
    }
}
