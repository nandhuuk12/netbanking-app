alter table call_alert_status_dtls add column resource_id varchar(255);
alter table sms_alert_status_dtls add column resource_id varchar(255);
alter table sla_alert_status_dtls add column resource_id varchar(255);
alter table sla_sms_alert_status_dtls add column resource_id varchar(255);
alter table sla_response_alert_status_dtls add column resource_id varchar(255);
alter table sla_sms_response_alert_status_dtls add column resource_id varchar(255);
alter table alert_call_status_log add column resource_id varchar(255);
alter table alert_sms_status_log add column resource_id varchar(255);

alter table call_alert_config add column resource_id varchar(255);
alter table sla_alert_details add column resource_id varchar(255);
alter table sla_response_alert_details add column resource_id varchar(255);
alter table alert_config add column resource_id varchar(255);
alter table sms_config add column resource_id varchar(255);
alter table reassign_alert_config add column resource_id varchar(255);
alter table alert_log add column resource_id varchar(255);
