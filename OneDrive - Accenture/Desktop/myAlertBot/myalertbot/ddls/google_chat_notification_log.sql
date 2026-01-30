create table google_chat_incident_notification_log
(
    id               int auto_increment,
    number           varchar(255) null,
    assignment_group varchar(255) null,
    priority         varchar(255) null,
    userId           varchar(255) null,
    created_time     varchar(255) null,
    constraint google_chat_incident_notification_log_id_uindex
        unique (id)
);

alter table google_chat_incident_notification_log
    add primary key (id);