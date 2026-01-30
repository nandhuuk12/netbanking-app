DROP TABLE IF EXISTS `resolution_service_category`;
CREATE TABLE `resolution_service_category` (
  `SERVICE_TYPE` varchar(255) NOT NULL,
  `PRIORITY` varchar(255) DEFAULT NULL,
  `ALERT_LEVEL` int(11) DEFAULT NULL,
  `START_MINUTES` int(11) DEFAULT NULL,
  `END_MINUTES` int(11) DEFAULT NULL
) 