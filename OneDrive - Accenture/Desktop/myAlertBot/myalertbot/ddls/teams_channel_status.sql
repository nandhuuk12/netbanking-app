create table if not exists teams_channel_communication_status
(
    id int auto_increment
        primary key,
    incident_id varchar(100) null,
    feature varchar(200) null,
    assignment_group varchar(200) null,
    message text null,
    webhook_link text null,
    created_time varchar(100) null
);
alter table assignment_group_mapping
    add teams_channel text null;

insert into fail_over_functions values ('teams_channel_communication','Y');