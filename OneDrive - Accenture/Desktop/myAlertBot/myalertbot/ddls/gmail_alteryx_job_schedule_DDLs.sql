create table gmail_default_alert
(
    region varchar(100) null,
    description varchar(1000) null
);

INSERT INTO myalertbot.gmail_default_alert (region, description) VALUES ('EMEA', 'The 000_MasterIncrementalRefresh (EMEA) is long running than expected. Please have a look into this issue');
INSERT INTO myalertbot.gmail_default_alert (region, description) VALUES ('NALA', 'The 000_MasterIncrementalRefresh (NALA) is long running than expected. Please have a look into this issue');
INSERT INTO myalertbot.gmail_default_alert (region, description) VALUES ('APAC', 'The 000_MasterIncrementalRefresh (APAC) is long running than expected. Please have a look into this issue');
INSERT INTO myalertbot.gmail_default_alert (region, description) VALUES ('APAC2', 'The 000_MasterIncrementalRefresh (APAC2) is long running than expected. Please have a look into this issue');
INSERT INTO myalertbot.gmail_default_alert (region, description) VALUES ('ALL', 'The 000_MasterFullRefresh is long running than expected. Please have a look into this issue');

create table if not exists gmail_default_alert_log
(
    id int auto_increment
        primary key,
    region varchar(100) null,
    logged_at timestamp default '0000-00-00 00:00:00' not null
);

create table if not exists alteryx_job_schedule
(
    region varchar(200) null,
    job_start_time varchar(200) null,
    job_end_time varchar(200) null
);
INSERT INTO alteryx_job_schedule (`region`,`job_start_time`,`job_end_time`) VALUES ('EMEA_JOB_CHECK','05:29:00','05:31:00');
INSERT INTO alteryx_job_schedule (`region`,`job_start_time`,`job_end_time`) VALUES ('NALA_JOB_CHECK','13:29:00','13:31:00');
INSERT INTO alteryx_job_schedule (`region`,`job_start_time`,`job_end_time`) VALUES ('APAC_JOB_CHECK','18:59:00','19:01:00');
INSERT INTO alteryx_job_schedule (`region`,`job_start_time`,`job_end_time`) VALUES ('APAC2_JOB_CHECK','23:29:00','23:31:00');
INSERT INTO alteryx_job_schedule (`region`,`job_start_time`,`job_end_time`) VALUES ('EMEA_SUN_JOB_CHECK','07:59:00','08:01:00');
INSERT INTO alteryx_job_schedule (`region`,`job_start_time`,`job_end_time`) VALUES ('EMEA_JOB_CHECK_DB','03:30:00','05:30:00');
INSERT INTO alteryx_job_schedule (`region`,`job_start_time`,`job_end_time`) VALUES ('NALA_JOB_CHECK_DB','11:30:00','13:30:00');
INSERT INTO alteryx_job_schedule (`region`,`job_start_time`,`job_end_time`) VALUES ('APAC_JOB_CHECK_DB','17:00:00','19:00:00');
INSERT INTO alteryx_job_schedule (`region`,`job_start_time`,`job_end_time`) VALUES ('EMEA_SUN_JOB_CHECK_DB','02:30:00','08:00:00');
INSERT INTO alteryx_job_schedule (`region`,`job_start_time`,`job_end_time`) VALUES ('APAC2_JOB_CHECK_DB','21:30:30','23:30:00');


