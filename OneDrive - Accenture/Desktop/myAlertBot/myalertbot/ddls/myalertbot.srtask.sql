create table srtasklog
(
    srtask_id varchar(100) not null primary key,
    short_description varchar(255) null,
    request_item varchar(100) null,
    assigned_to varchar(100) null,
    service_offering varchar(255) null,
    due_date varchar(100) null,
    priority int null,
    opened_at varchar(100) null,
    updated_at varchar(100) null,
    state varchar(100) null,
    logged_at varchar(100) null,
    updated_by varchar(255) null,
    assignment_group varchar(255) null,
    previous_state varchar(100) null,
    responded_at varchar(100) null
)charset=utf8;
