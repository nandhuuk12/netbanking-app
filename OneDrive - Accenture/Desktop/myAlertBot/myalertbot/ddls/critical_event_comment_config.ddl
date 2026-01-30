CREATE DATABASE  IF NOT EXISTS `myalertbot` /*!40100 DEFAULT CHARACTER SET utf8 */;
USE `myalertbot`;

DROP TABLE IF EXISTS `critical_event_comments`;

 CREATE TABLE `critical_event_comments` (
  `comment_id` int(11) NOT NULL AUTO_INCREMENT,
  `event_id` int NOT NULL,
  `event_name` varchar(255) NOT NULL,
  `sms_processed` varchar(255) DEFAULT 'N',
  `call_processed` varchar(255) DEFAULT 'N',
  `email_processed` varchar(255) DEFAULT 'N',
 
  `comments` varchar(255) DEFAULT NULL,
  `logged_at` varchar(255) DEFAULT NULL,
 
  PRIMARY KEY (`comment_id`)
) ENGINE=InnoDB AUTO_INCREMENT=62 DEFAULT CHARSET=utf8;


DROP TABLE IF EXISTS `critical_event_config`;

CREATE TABLE `critical_event_config` (
  `config_id` int(11) NOT NULL AUTO_INCREMENT,
  `event_id` int NOT NULL,
  `event_name` varchar(255) NOT NULL,
  `resource_id` varchar(255) NOT NULL,
  `call_number` varchar(255) NOT NULL,
  `sms_number` varchar(255) NOT NULL,
  `email` varchar(255) NOT NULL,
  `logged_at` varchar(255) DEFAULT NULL,
  `sms_flag` varchar(10) DEFAULT false,
  `call_flag` varchar(10) DEFAULT false,
  `email_flag` varchar(10) DEFAULT false,
  PRIMARY KEY (`config_id`)
) ENGINE=InnoDB AUTO_INCREMENT=590 DEFAULT CHARSET=utf8;