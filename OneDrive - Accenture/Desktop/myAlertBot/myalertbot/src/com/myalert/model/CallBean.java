package com.myalert.model;

import java.io.Serializable;
import java.util.Date;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;

@ManagedBean
@SessionScoped
public class CallBean implements Serializable{

	/**
	 *
	 */
	private static final long serialVersionUID = -4956664267795686581L;

	public CallBean() {
		super();
	}

	private String source;
	private String incPriority;
	private String assignGrp;
	private String updatedTime;
	private String updatedUserId;
	private String supportWindowCall;
	private String accountSid;
	private String authToken;
	private String primaryNumber;
	private String secondaryNumber;
	private String fromNumber;
	private String assignGrpCall;
	private String callUrl;
	private String escalationNumber;
	private Date startTime;
	private Date endTime;
	private boolean enabledCall =false;

	private boolean enabled =false;

	public CallBean(String source, String incPriority, String assignGrp, String updatedTime, String updatedUserId,
			String supportWindowCall, String accountSid, String authToken, String primaryNumber, String secondaryNumber,
			String fromNumber, String assignGrpCall, String callUrl, String escalationNumber, Date startTime,
			Date endTime, boolean enabledCall, boolean enabled) {
		super();
		this.source = source;
		this.incPriority = incPriority;
		this.assignGrp = assignGrp;
		this.updatedTime = updatedTime;
		this.updatedUserId = updatedUserId;
		this.supportWindowCall = supportWindowCall;
		this.accountSid = accountSid;
		this.authToken = authToken;
		this.primaryNumber = primaryNumber;
		this.secondaryNumber = secondaryNumber;
		this.fromNumber = fromNumber;
		this.assignGrpCall = assignGrpCall;
		this.callUrl = callUrl;
		this.escalationNumber = escalationNumber;
		this.startTime = startTime;
		this.endTime = endTime;
		this.enabledCall = enabledCall;
		this.enabled = enabled;
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	public String getIncPriority() {
		return incPriority;
	}

	public void setIncPriority(String incPriority) {
		this.incPriority = incPriority;
	}

	public String getAssignGrp() {
		return assignGrp;
	}

	public void setAssignGrp(String assignGrp) {
		this.assignGrp = assignGrp;
	}

	public String getUpdatedTime() {
		return updatedTime;
	}

	public void setUpdatedTime(String updatedTime) {
		this.updatedTime = updatedTime;
	}

	public String getUpdatedUserId() {
		return updatedUserId;
	}

	public void setUpdatedUserId(String updatedUserId) {
		this.updatedUserId = updatedUserId;
	}

	public String getAccountSid() {
		return accountSid;
	}

	public void setAccountSid(String accountSid) {
		this.accountSid = accountSid;
	}

	public String getAuthToken() {
		return authToken;
	}

	public void setAuthToken(String authToken) {
		this.authToken = authToken;
	}

	public String getFromNumber() {
		return fromNumber;
	}

	public void setFromNumber(String fromNumber) {
		this.fromNumber = fromNumber;
	}

	public String getAssignGrpCall() {
		return assignGrpCall;
	}

	public void setAssignGrpCall(String assignGrpCall) {
		this.assignGrpCall = assignGrpCall;
	}

	public String getCallUrl() {
		return callUrl;
	}

	public void setCallUrl(String callUrl) {
		this.callUrl = callUrl;
	}

	public Date getStartTime() {
		return startTime;
	}

	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}

	public Date getEndTime() {
		return endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}

	public boolean isEnabledCall() {
		return enabledCall;
	}

	public void setEnabledCall(boolean enabledCall) {
		this.enabledCall = enabledCall;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public String getSupportWindowCall() {
		return supportWindowCall;
	}

	public void setSupportWindowCall(String supportWindowCall) {
		this.supportWindowCall = supportWindowCall;
	}

	public String getPrimaryNumber() {
		return primaryNumber;
	}

	public void setPrimaryNumber(String primaryNumber) {
		this.primaryNumber = primaryNumber;
	}

	public String getSecondaryNumber() {
		return secondaryNumber;
	}

	public void setSecondaryNumber(String secondaryNumber) {
		this.secondaryNumber = secondaryNumber;
	}

	public String getEscalationNumber() {
		return escalationNumber;
	}

	public void setEscalationNumber(String escalationNumber) {
		this.escalationNumber = escalationNumber;
	}

}
