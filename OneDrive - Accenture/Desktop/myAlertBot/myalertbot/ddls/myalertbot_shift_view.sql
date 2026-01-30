
DROP TABLE IF EXISTS `shift_view`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `shift_view` (
  `view_id` int(11) NOT NULL AUTO_INCREMENT,
  `assignment_grp_dtl` varchar(255) DEFAULT NULL,
  `assignee` varchar(255) DEFAULT NULL,
  `level_id` int(11) DEFAULT NULL,
  `phone_number` varchar(255) DEFAULT NULL,
  `shift_start_time` varchar(10) DEFAULT NULL,
  `shift_end_time` varchar(10) DEFAULT NULL,
  `critical_tkt_count` int(11) DEFAULT NULL,
  `normal_tkt_count` int(11) DEFAULT NULL,
  `service_offering` varchar(255) DEFAULT NULL,
  `service_request_count` int(11) DEFAULT NULL,
  PRIMARY KEY (`view_id`)
) 