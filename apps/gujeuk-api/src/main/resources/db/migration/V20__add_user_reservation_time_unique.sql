-- 한 사용자가 같은 날짜·같은 시간에 여러 시설을 예약하지 못하도록 막는다.
ALTER TABLE `purpose_reservation`
    ADD CONSTRAINT `uk_reservation_user_time`
        UNIQUE (`user_id`,`reservation_date`,`start_time`);