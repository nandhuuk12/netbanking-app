package com.myalert.model;

public class SMSAlertBean implements Comparable<SMSAlertBean>{

	private long alertId;
	private String applicationGroup;
	private String assignmentGroup;
	private String priority;
	private long startMinutes;
	private long endMinutes;
	private int offset;
	private String callNumber;
	private String updatedOn;
    private String updatedBy;
    private String enabled="N";
    private String ageing;
    private String remainingTime;
    private String callStartTime;
    private String callEndTime;
    private String commChannel; //Changes for Cardinal


    public String getCommChannel() {
		return commChannel;
	}
	public void setCommChannel(String commChannel) {
		this.commChannel = commChannel;
	}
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
	public String getRemainingTime() {
		return remainingTime;
	}
	public void setRemainingTime(String remainingTime) {
		this.remainingTime = remainingTime;
	}
	public String getAgeing() {
		return ageing;
	}
	public void setAgeing(String ageing) {
		this.ageing = ageing;
	}
	private String incidentNumber;

	public String getUpdatedOn() {
		return updatedOn;
	}
	public void setUpdatedOn(String updatedOn) {
		this.updatedOn = updatedOn;
	}
	public String getUpdatedBy() {
		return updatedBy;
	}
	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}
	public String getEnabled() {
		return enabled;
	}
	public void setEnabled(String enabled) {
		this.enabled = enabled;
	}
	public long getAlertId() {
		return alertId;
	}
	public void setAlertId(long alertId) {
		this.alertId = alertId;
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
	public String getPriority() {
		return priority;
	}
	public void setPriority(String priority) {
		this.priority = priority;
	}
	public long getStartMinutes() {
		return startMinutes;
	}
	public void setStartMinutes(long startMinutes) {
		this.startMinutes = startMinutes;
	}
	public long getEndMinutes() {
		return endMinutes;
	}
	public void setEndMinutes(long endMinutes) {
		this.endMinutes = endMinutes;
	}
	public int getOffset() {
		return offset;
	}
	public void setOffset(int offset) {
		this.offset = offset;
	}
	public String getCallNumber() {
		return callNumber;
	}
	public void setCallNumber(String callNumber) {
		this.callNumber = callNumber;
	}

	public String getIncidentNumber() {
		return incidentNumber;
	}
	public void setIncidentNumber(String incidentNumber) {
		this.incidentNumber = incidentNumber;
	}
	@Override
	public int compareTo(SMSAlertBean smsAlertBean) {

		int diff = 0;

		if (this.getAssignmentGroup().equalsIgnoreCase(smsAlertBean.getAssignmentGroup())) {

			if (this.getPriority().equalsIgnoreCase(smsAlertBean.getPriority())) {

				if (this.getStartMinutes() <= smsAlertBean.getStartMinutes() &&
						this.getEndMinutes() >= smsAlertBean.getStartMinutes()) {

					diff = 0;
				} else {

					diff = (int) (this.getStartMinutes() - smsAlertBean.getStartMinutes());
				}

			} else {

				diff = this.getPriority().compareTo(smsAlertBean.getPriority());
			}
		} else {

			diff = this.getAssignmentGroup().compareTo(smsAlertBean.getAssignmentGroup());
		}
		return diff;
	}
}
