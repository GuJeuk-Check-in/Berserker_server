package com.example.burserker.gujeuk.domain.purpose.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ReservationTime {
    TIME_09_30(LocalTime.of(9,  30)),
    TIME_10_30(LocalTime.of(10, 30)),
    TIME_11_30(LocalTime.of(11, 30)),
    TIME_13_30(LocalTime.of(13, 30)),
    TIME_14_30(LocalTime.of(14, 30)),
    TIME_15_30(LocalTime.of(15, 30)),
    TIME_16_30(LocalTime.of(16, 30)),
    TIME_17_30(LocalTime.of(17, 30));

    private final LocalTime time;

    @JsonValue
    public String value() {
        return time.toString();
    }

    @JsonCreator
    public static ReservationTime fromValue(String value) {
        LocalTime time;
        try{
            time = LocalTime.parse(value);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("예약할 수 없는 시간입니다: " + value);
        }
        for (ReservationTime reservationTime : values()) {
            if (reservationTime.getTime().equals(time)) {
                return reservationTime;
            }
        }
        throw new IllegalArgumentException("예약할 수 없는 시간입니다: " + value);
    }
}
