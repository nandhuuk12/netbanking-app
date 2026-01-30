DROP TABLE IF EXISTS `minutes_details`;
CREATE TABLE `minutes_details` (
  `functionality` varchar(255) NOT NULL,
  `priority` varchar(10) NOT NULL,
  `level_id` int(11) NOT NULL,
  `start_minutes` int(11) DEFAULT NULL,
  `end_minutes` int(11) DEFAULT NULL,
  PRIMARY KEY (`functionality`,`priority`,`level_id`)
)