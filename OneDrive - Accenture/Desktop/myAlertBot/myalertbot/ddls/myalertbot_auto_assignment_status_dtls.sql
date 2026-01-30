DROP TABLE IF EXISTS `auto_assignment_status_dtls`;
CREATE TABLE `auto_assignment_status_dtls` (
  `incident_id` varchar(255) NOT NULL,
  `priority` int(10) DEFAULT NULL,
  `assgn_grp_dtl` varchar(255) DEFAULT NULL,
  `assignee` varchar(255) DEFAULT NULL,
  `assgnmnt_status` varchar(255) DEFAULT NULL,
  `created_time` varchar(255) DEFAULT NULL,
  `last_updated_time` varchar(255) DEFAULT NULL
)