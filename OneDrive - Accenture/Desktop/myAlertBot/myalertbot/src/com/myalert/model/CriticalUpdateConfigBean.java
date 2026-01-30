package com.myalert.model;

public class CriticalUpdateConfigBean implements Comparable<CriticalUpdateConfigBean>{

	private int configId;
	private long alertId;
	private String assignmentGroup;
	private String application;
	private String priority;
	private String resourceId;
	private String callNumber;
	private String smsNumber;
	private String email;
	private String teamsChannel;
	private String loggedAt;
	private String smsFlag;
	private String callFlag;
	private String emailFlag;
	private String teamsFlag;

	public int getConfigId() {
		return configId;
	}


	public void setConfigId(int configId) {
		this.configId = configId;
	}


	public long getAlertId() {
		return alertId;
	}


	public void setAlertId(long alertId) {
		this.alertId = alertId;
	}


	public String getAssignmentGroup() {
		return assignmentGroup;
	}


	public void setAssignmentGroup(String assignmentGroup) {
		this.assignmentGroup = assignmentGroup;
	}


	public String getApplication() {
		return application;
	}


	public void setApplication(String application) {
		this.application = application;
	}


	public String getPriority() {
		return priority;
	}


	public void setPriority(String priority) {
		this.priority = priority;
	}


	public String getResourceId() {
		return resourceId;
	}


	public void setResourceId(String resourceId) {
		this.resourceId = resourceId;
	}


	public String getCallNumber() {
		return callNumber;
	}


	public void setCallNumber(String callNumber) {
		this.callNumber = callNumber;
	}


	public String getSmsNumber() {
		return smsNumber;
	}


	public void setSmsNumber(String smsNumber) {
		this.smsNumber = smsNumber;
	}


	public String getEmail() {
		return email;
	}


	public void setEmail(String email) {
		this.email = email;
	}


	public String getTeamsChannel() {
		return teamsChannel;
	}


	public void setTeamsChannel(String teamsChannel) {
		this.teamsChannel = teamsChannel;
	}


	public String getLoggedAt() {
		return loggedAt;
	}


	public void setLoggedAt(String loggedAt) {
		this.loggedAt = loggedAt;
	}


	public String getSmsFlag() {
		return smsFlag;
	}


	public void setSmsFlag(String smsFlag) {
		this.smsFlag = smsFlag;
	}


	public String getCallFlag() {
		return callFlag;
	}


	public void setCallFlag(String callFlag) {
		this.callFlag = callFlag;
	}


	public String getEmailFlag() {
		return emailFlag;
	}


	public void setEmailFlag(String emailFlag) {
		this.emailFlag = emailFlag;
	}


	public String getTeamsFlag() {
		return teamsFlag;
	}


	public void setTeamsFlag(String teamsFlag) {
		this.teamsFlag = teamsFlag;
	}


	@Override
	public int compareTo(CriticalUpdateConfigBean callAlertBean){
		int diff = 0;

		if (this.getAssignmentGroup().equalsIgnoreCase(callAlertBean.getAssignmentGroup())) {

			if(this.getApplication().equalsIgnoreCase(callAlertBean.getApplication())){

				if (this.getPriority().equalsIgnoreCase(callAlertBean.getPriority())) {

					diff = 0;
				} else {

					diff = this.getPriority().compareTo(callAlertBean.getPriority());
				}
			}else{

				diff =  this.getApplication().compareTo(callAlertBean.getApplication());
			}
		}else{


			diff = this.getAssignmentGroup().compareTo(callAlertBean.getAssignmentGroup());
		}

		return diff;
	}
}