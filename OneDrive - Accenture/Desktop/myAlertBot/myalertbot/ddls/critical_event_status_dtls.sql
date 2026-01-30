CREATE TABLE `critical_event_status_dtls` (
   id 	int NOT NULL AUTO_INCREMENT,
  `event_id` int NOT NULL ,
  `email_status` varchar(255) DEFAULT NULL,
  `created_time` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;
