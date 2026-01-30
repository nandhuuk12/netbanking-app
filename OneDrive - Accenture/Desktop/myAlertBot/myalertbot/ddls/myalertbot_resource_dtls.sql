DROP TABLE IF EXISTS `resource_dtls`;
CREATE TABLE `resource_dtls` (
  `config_id` int(11) NOT NULL AUTO_INCREMENT,
  `resource_id` varchar(255) NOT NULL,
  `resource_name` varchar(255) DEFAULT NULL,
  `assignment_group` varchar(255) DEFAULT NULL,
  `application` varchar(255) DEFAULT NULL,
  `phone_number` varchar(255) DEFAULT NULL,
  `created_time` varchar(255) DEFAULT NULL,
  `last_updated_time` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`config_id`)
) 