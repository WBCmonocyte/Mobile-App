-- =========================================================================
-- Migration v9: Bổ sung bảng Nhà cung cấp (suppliers), Đội giải đấu (tournament_teams)
-- và mở rộng các cột chuyên nghiệp cho bảng Giải đấu (tournaments)
-- Tương thích MySQL 8 / Railway
-- =========================================================================

CREATE TABLE IF NOT EXISTS `suppliers` (
  `id` varchar(50) NOT NULL,
  `name` varchar(160) NOT NULL,
  `phone` varchar(40) DEFAULT NULL,
  `email` varchar(120) DEFAULT NULL,
  `address` varchar(255) DEFAULT NULL,
  `category` varchar(80) DEFAULT NULL,
  `notes` varchar(500) DEFAULT NULL,
  `active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `tournament_teams` (
  `id` varchar(50) NOT NULL,
  `tournament_id` varchar(50) NOT NULL,
  `team_name` varchar(120) NOT NULL,
  `captain_name` varchar(100) DEFAULT NULL,
  `captain_phone` varchar(40) DEFAULT NULL,
  `fee_paid` tinyint(1) NOT NULL DEFAULT '0',
  `checked_in` tinyint(1) DEFAULT '0',
  `note` varchar(300) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_tournament_teams_tournament` (`tournament_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- MySQL 8. Skip columns already created by Hibernate or a previous run.
SET @new_columns = CONCAT_WS(', ',
  IF(EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_schema = DATABASE() AND table_name = 'tournaments' AND column_name = 'entry_fee'),
     NULL, 'ADD COLUMN `entry_fee` int DEFAULT ''0'''),
  IF(EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_schema = DATABASE() AND table_name = 'tournaments' AND column_name = 'prize_pool'),
     NULL, 'ADD COLUMN `prize_pool` varchar(200) DEFAULT NULL'),
  IF(EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_schema = DATABASE() AND table_name = 'tournaments' AND column_name = 'contact_phone'),
     NULL, 'ADD COLUMN `contact_phone` varchar(40) DEFAULT NULL'),
  IF(EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_schema = DATABASE() AND table_name = 'tournaments' AND column_name = 'description'),
     NULL, 'ADD COLUMN `description` varchar(600) DEFAULT NULL'),
  IF(EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_schema = DATABASE() AND table_name = 'tournaments' AND column_name = 'sport_type'),
     NULL, 'ADD COLUMN `sport_type` varchar(40) DEFAULT ''FOOTBALL'''),
  IF(EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_schema = DATABASE() AND table_name = 'tournaments' AND column_name = 'format_type'),
     NULL, 'ADD COLUMN `format_type` varchar(40) DEFAULT ''KNOCKOUT''')
);
SET @ddl = IF(@new_columns = '', 'SELECT 1', CONCAT('ALTER TABLE `tournaments` ', @new_columns));
PREPARE migration_stmt FROM @ddl;
EXECUTE migration_stmt;
DEALLOCATE PREPARE migration_stmt;
