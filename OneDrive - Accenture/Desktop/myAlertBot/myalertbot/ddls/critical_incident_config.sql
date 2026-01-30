CREATE TABLE `critical_incident_config` (
  `config_id` int NOT NULL AUTO_INCREMENT,
  `alert_id` int NOT NULL DEFAULT '0',
  `ASSGN_GRP_DTL` varchar(255) NOT NULL,
  `application_dtl` varchar(255) DEFAULT 'default',
  `CRITERIA_DTL` varchar(255) NOT NULL,
  `resource_id` varchar(255) NOT NULL,
  `call_number` varchar(255) NULL,
  `sms_number` varchar(255) NULL,
  `email` varchar(255) NULL,
  `teams_channel` mediumtext NULL,
  `logged_at` varchar(255) DEFAULT NULL,
  `sms_flag` varchar(255) DEFAULT false,
  `call_flag` varchar(255) DEFAULT false,
  `email_flag` varchar(255) DEFAULT false,
  `teams_channel_flag` varchar(255) DEFAULT false,
  PRIMARY KEY (`config_id`)
) ENGINE=InnoDB AUTO_INCREMENT=588 DEFAULT CHARSET=utf8;
