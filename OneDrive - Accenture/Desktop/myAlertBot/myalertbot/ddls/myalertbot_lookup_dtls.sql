DROP TABLE IF EXISTS `lookup_dtls`;
CREATE TABLE `lookup_dtls` (
  `ID` varchar(2) NOT NULL,
  `LOOKUP_ID` varchar(13) NOT NULL,
  `LOOKUP_NAME` varchar(45) NOT NULL,
  `LOOKUP_VALUE` varchar(45) NOT NULL,
  `DATATYPE` varchar(8) DEFAULT NULL,
  `ENABLED` varchar(7) NOT NULL,
  PRIMARY KEY (`ID`)
)