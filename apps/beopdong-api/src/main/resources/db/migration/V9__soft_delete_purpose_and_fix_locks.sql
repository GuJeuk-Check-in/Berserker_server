ALTER TABLE purpose ADD COLUMN deleted BOOLEAN NOT NULL DEFAULT FALSE;

UPDATE purpose SET locked = TRUE WHERE purpose_name IN ('인터넷', '탁구', '노래방');
UPDATE purpose SET locked = FALSE WHERE purpose_name = '휴식';
