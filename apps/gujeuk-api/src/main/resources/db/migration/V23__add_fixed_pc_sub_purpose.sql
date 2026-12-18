SET @sub_fixed_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'purpose'
      AND COLUMN_NAME = 'sub_fixed'
);

SET @ddl := IF(
    @sub_fixed_exists = 0,
    'ALTER TABLE `purpose` ADD COLUMN `sub_fixed` BOOLEAN NOT NULL DEFAULT FALSE',
    'DO 0'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

INSERT INTO `purpose` (`purpose`, `purpose_index`, `organ_id`, `sub_include`, `sub_fixed`)
SELECT 'PC',
       (SELECT COALESCE(MAX(p.`purpose_index`), 0) + 1 FROM `purpose` p WHERE p.`organ_id` = o.`id`),
       o.`id`,
       TRUE,
       TRUE
FROM `organ` o
WHERE o.`id` = 1
  AND NOT EXISTS (
    SELECT 1 FROM `purpose` p WHERE p.`organ_id` = o.`id` AND p.`purpose` = 'PC'
);

UPDATE `purpose`
SET `sub_include` = TRUE,
    `sub_fixed` = TRUE
WHERE `organ_id` = 1
  AND `purpose` = 'PC';

INSERT INTO `sub_purpose` (`purpose_id`, `sub_purpose`, `sub_purpose_index`)
SELECT p.`id`,
       CONCAT('PC ', n.`number`, '번'),
       (SELECT COALESCE(MAX(s.`sub_purpose_index`), 0) FROM `sub_purpose` s WHERE s.`purpose_id` = p.`id`) + n.`number`
FROM `purpose` p
CROSS JOIN (
    SELECT 1 AS `number`
    UNION ALL SELECT 2
    UNION ALL SELECT 3
    UNION ALL SELECT 4
) n
WHERE p.`organ_id` = 1
  AND p.`purpose` = 'PC'
  AND NOT EXISTS (
    SELECT 1 FROM `sub_purpose` s
    WHERE s.`purpose_id` = p.`id` AND s.`sub_purpose` = CONCAT('PC ', n.`number`, '번')
);
