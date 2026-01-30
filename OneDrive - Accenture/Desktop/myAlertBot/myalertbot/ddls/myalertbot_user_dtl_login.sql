DROP TABLE IF EXISTS `user_dtl_login`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_dtl_login` (
  `USER_EMAIL` varchar(255) DEFAULT NULL,
  `PASSWORD` varchar(255) DEFAULT NULL,
  `LOGGED_IN_TIME` varchar(255) DEFAULT NULL,
  `USER_ID` varchar(255) NOT NULL,
  `USER_MOBILE_NUMBER` varchar(255) DEFAULT NULL,
  `ROLE` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`USER_ID`)
) 