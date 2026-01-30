package com.myalert.model;

import lombok.Data;

@Data
public class AlertCallStatusLog {

	private int logID;
	private String alertID;
	private int levelID;
	private int alertTypeID;
	private String assignmentGroup;
	private String priority;
	private String callNumber;
	private String callTime;
	private String callSID;
	private String callStatus;
	private String callProcessStatus;
	private String resourceId;

	public String getCallStatus() {
		return callStatus;
	}
	public void setCallStatus(String callStatus) {
		this.callStatus = callStatus;
	}
	public String getCallProcessStatus() {
		return callProcessStatus;
	}
	public void setCallProcessStatus(String callProcessStatus) {
		this.callProcessStatus = callProcessStatus;
	}
	public int getLogID() {
		return logID;
	}
	public void setLogID(int logID) {
		this.logID = logID;
	}
	public String getAlertID() {
		return alertID;
	}
	public void setAlertID(String alertID) {
		this.alertID = alertID;
	}
	public int getLevelID() {
		return levelID;
	}
	public void setLevelID(int levelID) {
		this.levelID = levelID;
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
	public String getCallNumber() {
		return callNumber;
	}
	public void setCallNumber(String callNumber) {
		this.callNumber = callNumber;
	}
	public String getCallTime() {
		return callTime;
	}
	public void setCallTime(String callTime) {
		this.callTime = callTime;
	}
	public String getCallSID() {
		return callSID;
	}
	public void setCallSID(String callSID) {
		this.callSID = callSID;
	}
	public int getAlertTypeID() {
		return alertTypeID;
	}
	public void setAlertTypeID(int alertTypeID) {
		this.alertTypeID = alertTypeID;
	}

}
