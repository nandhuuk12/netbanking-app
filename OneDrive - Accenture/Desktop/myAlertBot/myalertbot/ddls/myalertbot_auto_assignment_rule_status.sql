DROP TABLE IF EXISTS `auto_assignment_rule_status`;
CREATE TABLE `auto_assignment_rule_status` (
  `config_id` int(11) NOT NULL AUTO_INCREMENT,
  `incident_id` varchar(255) NOT NULL,
  `rule_number_triggered` int(11) DEFAULT NULL,
  `sid` varchar(500) DEFAULT NULL,
  `call_number` varchar(100) DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `call_time` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`config_id`)
)