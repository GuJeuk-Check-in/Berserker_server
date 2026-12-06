package com.example.burserker.gujeuk.domain.reservation.exception;

import com.example.burserker.gujeuk.global.error.exception.ErrorCode;
import com.example.burserker.gujeuk.global.error.exception.GujeukException;

public class UserReservationTimeDuplicatedException extends GujeukException {
    public static final GujeukException EXCEPTION = new UserReservationTimeDuplicatedException();

    public UserReservationTimeDuplicatedException() {
        super(ErrorCode.USER_RESERVATION_TIME_DUPLICATED);
    }
}
