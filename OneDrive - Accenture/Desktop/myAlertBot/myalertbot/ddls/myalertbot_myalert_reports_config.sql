DROP TABLE IF EXISTS `myalert_reports_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `myalert_reports_config` (
  `filter_options` varchar(100) DEFAULT NULL,
  `db_procedure_name` varchar(50) NOT NULL,
  PRIMARY KEY (`db_procedure_name`)
) 
