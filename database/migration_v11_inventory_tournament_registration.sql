-- MySQL 8. Run after v10. Safe to repeat after Hibernate schema updates.

SET @ddl = IF(EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'inventory_items' AND column_name = 'image_url'
), 'SELECT 1', 'ALTER TABLE `inventory_items` ADD COLUMN `image_url` varchar(1000) DEFAULT NULL');
PREPARE migration_stmt FROM @ddl;
EXECUTE migration_stmt;
DEALLOCATE PREPARE migration_stmt;

SET @ddl = IF(EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'tournament_teams' AND column_name = 'captain_user_id'
), 'SELECT 1', 'ALTER TABLE `tournament_teams` ADD COLUMN `captain_user_id` varchar(60) DEFAULT NULL');
PREPARE migration_stmt FROM @ddl;
EXECUTE migration_stmt;
DEALLOCATE PREPARE migration_stmt;
