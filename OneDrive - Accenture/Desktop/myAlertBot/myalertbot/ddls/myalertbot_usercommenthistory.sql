DROP TABLE IF EXISTS `usercommenthistory`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usercommenthistory` (
  `INCIDENT_ID` varchar(255) NOT NULL,
  `logged_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `USERCOMMENTS` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`INCIDENT_ID`)
) 
