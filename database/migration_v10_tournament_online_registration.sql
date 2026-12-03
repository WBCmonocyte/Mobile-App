-- Migration v10: associate online tournament registrations with their user account.
-- Compatible with MySQL 8 / Railway.

ALTER TABLE `tournament_teams`
  ADD COLUMN IF NOT EXISTS `captain_user_id` varchar(50) DEFAULT NULL;
