package com.myalert.model;

import lombok.Data;

@Data
public class IncidentVO {

	String number;
	String short_description;
	String description;
	String opened_at;
	String sys_updated_on;
	String incident_state;
	Link assignment_group;
	String priority;
	String severity;
	Link location;
	String correlation_id;
	Link assigned_to;
	String sys_id;
	String service_offering;
	String sys_updated_by;
	String major_incident_state;
	String resolved_at;
	String closed_at;
}
