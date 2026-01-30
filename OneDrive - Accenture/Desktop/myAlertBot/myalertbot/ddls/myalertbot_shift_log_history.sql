DROP TABLE IF EXISTS `shift_log_history`;
CREATE TABLE `shift_log_history` (
  `view_id` int(11) NOT NULL AUTO_INCREMENT,
  `assignment_grp_dtl` varchar(255) DEFAULT NULL,
  `assignee` varchar(255) DEFAULT NULL,
  `level_id` int(11) DEFAULT NULL,
  `phone_number` varchar(255) DEFAULT NULL,
  `shift_start_time` varchar(10) DEFAULT NULL,
  `shift_end_time` varchar(10) DEFAULT NULL,
  `critical_tkt_count` int(11) DEFAULT NULL,
  `normal_tkt_count` int(11) DEFAULT NULL,
  `shift_logged_dt` timestamp NOT NULL,
  `service_offering` varchar(255) DEFAULT NULL,
  `service_request_count` int(11) DEFAULT NULL,
  PRIMARY KEY (`view_id`)
) 