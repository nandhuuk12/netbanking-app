
DROP TABLE IF EXISTS `reassign_alert_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `reassign_alert_config` (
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
  `start_day` int(3) NOT NULL DEFAULT '1',
  `end_day` int(3) NOT NULL DEFAULT '7',
  `UPDATED_TIME` varchar(255) DEFAULT NULL,
  `UPDATED_USER_ID` varchar(255) DEFAULT NULL,
  `ENABLED` varchar(255) DEFAULT 'N',
  `description_flag` varchar(2) DEFAULT 'N',
  PRIMARY KEY (`config_id`),
  UNIQUE KEY `ASSGN_GRP_DTL` (`ASSGN_GRP_DTL`,`CRITERIA_DTL`,`alert_id`,`call_number`)
) 