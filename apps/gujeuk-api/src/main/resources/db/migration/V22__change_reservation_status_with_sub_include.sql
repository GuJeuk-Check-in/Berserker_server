-- 하위 방문목적이 있는지 나타내는 컬럼을 추가한다
ALTER TABLE `purpose`
    ADD COLUMN `sub_include` BOOLEAN NOT NULL DEFAULT FALSE;

-- 하위 방문목적이 있는 상위 목적만 TRUE로 채운다
UPDATE `purpose` p
SET p.`sub_include` = EXISTS (
    SELECT 1 FROM `sub_purpose` s WHERE s.`purpose_id` = p.`id`
);

-- 모든 목적이 예약 가능하므로 예약 상태 컬럼을 지운다
ALTER TABLE `purpose` DROP COLUMN `reservation_status`;
ALTER TABLE `sub_purpose` DROP COLUMN `reservation_status`;