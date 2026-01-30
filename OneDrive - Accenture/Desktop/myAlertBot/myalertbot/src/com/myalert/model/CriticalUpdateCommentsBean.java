package com.myalert.model;

public class CriticalUpdateCommentsBean implements Comparable<CriticalUpdateCommentsBean>{

	private int commentId;
	private String incidentId;
	private String assignmentGroup;
	private String application;
	private String priority;
	private String serviceNowFlag;
	private String smsFlag;
	private String callFlag;
	private String emailFlag;
	private String teamsFlag;
	private String serviceNowProcessed;
	private String smsProcessed;
	private String callProcessed;
	private String emailProcessed;
	private String teamsProcessed;
	private String comments;
	private String loggedAt;

	public int getCommentId() {
		return commentId;
	}


	public void setCommentId(int commentId) {
		this.commentId = commentId;
	}


	public String getIncidentId() {
		return incidentId;
	}


	public void setIncidentId(String incidentId) {
		this.incidentId = incidentId;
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


	public String getServiceNowFlag() {
		return serviceNowFlag;
	}


	public void setServiceNowFlag(String serviceNowFlag) {
		this.serviceNowFlag = serviceNowFlag;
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


	public String getServiceNowProcessed() {
		return serviceNowProcessed;
	}


	public void setServiceNowProcessed(String serviceNowProcessed) {
		this.serviceNowProcessed = serviceNowProcessed;
	}


	public String getSmsProcessed() {
		return smsProcessed;
	}


	public void setSmsProcessed(String smsProcessed) {
		this.smsProcessed = smsProcessed;
	}


	public String getCallProcessed() {
		return callProcessed;
	}


	public void setCallProcessed(String callProcessed) {
		this.callProcessed = callProcessed;
	}


	public String getEmailProcessed() {
		return emailProcessed;
	}


	public void setEmailProcessed(String emailProcessed) {
		this.emailProcessed = emailProcessed;
	}


	public String getTeamsProcessed() {
		return teamsProcessed;
	}


	public void setTeamsProcessed(String teamsProcessed) {
		this.teamsProcessed = teamsProcessed;
	}


	public String getComments() {
		return comments;
	}


	public void setComments(String comments) {
		this.comments = comments;
	}


	public String getLoggedAt() {
		return loggedAt;
	}


	public void setLoggedAt(String loggedAt) {
		this.loggedAt = loggedAt;
	}


	@Override
	public int compareTo(CriticalUpdateCommentsBean o) {
		// TODO Auto-generated method stub
		return 0;
	}


}