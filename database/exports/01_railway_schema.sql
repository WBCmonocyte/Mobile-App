-- MySQL dump 10.13  Distrib 26.7.0, for Win64 (x86_64)
--
-- Host: hayabusa.proxy.rlwy.net    Database: railway
-- ------------------------------------------------------
-- Server version	8.4.13

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `bookings`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bookings` (
  `id` varchar(50) NOT NULL,
  `address` varchar(255) DEFAULT NULL,
  `court_id` varchar(50) NOT NULL,
  `court_name` varchar(150) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `customer_name` varchar(100) DEFAULT NULL,
  `customer_phone` varchar(20) DEFAULT NULL,
  `booking_date` varchar(50) NOT NULL,
  `deposit_amount` int DEFAULT NULL,
  `field_detail` varchar(100) NOT NULL,
  `hold_expires_at` datetime(6) DEFAULT NULL,
  `payment_status` varchar(30) DEFAULT NULL,
  `payment_method` varchar(30) DEFAULT NULL,
  `remaining_amount` int DEFAULT NULL,
  `status` varchar(30) NOT NULL,
  `time_range` varchar(100) NOT NULL,
  `total_price` int NOT NULL,
  `user_id` varchar(50) DEFAULT NULL,
  `service_note` varchar(500) DEFAULT NULL,
  `service_amount` int DEFAULT '0',
  `recurring_package_id` varchar(64) DEFAULT NULL,
  `recurring_session_id` varchar(64) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_bookings_slot` (`court_id`,`field_detail`,`booking_date`),
  KEY `idx_bookings_user` (`user_id`),
  KEY `idx_bookings_status` (`status`),
  KEY `idx_bookings_recurring_pkg` (`recurring_package_id`),
  KEY `idx_bookings_recurring_sess` (`recurring_session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `court_fields`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `court_fields` (
  `id` varchar(50) NOT NULL,
  `field_detail` varchar(100) NOT NULL,
  `field_type` varchar(30) DEFAULT NULL,
  `is_active` bit(1) DEFAULT NULL,
  `field_label` varchar(50) NOT NULL,
  `resource_keys` varchar(255) DEFAULT NULL,
  `court_id` varchar(50) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKlv6y8cq5sgtvluwupcoqywxtf` (`court_id`),
  CONSTRAINT `FKlv6y8cq5sgtvluwupcoqywxtf` FOREIGN KEY (`court_id`) REFERENCES `courts` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `court_hold_slots`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `court_hold_slots` (
  `id` varchar(64) NOT NULL,
  `court_id` varchar(50) NOT NULL,
  `booking_date` varchar(50) NOT NULL,
  `end_minute` int NOT NULL,
  `expires_at` datetime(6) NOT NULL,
  `hold_id` varchar(64) NOT NULL,
  `resource_id` varchar(100) NOT NULL,
  `slot_label` varchar(50) NOT NULL,
  `start_minute` int NOT NULL,
  `status` varchar(30) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_hold_slots_resource_date` (`resource_id`,`booking_date`,`status`),
  KEY `idx_hold_slots_hold` (`hold_id`),
  KEY `idx_hold_slots_expires` (`expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `court_holds`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `court_holds` (
  `id` varchar(64) NOT NULL,
  `booking_id` varchar(64) DEFAULT NULL,
  `confirmed_at` datetime(6) DEFAULT NULL,
  `court_id` varchar(50) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `booking_date` varchar(50) NOT NULL,
  `expires_at` datetime(6) NOT NULL,
  `field_detail` varchar(100) DEFAULT NULL,
  `field_id` varchar(50) NOT NULL,
  `idempotency_key` varchar(128) DEFAULT NULL,
  `payment_attempt_id` varchar(64) DEFAULT NULL,
  `payment_deadline` datetime(6) DEFAULT NULL,
  `released_at` datetime(6) DEFAULT NULL,
  `resource_ids` varchar(500) DEFAULT NULL,
  `slots_json` varchar(1000) DEFAULT NULL,
  `status` varchar(30) NOT NULL,
  `time_range` varchar(100) NOT NULL,
  `user_id` varchar(64) NOT NULL,
  `verification_deadline` datetime(6) DEFAULT NULL,
  `version` bigint DEFAULT NULL,
  `recurring_package_id` varchar(64) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_court_holds_idempotency` (`idempotency_key`),
  KEY `idx_court_holds_slot` (`court_id`,`field_id`,`booking_date`,`status`),
  KEY `idx_court_holds_booking` (`booking_id`),
  KEY `idx_court_holds_expires` (`expires_at`),
  KEY `idx_court_holds_verify_deadline` (`verification_deadline`),
  KEY `idx_court_holds_recurring_pkg` (`recurring_package_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `court_resources`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `court_resources` (
  `id` varchar(100) NOT NULL,
  `court_id` varchar(50) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `name` varchar(100) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_court_resources_court` (`court_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `courts`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `courts` (
  `id` varchar(50) NOT NULL,
  `address` varchar(255) NOT NULL,
  `city` varchar(100) DEFAULT NULL,
  `district` varchar(100) DEFAULT NULL,
  `afternoon_price` int DEFAULT NULL,
  `distance_km` double DEFAULT NULL,
  `evening_price` int DEFAULT NULL,
  `image_res_name` varchar(255) DEFAULT NULL,
  `indoor` bit(1) DEFAULT NULL,
  `latitude` double DEFAULT NULL,
  `longitude` double DEFAULT NULL,
  `morning_price` int DEFAULT NULL,
  `name` varchar(150) NOT NULL,
  `price_per_hour` int DEFAULT NULL,
  `rating` double DEFAULT NULL,
  `review_count` int DEFAULT NULL,
  `sport_type` varchar(50) DEFAULT NULL,
  `owner_id` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_courts_owner` (`owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `football_catalog_candidates`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `football_catalog_candidates` (
  `id` varchar(50) NOT NULL,
  `name` varchar(150) NOT NULL,
  `address` varchar(255) NOT NULL,
  `district` varchar(100) NOT NULL,
  `source_url` varchar(255) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `inventory_items`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventory_items` (
  `id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `court_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `court_name` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `category` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'DRINK',
  `unit` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'chai',
  `import_price` int NOT NULL DEFAULT '0',
  `sell_price` int NOT NULL DEFAULT '0',
  `stock_quantity` int NOT NULL DEFAULT '0',
  `min_alert_threshold` int NOT NULL DEFAULT '10',
  `sku` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `barcode` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `supplier_name` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `image_url` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `active` tinyint(1) NOT NULL DEFAULT '1',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_inventory_court_active` (`court_id`,`active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `inventory_transactions`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `inventory_transactions` (
  `id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `item_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `item_name` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `court_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `type` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `quantity_delta` int NOT NULL,
  `stock_after` int NOT NULL,
  `unit_cost` int DEFAULT '0',
  `note` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT '',
  `created_by` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_inv_tx_court_time` (`court_id`,`created_at`),
  KEY `idx_inv_tx_item` (`item_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `payments`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payments` (
  `id` varchar(64) NOT NULL,
  `amount` int NOT NULL,
  `booking_id` varchar(64) NOT NULL,
  `checkout_token` varchar(64) DEFAULT NULL,
  `confirmed_amount` int DEFAULT NULL,
  `confirmed_at` datetime(6) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `currency` varchar(10) NOT NULL,
  `expires_at` datetime(6) NOT NULL,
  `order_invoice_number` varchar(64) NOT NULL,
  `payment_method` varchar(30) NOT NULL,
  `raw_ipn_data` varchar(4000) DEFAULT NULL,
  `sepay_transaction_id` varchar(100) DEFAULT NULL,
  `status` varchar(30) NOT NULL,
  `version` bigint DEFAULT NULL,
  `recurring_package_id` varchar(64) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_payments_invoice` (`order_invoice_number`),
  UNIQUE KEY `idx_payments_checkout_token` (`checkout_token`),
  UNIQUE KEY `UK2vy3oxuxp8lc34m9rbje4xfge` (`sepay_transaction_id`),
  KEY `idx_payments_booking` (`booking_id`),
  KEY `idx_payments_recurring_pkg` (`recurring_package_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pending_registrations`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pending_registrations` (
  `email` varchar(100) NOT NULL,
  `address` varchar(255) NOT NULL,
  `challenge_id` varchar(36) NOT NULL,
  `code_digest` varchar(64) NOT NULL,
  `date_of_birth` date DEFAULT NULL,
  `expires_at` datetime(6) NOT NULL,
  `failed_attempts` int NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `phone` varchar(20) NOT NULL,
  `resend_at` datetime(6) NOT NULL,
  PRIMARY KEY (`email`),
  UNIQUE KEY `UKdqfo9e449rbap3tyqqmr40d4y` (`challenge_id`),
  KEY `IDXntg2y58mjk8civysjhtwepcm8` (`expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pickleball_catalog_candidates`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pickleball_catalog_candidates` (
  `id` varchar(50) NOT NULL,
  `name` varchar(180) NOT NULL,
  `address` varchar(512) NOT NULL,
  `district` varchar(100) DEFAULT NULL,
  `listed_hours` varchar(100) DEFAULT NULL,
  `listed_price_min_vnd` int DEFAULT NULL,
  `listed_price_max_vnd` int DEFAULT NULL,
  `source_url` text,
  `related_listing_url` text,
  `maps_search_url` text,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `pos_sales`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pos_sales` (
  `id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `court_id` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT 'court_thanh_phat',
  `court_name` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT 'Sân bóng Thành Phát',
  `staff_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `staff_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `shift_id` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `items_note` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT '',
  `amount` int NOT NULL DEFAULT '0',
  `payment_method` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'CASH',
  `sale_date` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `settlement_booking_id` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_pos_sales_staff_date` (`staff_id`,`sale_date`),
  KEY `idx_pos_sales_shift` (`shift_id`),
  KEY `idx_pos_sales_court` (`court_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `recurring_credits`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `recurring_credits` (
  `id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `package_id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `source_session_id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `court_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `court_name` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `field_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `field_detail` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `slot_count` int NOT NULL DEFAULT '1',
  `original_price_snapshot` int NOT NULL,
  `status` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'AVAILABLE',
  `redeemed_booking_id` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `redeemed_date` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `redeemed_time_range` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `used_at` datetime DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_rec_credit_source_session` (`source_session_id`),
  KEY `idx_rec_credit_pkg_status` (`package_id`,`status`),
  KEY `idx_rec_credit_user` (`user_id`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `recurring_packages`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `recurring_packages` (
  `id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `court_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `court_name` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `court_address` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT '',
  `field_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `field_detail` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `package_type` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'WEEKLY_12',
  `package_title` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '3 tháng · 12 buổi · 1 buổi/tuần',
  `start_date` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `weekday_label` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `time_range` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `slots_csv` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `slot_count` int NOT NULL DEFAULT '1',
  `total_sessions` int NOT NULL DEFAULT '12',
  `unit_price` int NOT NULL,
  `total_price` int NOT NULL,
  `total_paid` int NOT NULL DEFAULT '0',
  `total_refunded` int NOT NULL DEFAULT '0',
  `payment_method` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'QR_TRANSFER',
  `status` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'AWAITING_PAYMENT',
  `hold_id` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `payment_id` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `customer_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `customer_phone` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `idempotency_key` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_rec_pkg_idempotency` (`idempotency_key`),
  KEY `idx_rec_pkg_user` (`user_id`,`created_at`),
  KEY `idx_rec_pkg_court` (`court_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `recurring_sessions`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `recurring_sessions` (
  `id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `package_id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `court_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `field_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `field_detail` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `session_index` int NOT NULL,
  `session_date` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `time_range` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `unit_price_snapshot` int NOT NULL,
  `paid_amount_snapshot` int NOT NULL DEFAULT '0',
  `refunded_amount` int NOT NULL DEFAULT '0',
  `status` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PENDING_PAYMENT',
  `booking_id` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `rescheduled_to_date` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `replacement_booking_id` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `credit_id` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `wallet_transaction_id` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `resolution_type` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `resolution_note` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `resolved_at` datetime DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_rec_sess_pkg` (`package_id`,`session_index`),
  KEY `idx_rec_sess_booking` (`booking_id`),
  KEY `idx_rec_sess_court_date` (`court_id`,`session_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `session_change_requests`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `session_change_requests` (
  `id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `package_id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `session_id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `customer_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT '',
  `customer_phone` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT '',
  `court_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `court_name` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT '',
  `session_date` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `time_range` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `request_type` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `requested_action` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `reason_note` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT '',
  `status` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PENDING',
  `counts_toward_cancel_limit` tinyint(1) NOT NULL DEFAULT '0',
  `max_refundable_amount` int NOT NULL DEFAULT '0',
  `approved_refund_amount` int DEFAULT NULL,
  `resolved_outcome` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `owner_note` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `resolved_by` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `resolved_at` datetime DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_scr_court_status` (`court_id`,`status`),
  KEY `idx_scr_user_counts` (`user_id`,`counts_toward_cancel_limit`,`created_at`),
  KEY `idx_scr_session` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `shift_reports`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `shift_reports` (
  `id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `court_id` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT 'court_thanh_phat',
  `court_name` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT 'Sân bóng Thành Phát',
  `staff_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `staff_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `shift_date` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `cash_amount` int NOT NULL DEFAULT '0',
  `qr_amount` int NOT NULL DEFAULT '0',
  `total_orders` int NOT NULL DEFAULT '0',
  `handover_note` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT '',
  `status` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PENDING',
  `confirmed_by` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `shift_id` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_shift_reports_court` (`court_id`),
  KEY `idx_shift_reports_staff` (`staff_id`),
  KEY `idx_shift_reports_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `staff_shifts`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `staff_shifts` (
  `id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `staff_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `staff_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `staff_phone` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT '',
  `court_id` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT 'court_thanh_phat',
  `court_name` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT 'Sân bóng Thành Phát',
  `shift_date` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `shift_slot` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `duty` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT 'Trực lễ tân & Thu ngân',
  `status` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'UPCOMING',
  `check_in_time` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `check_out_time` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `late_minutes` int DEFAULT NULL,
  `notes` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT '',
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_staff_shifts_staff` (`staff_id`),
  KEY `idx_staff_shifts_date` (`shift_date`),
  KEY `idx_staff_shifts_court` (`court_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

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

--
-- Table structure for table `tournaments`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `suppliers` (
  `id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(160) COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `email` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `address` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `category` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `notes` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tournament_teams`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tournament_teams` (
  `id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `tournament_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `team_name` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `captain_name` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `captain_phone` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `captain_user_id` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `fee_paid` tinyint(1) NOT NULL DEFAULT '0',
  `checked_in` tinyint(1) DEFAULT '0',
  `group_name` varchar(20) DEFAULT NULL,
  `note` varchar(300) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_tournament_teams_tournament` (`tournament_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `tournaments`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tournaments` (
  `id` varchar(50) NOT NULL,
  `court_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `title` varchar(160) NOT NULL,
  `starts_at` datetime NOT NULL,
  `ends_at` datetime NOT NULL,
  `max_teams` int NOT NULL,
  `is_demo` tinyint(1) NOT NULL DEFAULT '0',
  `entry_fee` int DEFAULT '0',
  `prize_pool` varchar(200) DEFAULT NULL,
  `contact_phone` varchar(40) DEFAULT NULL,
  `description` varchar(600) DEFAULT NULL,
  `sport_type` varchar(40) DEFAULT 'FOOTBALL',
  `format_type` varchar(40) DEFAULT 'KNOCKOUT',
  PRIMARY KEY (`id`),
  KEY `idx_tournaments_start` (`starts_at`),
  KEY `fk_tournaments_court` (`court_id`),
  CONSTRAINT `fk_tournaments_court` FOREIGN KEY (`court_id`) REFERENCES `courts` (`id`),
  CONSTRAINT `tournaments_chk_1` CHECK ((`ends_at` > `starts_at`)),
  CONSTRAINT `tournaments_chk_2` CHECK ((`max_teams` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `user_notifications`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_notifications` (
  `id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `type` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `body` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `booking_id` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `dedup_key` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `read_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `dedup_key` (`dedup_key`),
  KEY `idx_notif_user` (`user_id`),
  KEY `idx_notif_booking` (`booking_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `user_sessions`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_sessions` (
  `token` varchar(64) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `expires_at` datetime(6) NOT NULL,
  `is_active` bit(1) NOT NULL,
  `user_id` varchar(50) NOT NULL,
  PRIMARY KEY (`token`),
  KEY `idx_user_sessions_user` (`user_id`),
  KEY `idx_user_sessions_expires` (`expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `user_wallets`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_wallets` (
  `id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `balance` int NOT NULL DEFAULT '0',
  `currency` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'VND',
  `version` bigint NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_wallets_user_id` (`user_id`),
  CONSTRAINT `chk_user_wallets_non_negative` CHECK ((`balance` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `users`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` varchar(50) NOT NULL,
  `address` varchar(255) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `date_of_birth` date DEFAULT NULL,
  `email` varchar(100) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `is_locked` bit(1) DEFAULT NULL,
  `password_hash` varchar(255) NOT NULL,
  `phone` varchar(20) NOT NULL,
  `role` varchar(20) DEFAULT NULL,
  `reset_attempts` int DEFAULT NULL,
  `reset_expires` datetime(6) DEFAULT NULL,
  `reset_hash` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `wallet_transactions`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wallet_transactions` (
  `id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `wallet_id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_id` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `type` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `direction` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `amount` int NOT NULL,
  `balance_after` int NOT NULL,
  `reason` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `reference_booking_id` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `reference_package_id` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `reference_session_id` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `dedup_key` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wallet_tx_dedup` (`dedup_key`),
  KEY `idx_wallet_tx_user` (`user_id`,`created_at`),
  KEY `idx_wallet_tx_wallet` (`wallet_id`,`created_at`),
  CONSTRAINT `chk_wallet_tx_amount_pos` CHECK ((`amount` > 0)),
  CONSTRAINT `chk_wallet_tx_balance_non_neg` CHECK ((`balance_after` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-29 20:37:55
