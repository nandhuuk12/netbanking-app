package com.myalert.model;

public class CriticalEventCommentBean {

	private long commentid;
	private long eventid;
	private String eventName;
	private char smsProcessed;
	private char callProcessed;
	private char emailProcessed;
	private String comments;
	private String loggedAt;
	private String updatedAt;
	private boolean isFlagUpdated;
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
	public String getLoggedAt() {
		return loggedAt;
	}
	public void setLoggedAt(String logged_at) {
		this.loggedAt = logged_at;
	}
	public String getUpdatedAt() {
		return updatedAt;
	}
	public void setUpdatedAt(String updatedAt) {
		this.updatedAt = updatedAt;
	}


	public boolean isFlagUpdated() {
		return isFlagUpdated;
	}
	public void setFlagUpdated(boolean isFlagUpdated) {
		this.isFlagUpdated = isFlagUpdated;
	}
	@Override
	public String toString() {
		return "CriticalEventCommentBean [commentid=" + commentid + ", eventid=" + eventid + ", eventName=" + eventName
				+ ", smsProcessed=" + smsProcessed + ", callProcessed=" + callProcessed + ", emailProcessed="
				+ emailProcessed + ", comments=" + comments + ", loggedAt=" + loggedAt + ", updatedAt=" + updatedAt
				+ "]";
	}

}
