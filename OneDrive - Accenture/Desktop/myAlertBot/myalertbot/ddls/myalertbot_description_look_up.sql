DROP TABLE IF EXISTS `description_look_up`;
CREATE TABLE `description_look_up` (
  `lookup_id` int(11) NOT NULL AUTO_INCREMENT,
  `incident_description` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`lookup_id`)
)