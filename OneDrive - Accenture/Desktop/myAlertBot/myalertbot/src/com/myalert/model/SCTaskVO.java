package com.myalert.model;

import lombok.Data;

@Data
public class SCTaskVO {

	String number;
	String request_item;
	String priority;
	String sys_updated_on;
	String sys_updated_by;
	String assignment_group;
	String short_description;
	String due_date;
	String state;
	String service_offering;
	String assigned_to;
	String opened_at;
	String closed_at;
}
