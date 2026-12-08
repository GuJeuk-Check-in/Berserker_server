package com.example.burserker.beopdong.domain.purpose.domain;

import java.util.List;

public final class PcSeatPolicy {
    private static final List<Integer> DISABLED_SEATS = List.of(5, 10);

    private PcSeatPolicy() {
    }

    public static List<Integer> getDisabledSeats() {
        return DISABLED_SEATS;
    }

    public static boolean isDisabled(int seat) {
        return DISABLED_SEATS.contains(seat);
    }
}
