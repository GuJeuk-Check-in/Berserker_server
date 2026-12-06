package com.example.burserker.gujeuk.domain.reservation.exception;

import com.example.burserker.gujeuk.global.error.exception.ErrorCode;
import com.example.burserker.gujeuk.global.error.exception.GujeukException;

public class UserReservationDailyUnitDuplicatedException extends GujeukException {
    public static final GujeukException EXCEPTION = new UserReservationDailyUnitDuplicatedException();

    public UserReservationDailyUnitDuplicatedException() {
        super(ErrorCode.USER_RESERVATION_DAILY_UNIT_DUPLICATED);
    }
}
