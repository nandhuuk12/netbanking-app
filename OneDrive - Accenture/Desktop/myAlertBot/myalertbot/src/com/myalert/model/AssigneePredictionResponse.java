package com.myalert.model;

import java.io.Serializable;

public class AssigneePredictionResponse implements Serializable{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	private String incidentNumber;
	private String priority;
	private String assignmentGroup;
	private String assignee;
	private String confidence;
	private String createdTime;
	private String lastUpdatedTime;


	public String getIncidentNumber() {
		return incidentNumber;
	}
	public void setIncidentNumber(String incidentNumber) {
		this.incidentNumber = incidentNumber;
	}
	public String getPriority() {
		return priority;
	}
	public void setPriority(String priority) {
		this.priority = priority;
	}
	public String getAssignmentGroup() {
		return assignmentGroup;
	}
	public void setAssignmentGroup(String assignmentGroup) {
		this.assignmentGroup = assignmentGroup;
	}
	public String getConfidence() {
		return confidence;
	}
	public String getAssignee() {
		return assignee;
	}
	public void setAssignee(String assignee) {
		this.assignee = assignee;
	}
	public void setConfidence(String confidence) {
		this.confidence = confidence;
	}
	public String getCreatedTime() {
		return createdTime;
	}
	public void setCreatedTime(String createdTime) {
		this.createdTime = createdTime;
	}
	public String getLastUpdatedTime() {
		return lastUpdatedTime;
	}
	public void setLastUpdatedTime(String lastUpdatedTime) {
		this.lastUpdatedTime = lastUpdatedTime;
	}
}
