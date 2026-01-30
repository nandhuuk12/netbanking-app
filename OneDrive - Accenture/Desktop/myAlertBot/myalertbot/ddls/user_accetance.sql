create table user_acceptance
(
    logId int auto_increment,
    incidentNumber varchar(255) null,
    assignmentGroup varchar(255) null,
    userId varchar(255) null,
    created varchar(255) null,
    constraint user_acceptance_pk
        primary key (logId)
);

