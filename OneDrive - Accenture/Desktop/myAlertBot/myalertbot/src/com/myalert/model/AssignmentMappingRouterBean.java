package com.myalert.model;

import lombok.Builder;
import lombok.Data;



@Builder
@Data
public class AssignmentMappingRouterBean implements Comparable<AssignmentMappingRouterBean>{

	private String applicationGroup;
	private String assignmentGroup;
	private String assignee;
	private String enabled;
	private String weekStartDate;
	private String weekEndDate;
	private Integer startDay;
	private Integer endDay;
	private String timeZone;
	private int priority;
	private String application;
	private String shiftStartTime;
	private String shiftEndTime;




	public String getWeekStartDate() {
		return weekStartDate;
	}

	public void setWeekStartDate(String weekStartDate) {
		this.weekStartDate = weekStartDate;
	}

	public String getWeekEndDate() {
		return weekEndDate;
	}

	public void setWeekEndDate(String weekEndDate) {
		this.weekEndDate = weekEndDate;
	}



	public Integer getStartDay() {
		return startDay;
	}

	public void setStartDay(Integer startDay) {
		this.startDay = startDay;
	}

	public Integer getEndDay() {
		return endDay;
	}

	public void setEndDay(Integer endDay) {
		this.endDay = endDay;
	}

	public String getTimeZone() {
		return timeZone;
	}

	public void setTimeZone(String timeZone) {
		this.timeZone = timeZone;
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
	public int compareTo(AssignmentMappingRouterBean mapping) {

		int diff = 0;
		if (this.getWeekStartDate().equalsIgnoreCase(mapping.getWeekStartDate())
				&& this.getWeekEndDate().equalsIgnoreCase(mapping.getWeekEndDate())) {
			if (this.getAssignmentGroup().equalsIgnoreCase(mapping.getAssignmentGroup())) {
				diff = 0;
			} else {
				diff = this.getAssignmentGroup().compareToIgnoreCase(mapping.getAssignmentGroup());
			}
		} else {
			diff = -1;
		}
		return diff;

	}
}
