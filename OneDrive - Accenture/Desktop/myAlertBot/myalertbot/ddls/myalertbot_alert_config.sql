
DROP TABLE IF EXISTS `alert_config`;
CREATE TABLE `alert_config` (
  `alert_config_id` int(11) NOT NULL AUTO_INCREMENT,
  `alert_type_id` int(11) DEFAULT NULL,
  `level_id` int(11) DEFAULT NULL,
  `call_number` varchar(255) DEFAULT NULL,
  `start_minutes` int(11) DEFAULT NULL,
  `end_minutes` int(11) DEFAULT NULL,
  `comm_start_time` varchar(10) DEFAULT NULL,
  `comm_end_time` varchar(10) DEFAULT NULL,
  `comm_channel` varchar(10) DEFAULT NULL,
  `enabled` varchar(5) DEFAULT NULL,
  PRIMARY KEY (`alert_config_id`)
)