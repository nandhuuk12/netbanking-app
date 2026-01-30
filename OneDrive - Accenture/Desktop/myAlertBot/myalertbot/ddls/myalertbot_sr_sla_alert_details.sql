DROP TABLE IF EXISTS `sr_sla_alert_details`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sr_sla_alert_details` (
  `alert_id` int(11) NOT NULL,
  `app_grp_dtl` varchar(255) NOT NULL,
  `ASSGN_GRP_DTL` varchar(255) NOT NULL,
  `CRITERIA_DTL` varchar(255) NOT NULL,
  `start_minutes` int(11) NOT NULL,
  `end_minutes` int(11) DEFAULT NULL,
  `call_number` varchar(255) NOT NULL,
  `offset` int(11) DEFAULT NULL,
  `call_start_time` varchar(10) DEFAULT NULL,
  `call_end_time` varchar(10) DEFAULT NULL,
  `UPDATED_TIME` varchar(255) DEFAULT NULL,
  `UPDATED_USER_ID` varchar(255) DEFAULT NULL,
  `ENABLED` varchar(255) DEFAULT 'N',
  PRIMARY KEY (`ASSGN_GRP_DTL`,`CRITERIA_DTL`,`alert_id`,`call_number`)
) 