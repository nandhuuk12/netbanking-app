package com.myalert.model;

public class SCTask implements Comparable<SCTask> {

	String number;
	String parent;
	String priority;
	String sysCreatedBy;
	String sysCreatedOn;
	String sysUpdatedOn;
	String sysUpdatedBy;
	String openedAt;
	String assignmentGroup;
	String shortDescription;
	String due_date;
	String work_notes;
	String state;
	String service_offering;
	String assignedTo;
	String loggedAt;
	private String ageing;
	private String remainingTime;
	private int ageingMinutes;
	private int remainingMinutes;
	private String applicationGroup;
	private String alertId;
	private String numberLevel;
	private String closed_at;
	private boolean isBASDAssignmentGroup;

	public String getNumber() {
		return number;
	}

	public void setNumber(String number) {
		this.number = number;
	}

	public String getParent() {
		return parent;
	}

	public void setParent(String parent) {
		this.parent = parent;
	}

	public String getPriority() {
		return priority;
	}

	public void setPriority(String priority) {
		this.priority = priority;
	}

	public String getSysCreatedBy() {
		return sysCreatedBy;
	}

	public void setSysCreatedBy(String sysCreatedBy) {
		this.sysCreatedBy = sysCreatedBy;
	}

	public String getSysCreatedOn() {
		return sysCreatedOn;
	}

	public void setSysCreatedOn(String sysCreatedOn) {
		this.sysCreatedOn = sysCreatedOn;
	}

	public String getSysUpdatedOn() {
		return sysUpdatedOn;
	}

	public void setSysUpdatedOn(String sysUpdatedOn) {
		this.sysUpdatedOn = sysUpdatedOn;
	}

	public String getAssignmentGroup() {
		return assignmentGroup;
	}

	public void setAssignmentGroup(String assignmentGroup) {
		this.assignmentGroup = assignmentGroup;
	}

	public String getShortDescription() {
		return shortDescription;
	}

	public void setShortDescription(String shortDescription) {
		this.shortDescription = shortDescription;
	}

	public String getAgeing() {
		return ageing;
	}

	public void setAgeing(String ageing) {
		this.ageing = ageing;
	}

	public String getRemainingTime() {
		return remainingTime;
	}

	public void setRemainingTime(String remainingTime) {
		this.remainingTime = remainingTime;
	}

	public int getAgeingMinutes() {
		return ageingMinutes;
	}

	public void setAgeingMinutes(int ageingMinutes) {
		this.ageingMinutes = ageingMinutes;
	}

	public int getRemainingMinutes() {
		return remainingMinutes;
	}

	public void setRemainingMinutes(int remainingMinutes) {
		this.remainingMinutes = remainingMinutes;
	}

	public String getApplicationGroup() {
		return applicationGroup;
	}

	public void setApplicationGroup(String applicationGroup) {
		this.applicationGroup = applicationGroup;
	}

	public String getAlertId() {
		return alertId;
	}

	public void setAlertId(String alertId) {
		this.alertId = alertId;
	}

	public String getNumberLevel() {
		return numberLevel;
	}

	public void setNumberLevel(String numberLevel) {
		this.numberLevel = numberLevel;
	}

	public String getDue_date() {
		return due_date;
	}

	public void setDue_date(String due_date) {
		this.due_date = due_date;
	}

	public String getWork_notes() {
		return work_notes;
	}

	public void setWork_notes(String work_notes) {
		this.work_notes = work_notes;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getService_offering() {
		return service_offering;
	}

	public void setService_offering(String service_offering) {
		this.service_offering = service_offering;
	}

	public String getAssignedTo() {
		return assignedTo;
	}

	public void setAssignedTo(String assignedTo) {
		this.assignedTo = assignedTo;
	}

	public String getSysUpdatedBy() {
		return sysUpdatedBy;
	}

	public void setSysUpdatedBy(String sysUpdatedBy) {
		this.sysUpdatedBy = sysUpdatedBy;
	}

	public String getOpenedAt() {
		return openedAt;
	}

	public void setOpenedAt(String openedAt) {
		this.openedAt = openedAt;
	}

	public String getLoggedAt() {
		return loggedAt;
	}

	public void setLoggedAt(String loggedAt) {
		this.loggedAt = loggedAt;
	}

	public String getClosed_at() {
		return closed_at;
	}

	public void setClosed_at(String closed_at) {
		this.closed_at = closed_at;
	}

	public boolean isBASDAssignmentGroup() {
		return isBASDAssignmentGroup;
	}

	public void setBASDAssignmentGroup(boolean BASDAssignmentGroup) {
		isBASDAssignmentGroup = BASDAssignmentGroup;
	}

	@Override
	public int compareTo(SCTask scTask) {

		int diff = 0;

		if (!parent.equalsIgnoreCase(scTask.getParent())) {

			diff = parent.compareTo(scTask.getParent());
		}

		return diff;
	}
}
