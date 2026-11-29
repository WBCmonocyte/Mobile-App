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

ALTER TABLE `tournaments`
  ADD COLUMN IF NOT EXISTS `entry_fee` int DEFAULT '0',
  ADD COLUMN IF NOT EXISTS `prize_pool` varchar(200) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `contact_phone` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `description` varchar(600) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `sport_type` varchar(40) DEFAULT 'FOOTBALL',
  ADD COLUMN IF NOT EXISTS `format_type` varchar(40) DEFAULT 'KNOCKOUT';
