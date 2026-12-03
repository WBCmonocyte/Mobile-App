-- Persist player identities for tournament registrations and exact match start times.
CREATE TABLE IF NOT EXISTS `tournament_matches` (
  `id` varchar(50) NOT NULL,
  `tournament_id` varchar(50) NOT NULL,
  `stage` varchar(30) NOT NULL,
  `group_name` varchar(20) DEFAULT NULL,
  `round_number` int NOT NULL,
  `match_order` int NOT NULL,
  `home_team_id` varchar(50) DEFAULT NULL,
  `home_team_name` varchar(120) DEFAULT NULL,
  `away_team_id` varchar(50) DEFAULT NULL,
  `away_team_name` varchar(120) DEFAULT NULL,
  `home_score` int DEFAULT NULL,
  `away_score` int DEFAULT NULL,
  `status` varchar(20) NOT NULL,
  `scheduled_at` varchar(40) DEFAULT NULL,
  `scheduled_at_datetime` datetime(6) DEFAULT NULL,
  `next_match_id` varchar(50) DEFAULT NULL,
  `next_slot` varchar(10) DEFAULT NULL,
  `loser_next_match_id` varchar(50) DEFAULT NULL,
  `loser_next_slot` varchar(10) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_tournament_matches_tournament` (`tournament_id`),
  KEY `idx_tournament_matches_reminder` (`status`, `scheduled_at_datetime`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET @migration_sql = IF(
  (SELECT COUNT(*) FROM information_schema.columns
   WHERE table_schema = DATABASE()
     AND table_name = 'tournament_teams'
     AND column_name = 'captain_user_id') = 0,
  'ALTER TABLE `tournament_teams` ADD COLUMN `captain_user_id` varchar(50) DEFAULT NULL',
  'SELECT 1'
);
PREPARE migration_stmt FROM @migration_sql;
EXECUTE migration_stmt;
DEALLOCATE PREPARE migration_stmt;

SET @migration_sql = IF(
  (SELECT COUNT(*) FROM information_schema.columns
   WHERE table_schema = DATABASE()
     AND table_name = 'tournament_matches'
     AND column_name = 'scheduled_at_datetime') = 0,
  'ALTER TABLE `tournament_matches` ADD COLUMN `scheduled_at_datetime` datetime(6) DEFAULT NULL',
  'SELECT 1'
);
PREPARE migration_stmt FROM @migration_sql;
EXECUTE migration_stmt;
DEALLOCATE PREPARE migration_stmt;

SET @migration_sql = IF(
  (SELECT COUNT(*) FROM information_schema.statistics
   WHERE table_schema = DATABASE()
     AND table_name = 'tournament_matches'
     AND index_name = 'idx_tournament_matches_reminder') = 0,
  'CREATE INDEX `idx_tournament_matches_reminder` ON `tournament_matches` (`status`, `scheduled_at_datetime`)',
  'SELECT 1'
);
PREPARE migration_stmt FROM @migration_sql;
EXECUTE migration_stmt;
DEALLOCATE PREPARE migration_stmt;
