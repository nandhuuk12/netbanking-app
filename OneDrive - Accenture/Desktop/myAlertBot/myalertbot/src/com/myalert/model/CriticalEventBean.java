package com.myalert.model;

public class CriticalEventBean {

	private long commentid;
	private long eventid;
	private String eventName;
	private char smsProcessed;
	private char callProcessed;
	private char emailProcessed;
	private String comments;
	private long configid;
	private String resourceId;
	private String callnumber;
	private String smsnumber;
	private String email;
	private String loggedAt;
	private boolean smsFlag;
	private boolean callFlag;
	private boolean emailFlag;
	public long getCommentid() {
		return commentid;
	}
	public void setCommentid(long commentid) {
		this.commentid = commentid;
	}
	public long getEventid() {
		return eventid;
	}
	public void setEventid(long eventid) {
		this.eventid = eventid;
	}
	public String getEventName() {
		return eventName;
	}
	public void setEventName(String eventName) {
		this.eventName = eventName;
	}
	public char getSmsProcessed() {
		return smsProcessed;
	}
	public void setSmsProcessed(char smsProcessed) {
		this.smsProcessed = smsProcessed;
	}
	public char getCallProcessed() {
		return callProcessed;
	}
	public void setCallProcessed(char callProcessed) {
		this.callProcessed = callProcessed;
	}
	public char getEmailProcessed() {
		return emailProcessed;
	}
	public void setEmailProcessed(char emailProcessed) {
		this.emailProcessed = emailProcessed;
	}
	public String getComments() {
		return comments;
	}
	public void setComments(String comments) {
		this.comments = comments;
	}
	public long getConfigid() {
		return configid;
	}
	public void setConfigid(long configid) {
		this.configid = configid;
	}
	public String getResourceId() {
		return resourceId;
	}
	public void setResourceId(String resourceId) {
		this.resourceId = resourceId;
	}
	public String getCallnumber() {
		return callnumber;
	}
	public void setCallnumber(String callnumber) {
		this.callnumber = callnumber;
	}
	public String getSmsnumber() {
		return smsnumber;
	}
	public void setSmsnumber(String smsnumber) {
		this.smsnumber = smsnumber;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getLoggedAt() {
		return loggedAt;
	}
	public void setLoggedAt(String loggedAt) {
		this.loggedAt = loggedAt;
	}
	public boolean isSmsFlag() {
		return smsFlag;
	}
	public void setSmsFlag(boolean smsFlag) {
		this.smsFlag = smsFlag;
	}
	public boolean isCallFlag() {
		return callFlag;
	}
	public void setCallFlag(boolean callFlag) {
		this.callFlag = callFlag;
	}
	public boolean isEmailFlag() {
		return emailFlag;
	}
	public void setEmailFlag(boolean emailFlag) {
		this.emailFlag = emailFlag;
	}

}
