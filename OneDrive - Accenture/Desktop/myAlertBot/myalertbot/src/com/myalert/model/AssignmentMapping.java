package com.myalert.model;

import lombok.Data;

@Data
public class AssignmentMapping implements Comparable<AssignmentMapping>{

	private String applicationGroup;
	private String assignmentGroup;
	private String assignee;
	private String enabled;
	private String callStartTime;
    private String callEndTime;
	private String application;
	private String priority;
	private String shiftStartTime;
	private String shiftEndTime;
	private String weekStartDate;
	private String weekEndDate;
	private int startDay;
	private int endDay;

    public String getCallStartTime() {
		return callStartTime;
	}
	public void setCallStartTime(String callStartTime) {
		this.callStartTime = callStartTime;
	}
	public String getCallEndTime() {
		return callEndTime;
	}
	public void setCallEndTime(String callEndTime) {
		this.callEndTime = callEndTime;
	}
	public String getEnabled() {
		return enabled;
	}
	public void setEnabled(String enabled) {
		this.enabled = enabled;
	}
	public String getApplicationGroup() {
		return applicationGroup;
	}
	public void setApplicationGroup(String applicationGroup) {
		this.applicationGroup = applicationGroup;
	}
	public String getAssignmentGroup() {
		return assignmentGroup;
	}
	public void setAssignmentGroup(String assignmentGroup) {
		this.assignmentGroup = assignmentGroup;
	}
	public String getAssignee() {
		return assignee;
	}
	public void setAssignee(String assignee) {
		this.assignee = assignee;
	}
	@Override
	public int compareTo(AssignmentMapping mapping) {

		int diff = 0;

		if(assignmentGroup.equalsIgnoreCase(mapping.getAssignmentGroup())){
			if(priority.equalsIgnoreCase(mapping.getPriority())){
				if(application.equalsIgnoreCase(mapping.getApplication())){

					diff = 0;
				}else{

					diff = application.compareToIgnoreCase(mapping.getApplication());
				}
			}else{

				diff = priority.compareToIgnoreCase(mapping.getPriority());
			}
		}else{

			diff = assignmentGroup.compareToIgnoreCase(mapping.getAssignmentGroup());
		}

		return diff;
	}
	@Override
	public String toString() {
		// TODO Auto-generated method stub
		return "assg Group: " + this.assignmentGroup + ", assignee: " + this.assignee + ", call_start_time: "
				+ this.callStartTime + ", call_end_time: " + this.callEndTime +  ", enabled: " + this.enabled;

	}


}
