DROP TABLE IF EXISTS `shift_roaster`;
CREATE TABLE `shift_roaster` (
  `config_id` int(11) NOT NULL AUTO_INCREMENT,
  `alert_id` int(11) NOT NULL,
  `week_start_date` varchar(255) DEFAULT NULL,
  `week_end_date` varchar(255) DEFAULT NULL,
  `app_grp_dtl` varchar(255) NOT NULL,
  `ASSGN_GRP_DTL` varchar(255) NOT NULL,
  `application_dtl` varchar(255) DEFAULT 'default',
  `CRITERIA_DTL` varchar(255) NOT NULL,
  `start_minutes` int(11) NOT NULL,
  `end_minutes` int(11) DEFAULT NULL,
  `call_number` varchar(255) NOT NULL,
  `offset` int(11) DEFAULT NULL,
  `call_start_time` varchar(10) DEFAULT NULL,
  `call_end_time` varchar(10) DEFAULT NULL,
  `time_zone` varchar(25) DEFAULT NULL,
  `start_day` int(3) NOT NULL,
  `end_day` int(3) NOT NULL,
  `COMM_CHANNEL` varchar(20) DEFAULT NULL,
  `UPDATED_TIME` varchar(255) DEFAULT NULL,
  `UPDATED_USER_ID` varchar(255) DEFAULT NULL,
  `ENABLED` varchar(255) DEFAULT 'N',
  `resource_id` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`config_id`)
);

ALTER TABLE `myalertbot`.`shift_roaster` 
CHANGE COLUMN `call_number` `call_number` VARCHAR(255) NULL ;