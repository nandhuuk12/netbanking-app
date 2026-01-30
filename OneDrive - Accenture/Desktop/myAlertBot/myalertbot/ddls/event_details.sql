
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
