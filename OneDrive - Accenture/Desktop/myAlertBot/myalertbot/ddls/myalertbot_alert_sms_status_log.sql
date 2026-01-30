
DROP TABLE IF EXISTS `alert_sms_status_log`;
CREATE TABLE `alert_sms_status_log` (
  `log_id` int(11) NOT NULL AUTO_INCREMENT,
  `ALERT_ID` varchar(50) DEFAULT NULL,
  `ALERT_TYPE_ID` int(11) DEFAULT NULL,
  `ASSGN_GRP_DTL` varchar(255) DEFAULT NULL,
  `SMS_NUMBER` varchar(255) DEFAULT NULL,
  `CRITERIA_DTL` varchar(255) DEFAULT NULL,
  `sms_time` varchar(255) DEFAULT NULL,
  `level_id` int(11) DEFAULT NULL,
  `SMS_SID` varchar(255) DEFAULT NULL,
  `call_status` varchar(255) DEFAULT NULL,
  `call_process_status` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`log_id`)
)