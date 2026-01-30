DROP TABLE IF EXISTS `myalert_audit_log`;
CREATE TABLE `myalert_audit_log` (
  `log_id` varchar(255) NOT NULL,
  `functionality` varchar(255) DEFAULT NULL,
  `start_time` varchar(255) DEFAULT NULL,
  `end_time` varchar(255) DEFAULT NULL,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
)