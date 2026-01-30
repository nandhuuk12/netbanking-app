DROP TABLE IF EXISTS `auto_assignment_rule_engine`;
CREATE TABLE `auto_assignment_rule_engine` (
  `config_id` int(11) NOT NULL AUTO_INCREMENT,
  `rule_id` int(11) NOT NULL,
  `bundle_id` varchar(255) DEFAULT NULL,
  `assignment_group` varchar(255) DEFAULT NULL,
  `service_offering` varchar(255) DEFAULT 'default',
  `priority` varchar(50) NOT NULL,
  `start_minutes` int(11) NOT NULL,
  `end_minutes` int(11) NOT NULL,
  `rule_name` varchar(255) NOT NULL,
  `enabled` varchar(255) DEFAULT 'N',
  PRIMARY KEY (`config_id`)
)