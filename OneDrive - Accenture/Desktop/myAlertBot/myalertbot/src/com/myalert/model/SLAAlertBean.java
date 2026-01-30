package com.myalert.model;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import lombok.Data;

@Data
public class SLAAlertBean implements Comparable<SLAAlertBean>{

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
	private String weekStartDate;
	private String weekEndDate;
	private int startDay;
	private int endDay;
	private String timeZone;
	private String application;
	private String resourceId;
	private String commChannel;

	public String getResourceId() {
		return resourceId;
	}
	public void setResourceId(String resourceId) {
		this.resourceId = resourceId;
	}
	public String getCommChannel() {
		return commChannel;
	}
	public void setCommChannel(String commChannel) {
		this.commChannel = commChannel;
	}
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
	public int getStartDay() {
		return startDay;
	}
	public void setStartDay(int startDay) {
		this.startDay = startDay;
	}
	public int getEndDay() {
		return endDay;
	}
	public void setEndDay(int endDay) {
		this.endDay = endDay;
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
	public int compareTo(SLAAlertBean slaAlertBean1) {

		int diff = 0;

		if(this.getAssignmentGroup().equalsIgnoreCase(slaAlertBean1.getAssignmentGroup())){
			if(this.getApplication().equalsIgnoreCase(slaAlertBean1.getApplication())){
				if(this.getPriority().equalsIgnoreCase(slaAlertBean1.getPriority())){
					if(this.getStartMinutes()<= slaAlertBean1.getStartMinutes() &&
							this.getEndMinutes() >= slaAlertBean1.getStartMinutes()){

						diff = 0;
					}else{

						diff = (int)(this.getStartMinutes() - slaAlertBean1.getStartMinutes());
					}
				}else{

					diff = this.getPriority().compareTo(slaAlertBean1.getPriority());
				}
			}else{

				diff = this.getApplication().compareTo(slaAlertBean1.getApplication());
			}
		}else{

			diff = this.getAssignmentGroup().compareTo(slaAlertBean1.getAssignmentGroup());
		}
		return diff;
	}

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this, ToStringStyle.SHORT_PREFIX_STYLE);
	}
}
