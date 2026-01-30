-- auto-generated definition
create table assignment_group_replacement_log
(
    replacementId        int auto_increment
        primary key,
    incidentNumber       varchar(100) null,
    old_assignment_group varchar(255) null,
    new_assignment_group varchar(255) null,
    created_time         varchar(255) null
);

-- auto-generated definition
create table sr_assignment_group_replacement_log
(
    replacementId        int auto_increment
        primary key,
    srNumber             varchar(100) null,
    old_assignment_group varchar(255) null,
    new_assignment_group varchar(255) null,
    created_time         varchar(255) null
);

-- auto-generated definition
create table replacement_assignment_group
(
    replacementId                int auto_increment
        primary key,
    assignment_group             varchar(255) null,
    replacement_assignment_group varchar(255) null,
    service_offering             varchar(255) null
);

use myalertbot;
INSERT INTO replacement_assignment_group (service_offering,assignment_group,replacement_assignment_group) VALUES ('DIA Global P1U Operations','DIA SAP L1 Team SC-BAS-Solution Maintenance','DIA Global ERP Basis Team - Solution Maintenance');
INSERT INTO replacement_assignment_group (service_offering,assignment_group,replacement_assignment_group) VALUES ('DIA Global P1U Manufacturing','DIA SAP L1 Team SC-BAS-Solution Maintenance','DIA SAP MFG Team-Solution Maintenance');
INSERT INTO replacement_assignment_group (service_offering,assignment_group,replacement_assignment_group) VALUES ('DIA Global P1U Quality Control','DIA SAP L1 Team SC-BAS-Solution Maintenance','DIA SAP QC Team-Solution Maintenance');
INSERT INTO replacement_assignment_group (service_offering,assignment_group,replacement_assignment_group) VALUES ('DIA Global P1U Quality Regulatory','DIA SAP L1 Team SC-BAS-Solution Maintenance','DIA SAP Q&R Team-Solution Maintenance');
INSERT INTO replacement_assignment_group (service_offering,assignment_group,replacement_assignment_group) VALUES ('DIA Global P1U Sales and Distribution','DIA SAP L1 Team SC-BAS-Solution Maintenance','DIA SAP SD Team-Solution Maintenance');
INSERT INTO replacement_assignment_group (service_offering,assignment_group,replacement_assignment_group) VALUES ('DIA Global P1U Site Services','DIA SAP L1 Team SC-BAS-Solution Maintenance','DIA SAP SSRV Team-Solution Maintenance');
INSERT INTO replacement_assignment_group (service_offering,assignment_group,replacement_assignment_group) VALUES ('DIA Global P1U PLM Document Management','DIA SAP L1 Team SC-BAS-Solution Maintenance','DIA SAP PLM DM Team-Solution Maintenance');
INSERT INTO replacement_assignment_group (service_offering,assignment_group,replacement_assignment_group) VALUES ('DIA Global P1U Financial Compliance','DIA SAP L1 Team SC-BAS-Solution Maintenance','DIA SAP FiCo Team-Solution Maintenance');
INSERT INTO replacement_assignment_group (service_offering,assignment_group,replacement_assignment_group) VALUES ('DIA Global P1U Authorization','DIA SAP L1 Team SC-BAS-Solution Maintenance','DIA SAP SecAdm Team');
INSERT INTO replacement_assignment_group (service_offering,assignment_group,replacement_assignment_group) VALUES ('Dia Global SAP Security','DIA SAP L1 Team SC-BAS-Solution Maintenance','DIA SAP SecAdm Team');
INSERT INTO replacement_assignment_group (service_offering,assignment_group,replacement_assignment_group) VALUES ('DIA Global P1U Planning','DIA SAP L1 Team SC-BAS-Solution Maintenance','DIA SAP PLNG Team-Solution Maintenance');
INSERT INTO replacement_assignment_group (service_offering,assignment_group,replacement_assignment_group) VALUES ('DIA Global P1U PLM Change Control','DIA SAP L1 Team SC-BAS-Solution Maintenance','DIA SAP PLM CC Team-Solution Maintenance');
INSERT INTO replacement_assignment_group (service_offering,assignment_group,replacement_assignment_group) VALUES ('DIA Global P1U Inventory and Warehouse Mgmt','DIA SAP L1 Team SC-BAS-Solution Maintenance','DIA SAP IM/WM Team-Solution Maintenance');
INSERT INTO replacement_assignment_group (service_offering,assignment_group,replacement_assignment_group) VALUES ('DIA Global P1U Finance and Controlling','DIA SAP L1 Team SC-BAS-Solution Maintenance','DIA SAP FiCo Team-Solution Maintenance');
INSERT INTO replacement_assignment_group (service_offering,assignment_group,replacement_assignment_group) VALUES ('DIA Global P1U Technical Excellence','DIA SAP L1 Team SC-BAS-Solution Maintenance','DIA SAP SD Team-Solution Maintenance');
INSERT INTO replacement_assignment_group (service_offering,assignment_group,replacement_assignment_group) VALUES ('DIA Global P1U PLM Configuration Management','DIA SAP L1 Team SC-BAS-Solution Maintenance','DIA SAP PLM CM Team-Solution Maintenance');





