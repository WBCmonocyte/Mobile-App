-- Run after migration_v9_supplier_tournament.sql.
-- MySQL 8. Skip columns already created by Hibernate or a previous run.
SET @new_columns = CONCAT_WS(', ',
  IF(EXISTS (SELECT 1 FROM information_schema.columns
             WHERE table_schema = DATABASE() AND table_name = 'tournament_teams' AND column_name = 'group_name'),
     NULL, 'ADD COLUMN `group_name` varchar(20) DEFAULT NULL')
);
SET @ddl = IF(@new_columns = '', 'SELECT 1', CONCAT('ALTER TABLE `tournament_teams` ', @new_columns));
PREPARE migration_stmt FROM @ddl;
EXECUTE migration_stmt;
DEALLOCATE PREPARE migration_stmt;

CREATE TABLE IF NOT EXISTS `tournament_matches` (
  `id` varchar(50) NOT NULL,
  `tournament_id` varchar(50) NOT NULL,
  `stage` varchar(30) NOT NULL,
  `group_name` varchar(20) DEFAULT NULL,
  `round_number` int NOT NULL DEFAULT 1,
  `match_order` int NOT NULL DEFAULT 1,
  `home_team_id` varchar(50) DEFAULT NULL,
  `home_team_name` varchar(120) DEFAULT NULL,
  `away_team_id` varchar(50) DEFAULT NULL,
  `away_team_name` varchar(120) DEFAULT NULL,
  `home_score` int DEFAULT NULL,
  `away_score` int DEFAULT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'SCHEDULED',
  `scheduled_at` varchar(40) DEFAULT NULL,
  `next_match_id` varchar(50) DEFAULT NULL,
  `next_slot` varchar(10) DEFAULT NULL,
  `loser_next_match_id` varchar(50) DEFAULT NULL,
  `loser_next_slot` varchar(10) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_matches_tournament_order` (`tournament_id`, `match_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
