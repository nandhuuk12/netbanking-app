CREATE DATABASE  IF NOT EXISTS `myalertbot`;
USE `myalertbot`;
DROP TABLE IF EXISTS `assignee_prediction_status_dtls`;
CREATE TABLE `assignee_prediction_status_dtls` (
  `incident_id` varchar(255) NOT NULL,
  `assgn_grp_dtl` varchar(255) DEFAULT NULL,
  `priority` varchar(255) DEFAULT NULL,
  `pred_assignee` varchar(25) DEFAULT NULL,
  `pred_confidence` varchar(25) DEFAULT '0',
  `created_time` varchar(255) DEFAULT NULL,
  `last_updated_time` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

