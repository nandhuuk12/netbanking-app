CREATE DATABASE  IF NOT EXISTS `myalertbot`;
USE `myalertbot`;
DROP TABLE IF EXISTS `assignment_grp_assignment_status_dtls`;
CREATE TABLE `assignment_grp_assignment_status_dtls` (
   incident_id varchar(255) NOT NULL,
   pred_assgn_grp_dtl varchar(255) default null,
   pred_confidence varchar(25) default '0',
   priority varchar(255) default null,
   assgnmnt_status varchar(255) default null,
   created_time varchar(255) default null,
   last_updated_time varchar(255) default null
) ENGINE=InnoDB DEFAULT CHARSET=utf8;