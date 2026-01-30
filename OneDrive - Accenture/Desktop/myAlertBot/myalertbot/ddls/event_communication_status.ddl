use myalertbot;

SELECT * FROM myalertbot.auto_assignment_rule_status;
CREATE TABLE `event_communication_status` (
  `event_id` int(11) DEFAULT NULL,
  `call_number` varchar(45) DEFAULT NULL,
  `call_status` varchar(45) DEFAULT NULL,
  `sms_status` varchar(45) DEFAULT NULL,
  `sms_sid` varchar(250) DEFAULT NULL,
  `call_sid` varchar(250) DEFAULT NULL,
  `comm_channel` varchar(45) DEFAULT NULL,
  `logged_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
