-- 한 사용자는 같은 예약 단위(상위 방문목적, 하위 단위 예약이면 하위 방문목적)를 하루에 한 번만 예약할 수 있다.
-- 예약 단위는 uk_reservation_slot과 같이 purpose_id와 slot_sub_purpose_id(하위가 없으면 0)로 구분한다.
ALTER TABLE `purpose_reservation`
    ADD CONSTRAINT `uk_reservation_user_daily_unit`
        UNIQUE (`user_id`, `purpose_id`, `slot_sub_purpose_id`, `reservation_date`);
