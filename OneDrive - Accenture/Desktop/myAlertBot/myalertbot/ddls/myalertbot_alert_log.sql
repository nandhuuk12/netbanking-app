
DROP TABLE IF EXISTS `alert_log`;
CREATE TABLE `alert_log` (
  `alert_id` varchar(50) NOT NULL,
  `alert_type_id` int(11) DEFAULT NULL,
  `alert_description` varchar(1000) DEFAULT NULL,
  `logged_at` timestamp NOT NULL DEFAULT '0000-00-00 00:00:00',
  `comm_processed` varchar(5) DEFAULT NULL,
  PRIMARY KEY (`alert_id`)
)