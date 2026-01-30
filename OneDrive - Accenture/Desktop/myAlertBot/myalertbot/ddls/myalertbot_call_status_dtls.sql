DROP TABLE IF EXISTS `call_status_dtls`;
CREATE TABLE `call_status_dtls` (
  `C_ID` int(11) NOT NULL AUTO_INCREMENT,
  `INCIDENT_ID` varchar(255) NOT NULL,
  `CALL_SID` varchar(255) DEFAULT NULL,
  `NUMBER_LEVEL` varchar(255) DEFAULT NULL,
  `STATUS` varchar(255) DEFAULT NULL,
  `PROCESS_STATUS` varchar(255) DEFAULT NULL,
  `CRITERIA_DTL` varchar(255) DEFAULT NULL,
  `assgn_grp_dtl` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`C_ID`)
)