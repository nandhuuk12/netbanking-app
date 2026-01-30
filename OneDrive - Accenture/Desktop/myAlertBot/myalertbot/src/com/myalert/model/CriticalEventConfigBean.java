package com.myalert.model;

public class CriticalEventConfigBean {

	private long configid;
	private long eventid;
	private String eventName;
	private String resourceId;
	private String callnumber;
	private String smsnumber;
	private String email;
	private String loggedAt;
	private boolean smsFlag;
	private boolean callFlag;
	private boolean emailFlag;
	public long getConfigid() {
		return configid;
	}
	public void setConfigid(long configid) {
		this.configid = configid;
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
	@Override
	public String toString() {
		return "CriticalEventConfigBean [configid=" + configid + ", eventid=" + eventid + ", eventName=" + eventName
				+ ", resourceId=" + resourceId + ", callnumber=" + callnumber + ", smsnumber=" + smsnumber + ", email="
				+ email + ", loggedAt=" + loggedAt + ", smsFlag=" + smsFlag + ", callFlag=" + callFlag + ", emailFlag="
				+ emailFlag + "]";
	}


}
