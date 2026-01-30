DROP TABLE IF EXISTS `assignment_group_mapping`;
CREATE TABLE `assignment_group_mapping` (
  `mapping_id` int(11) NOT NULL AUTO_INCREMENT,
  `Queue_name` varchar(255) DEFAULT NULL,
  `sys_id` varchar(255) DEFAULT NULL,
  `app_grp` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`mapping_id`)
)