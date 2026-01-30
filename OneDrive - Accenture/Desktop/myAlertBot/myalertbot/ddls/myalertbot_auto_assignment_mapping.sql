DROP TABLE IF EXISTS `auto_assignment_mapping`;
CREATE TABLE `auto_assignment_mapping` (
  `config_id` int(11) NOT NULL AUTO_INCREMENT,
  `app_grp` varchar(255) NOT NULL,
  `assgn_grp_dtl` varchar(255) NOT NULL,
  `criteria_dtl` varchar(255) DEFAULT NULL,
  `application_dtl` varchar(255) DEFAULT 'default',
  `assignee` varchar(255) NOT NULL,
  `enabled` varchar(5) DEFAULT 'N',
  `week_start_date` varchar(255) DEFAULT NULL,
  `week_end_date` varchar(255) DEFAULT NULL,
  `shift_start_time` varchar(10) DEFAULT '00:00:00',
  `shift_end_time` varchar(10) DEFAULT '23:59:00',
  `time_zone` varchar(25) DEFAULT NULL,
  `start_day` int(3) NOT NULL DEFAULT '1',
  `end_day` int(3) NOT NULL DEFAULT '7',
  `UPDATED_TIME` varchar(255) DEFAULT NULL,
  `UPDATED_USER_ID` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`config_id`)
)