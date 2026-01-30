DROP TABLE IF EXISTS `alert_look_up`;
CREATE TABLE `alert_look_up` (
  `lookup_id` int(11) NOT NULL AUTO_INCREMENT,
  `alert_type_id` int(11) DEFAULT NULL,
  `alert_description` varchar(1000) DEFAULT NULL,
  `assignment_grp` varchar(255) DEFAULT NULL,
  `priority` varchar(255) DEFAULT NULL,
  `system_name` varchar(255) DEFAULT NULL,
  `interface_name` varchar(255) DEFAULT NULL,
  `error_type` varchar(255) DEFAULT NULL,
  `server_name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`lookup_id`)
)