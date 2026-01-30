DROP TABLE IF EXISTS `alert_processed_time_log`;
CREATE TABLE `alert_processed_time_log` (
  `process_type` varchar(15) NOT NULL,
  `processed_date_time` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`process_type`)
)