use myalertbot;

alter table reassign_alert_config add resource_id varchar(255);

alter table alert_sms_status_log add resource_id varchar(255);


CREATE DATABASE  IF NOT EXISTS `myalertbot` /*!40100 DEFAULT CHARACTER SET utf8 */;
USE `myalertbot`;

DROP TABLE IF EXISTS `event_details`;

CREATE TABLE `event_details` (
                                 `event_id` int(11) NOT NULL AUTO_INCREMENT,
                                 `event_name` varchar(255) NOT NULL,
                                 `event_description` varchar(255) DEFAULT 'default',
                                 `event_date` varchar(255) NOT NULL,
                                 `event_start_time` timestamp NOT NULL,
                                 `event_end_time` timestamp NOT NULL,
                                 `level_id` int NOT NULL,
                                 `email` varchar(255) NOT NULL,
                                 `call_number` varchar(50) NULL,
                                 `comm_channel` varchar(100) NULL,
                                 `logged_at` varchar(255) DEFAULT NULL,
                                 `processed` varchar(1) DEFAULT 'N',
                                 PRIMARY KEY (`event_id`)
) ENGINE=InnoDB AUTO_INCREMENT=582 DEFAULT CHARSET=utf8;



DROP TABLE IF EXISTS `critical_event_status_dtls`;

CREATE TABLE `critical_event_status_dtls` (
                                              `id` int NOT NULL AUTO_INCREMENT,
                                              `event_id` int NOT NULL ,
                                              `email_status` varchar(1) DEFAULT 'N',
                                              `comment` varchar(255) DEFAULT NULL,
                                              `created_time` TIMESTAMP NOT NULL DEFAULT '0000-00-00 00:00:00',
                                              PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;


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

CREATE TABLE `critical_incident_comments` (
                                              `comment_id` int(11) NOT NULL AUTO_INCREMENT,
                                              `incident_id` varchar(255) NOT NULL,
                                              `ASSGN_GRP_DTL` varchar(255) NOT NULL,
                                              `application_dtl` varchar(255) DEFAULT 'default',
                                              `CRITERIA_DTL` varchar(255) NOT NULL,
                                              `servicenow_flag` varchar(255) DEFAULT NULL,
                                              `sms_flag` varchar(255) DEFAULT NULL,
                                              `call_flag` varchar(255) DEFAULT NULL,
                                              `email_flag` varchar(255) DEFAULT NULL,
                                              `teams_channel_flag` varchar(255) DEFAULT NULL,
                                              `servicenow_processed` varchar(255) DEFAULT NULL,
                                              `sms_processed` varchar(255) DEFAULT NULL,
                                              `call_processed` varchar(255) DEFAULT NULL,
                                              `email_processed` varchar(255) DEFAULT NULL,
                                              `teams_channel_processed` varchar(255) DEFAULT NULL,
                                              `comments` varchar(255) DEFAULT NULL,
                                              `logged_at` varchar(255) DEFAULT NULL,
                                              PRIMARY KEY (`comment_id`)
) ENGINE=InnoDB AUTO_INCREMENT=60 DEFAULT CHARSET=utf8;

CREATE TABLE `critical_incident_config` (
                                            `config_id` int NOT NULL AUTO_INCREMENT,
                                            `alert_id` int NOT NULL DEFAULT '0',
                                            `ASSGN_GRP_DTL` varchar(255) NOT NULL,
                                            `application_dtl` varchar(255) DEFAULT 'default',
                                            `CRITERIA_DTL` varchar(255) NOT NULL,
                                            `resource_id` varchar(255) NOT NULL,
                                            `call_number` varchar(255) NULL,
                                            `sms_number` varchar(255) NULL,
                                            `email` varchar(255) NULL,
                                            `teams_channel` mediumtext NULL,
                                            `logged_at` varchar(255) DEFAULT NULL,
                                            `sms_flag` varchar(255) DEFAULT false,
                                            `call_flag` varchar(255) DEFAULT false,
                                            `email_flag` varchar(255) DEFAULT false,
                                            `teams_channel_flag` varchar(255) DEFAULT false,
                                            PRIMARY KEY (`config_id`)
) ENGINE=InnoDB AUTO_INCREMENT=588 DEFAULT CHARSET=utf8;


use myalertbot;
alter table call_alert_status_dtls add column resource_id varchar(255);
alter table sms_alert_status_dtls add column resource_id varchar(255);
alter table sla_alert_status_dtls add column resource_id varchar(255);
alter table sla_sms_alert_status_dtls add column resource_id varchar(255);
alter table sla_response_alert_status_dtls add column resource_id varchar(255);
alter table sla_sms_response_alert_status_dtls add column resource_id varchar(255);
alter table alert_call_status_log add column resource_id varchar(255);
alter table alert_sms_status_log add column resource_id varchar(255);

alter table call_alert_config add column resource_id varchar(255);
alter table sla_alert_details add column resource_id varchar(255);
alter table sla_response_alert_details add column resource_id varchar(255);
alter table alert_config add column resource_id varchar(255);
alter table sms_config add column resource_id varchar(255);
alter table reassign_alert_config add column resource_id varchar(255);
alter table alert_log add column resource_id varchar(255);