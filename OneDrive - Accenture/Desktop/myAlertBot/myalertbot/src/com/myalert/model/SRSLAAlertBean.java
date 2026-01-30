package com.myalert.model;

public class SRSLAAlertBean implements Comparable<SRSLAAlertBean> {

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
	private String enabled = "N";
	private String ageing;
	private String remainingTime;
	private String callStartTime;
	private String callEndTime;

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

	private String serviceReqNo;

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

	public String getServiceReqNo() {
		return serviceReqNo;
	}

	public void setServiceReqNo(String serviceReqNo) {
		this.serviceReqNo = serviceReqNo;
	}

	@Override
	public int compareTo(SRSLAAlertBean srSLAAlertBean1) {

		int diff = 0;

		if (this.getAssignmentGroup().equalsIgnoreCase(srSLAAlertBean1.getAssignmentGroup())) {
				if (this.getStartMinutes() <= srSLAAlertBean1.getStartMinutes()
						&& this.getEndMinutes() >= srSLAAlertBean1.getStartMinutes()) {

					diff = 0;
				} else {

					diff = (int) (this.getStartMinutes() - srSLAAlertBean1.getStartMinutes());
				}
		} else {

			diff = this.getAssignmentGroup().compareTo(srSLAAlertBean1.getAssignmentGroup());
		}
		return diff;
	}

}
