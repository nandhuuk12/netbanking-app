package com.myalert.model;

import lombok.Data;

@Data
public class SLAResponseAlertRouterBean implements Comparable<SLAResponseAlertRouterBean> {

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
	private String weekStartDate;
	private String weekEndDate;
	private Integer startDay;
	private Integer endDay;
	private String commChannel;
	private String timeZone;
	private String application;
	private String resourceId;

	public String getApplication() {
		return application;
	}

	public void setApplication(String application) {
		this.application = application;
	}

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

	public String getCommChannel() {
		return commChannel;
	}

	public void setCommChannel(String commChannel) {
		this.commChannel = commChannel;
	}

	public String getTimeZone() {
		return timeZone;
	}

	public void setTimeZone(String timeZone) {
		this.timeZone = timeZone;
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
	public int compareTo(SLAResponseAlertRouterBean srSLAAlertBean1) {
		int diff = 0;
		if (this.getWeekStartDate().equalsIgnoreCase(srSLAAlertBean1.getWeekStartDate())
				&& this.getWeekEndDate().equalsIgnoreCase(srSLAAlertBean1.getWeekEndDate())) {
			if (this.getAssignmentGroup().equalsIgnoreCase(srSLAAlertBean1.getAssignmentGroup())) {
				if (this.getPriority().equalsIgnoreCase(srSLAAlertBean1.getPriority())) {
					diff = 0;
				} else {
					diff = this.getPriority().compareTo(srSLAAlertBean1.getPriority());
				}
			} else {
				diff = this.getAssignmentGroup().compareTo(srSLAAlertBean1.getAssignmentGroup());
			}
		} else {
			diff = -1;
		}
		return diff;
	}
}
