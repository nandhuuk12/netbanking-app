DROP TABLE IF EXISTS `ticket_sla_response`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ticket_sla_response` (
  `priority` varchar(10) DEFAULT NULL,
  `sla_minutes` int(11) DEFAULT NULL,
  `amber_percentage` int(11) DEFAULT NULL,
  `red_percentage` int(11) DEFAULT NULL,
  `soundAlert_percentage` int(11) DEFAULT NULL
) 
