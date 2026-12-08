package com.example.burserker.beopdong.domain.check_in.exception;

import com.example.burserker.beopdong.global.error.exception.BeopdongException;
import com.example.burserker.beopdong.global.error.exception.ErrorCode;

public class PcSeatDisabledException extends BeopdongException {
    public static final BeopdongException EXCEPTION = new PcSeatDisabledException();

    private PcSeatDisabledException() {
        super(ErrorCode.PC_SEAT_DISABLED);
    }
}
