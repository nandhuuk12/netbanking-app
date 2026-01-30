DROP TABLE IF EXISTS `sms_status_dtls`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sms_status_dtls` (
  `C_ID` int(11) NOT NULL AUTO_INCREMENT,
  `INCIDENT_ID` varchar(255) NOT NULL,
  `SMS_SID` varchar(255) DEFAULT NULL,
  `NUMBER_LEVEL` varchar(255) DEFAULT NULL,
  `STATUS` varchar(255) DEFAULT NULL,
  `PROCESS_STATUS` varchar(255) DEFAULT NULL,
  `CRITERIA_DTL` varchar(255) DEFAULT NULL,
  `assgn_grp_dtl` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`C_ID`)
)
