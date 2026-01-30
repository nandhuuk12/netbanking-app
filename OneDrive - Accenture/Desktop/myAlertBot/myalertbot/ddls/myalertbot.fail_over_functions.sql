create table fail_over_functions
(
    name    varchar(255) not null,
    enabled varchar(2)   not null
);

insert into fail_over_functions values ('Primary Communication','Y'),
                                       ('Response SLA','Y'),
                                       ('Resolution SLA','Y'),
                                       ('Incident AutoAssignment','Y'),
                                       ('Service Request AutoAssignment','Y');