CREATE DATABASE  IF NOT EXISTS `myalertbot` /*!40100 DEFAULT CHARACTER SET utf8 */;
USE `myalertbot`;

DROP TABLE IF EXISTS `event_details`;


CREATE TABLE `event_details` (
  `event_id` int(11) NOT NULL AUTO_INCREMENT,
  `resource_id` varchar(255) NOT NULL,
  `event_name` varchar(255) NOT NULL,
  `event_description` varchar(255) DEFAULT 'default',
  `event_date` varchar(255) NOT NULL,
  `event_start_time` varchar(255) DEFAULT NULL,
  `event_end_time` varchar(255) DEFAULT NULL,
  `level_id` int(11) NOT NULL,
  `email` varchar(255) NOT NULL,
  `call_number` varchar(50) DEFAULT NULL,
  `comm_channel` varchar(100) DEFAULT NULL,
  `logged_at` varchar(255) DEFAULT NULL,
  `processed` varchar(1) DEFAULT 'N',
  PRIMARY KEY (`event_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=latin1;



DROP TABLE IF EXISTS `critical_event_status_dtls`;

 CREATE TABLE `critical_event_status_dtls` (
  `id` int NOT NULL AUTO_INCREMENT,
  `event_id` int NOT NULL ,
  `email_status` varchar(1) DEFAULT 'N',
  `comment` varchar(255) DEFAULT NULL,
  `created_time` TIMESTAMP NOT NULL DEFAULT '0000-00-00 00:00:00',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;