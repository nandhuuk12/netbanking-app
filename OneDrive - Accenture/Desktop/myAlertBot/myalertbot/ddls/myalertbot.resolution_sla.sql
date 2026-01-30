create table resolution_sla
(
    incident_id varchar(255) not null,
    business_time_left varchar(255) null,
    business_percentage varchar(255) null,
    business_duration varchar(255) null,
    planned_end_time varchar(255) null,
    sla varchar(255) null,
    state varchar(255) null,
    start_time varchar(255) null,
    schedule varchar(255) null,
    has_breached varchar(100) null,
    constraint resolution_sla_incident_id_uindex
        unique (incident_id)
);

alter table resolution_sla
    add primary key (incident_id);

