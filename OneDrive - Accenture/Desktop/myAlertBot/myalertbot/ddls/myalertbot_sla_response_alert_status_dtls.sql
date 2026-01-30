DROP TABLE IF EXISTS `sla_response_alert_status_dtls`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sla_response_alert_status_dtls` (
  `COMM_ID` int(11) NOT NULL AUTO_INCREMENT,
  `INCIDENT_ID` varchar(255) DEFAULT NULL,
  `ASSGN_GRP_DTL` varchar(255) DEFAULT NULL,
  `CALL_NUMBER` varchar(255) DEFAULT NULL,
  `CALL_SID` varchar(255) DEFAULT NULL,
  `CALL_STATUS` varchar(255) DEFAULT NULL,
  `CALL_PROCESS_STATUS` varchar(255) DEFAULT NULL,
  `SMS_NUMBER` varchar(255) DEFAULT NULL,
  `SMS_STATUS` varchar(255) DEFAULT NULL,
  `COMM_CHANNEL` varchar(255) DEFAULT NULL,
  `CRITERIA_DTL` varchar(255) DEFAULT NULL,
  `call_time` varchar(255) DEFAULT NULL,
  `alert_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`COMM_ID`)
)
