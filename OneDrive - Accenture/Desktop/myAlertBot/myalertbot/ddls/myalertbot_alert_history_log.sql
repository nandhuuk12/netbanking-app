DROP TABLE IF EXISTS `alert_history_log`;
CREATE TABLE `alert_history_log` (
  `alert_id` varchar(50) NOT NULL,
  `process_type` varchar(15) DEFAULT NULL,
  `alert_description` varchar(1000) DEFAULT NULL,
  `logged_at` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00'
)