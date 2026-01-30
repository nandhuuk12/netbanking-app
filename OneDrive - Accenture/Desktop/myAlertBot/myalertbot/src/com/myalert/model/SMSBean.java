package com.myalert.model;

import java.io.Serializable;
import java.util.Date;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;

@ManagedBean(name="smsBean", eager =true)
@SessionScoped
public class SMSBean implements Serializable{

	private static final long serialVersionUID = 305707263492177268L;

	private String source;
	private String incPriority;
	private String assignGrp;
	private String updatedTime;
	private String updatedUserId;
	private String supportWindowSMS;
	private String accountSMSSid;
	private String authSMSToken;
	private String primarySMSNumber;
	private String secondarySMSNumber;
	private String escalationSMSNumber;
	private String fromSMSNumber;
	private String assignGrpSMS;
	private String smsUrl;
	private Date startTimeSMS;
	private Date endTimeSMS;
	private boolean enabledSMS =false;

	private boolean enabled =false;

	public SMSBean(String source, String incPriority, String assignGrp, String updatedTime, String updatedUserId,
			String supportWindowSMS, String accountSMSSid, String authSMSToken, String primarySMSNumber,
			String secondarySMSNumber, String escalationSMSNumber, String fromSMSNumber, String assignGrpSMS,
			String smsUrl, Date startTimeSMS, Date endTimeSMS, boolean enabledSMS, boolean enabled) {
		super();
		this.source = source;
		this.incPriority = incPriority;
		this.assignGrp = assignGrp;
		this.updatedTime = updatedTime;
		this.updatedUserId = updatedUserId;
		this.supportWindowSMS = supportWindowSMS;
		this.accountSMSSid = accountSMSSid;
		this.authSMSToken = authSMSToken;
		this.primarySMSNumber = primarySMSNumber;
		this.secondarySMSNumber = secondarySMSNumber;
		this.escalationSMSNumber = escalationSMSNumber;
		this.fromSMSNumber = fromSMSNumber;
		this.assignGrpSMS = assignGrpSMS;
		this.smsUrl = smsUrl;
		this.startTimeSMS = startTimeSMS;
		this.endTimeSMS = endTimeSMS;
		this.enabledSMS = enabledSMS;
		this.enabled = enabled;
	}



	public SMSBean() {
		super();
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

	public String getAccountSMSSid() {
		return accountSMSSid;
	}

	public void setAccountSMSSid(String accountSMSSid) {
		this.accountSMSSid = accountSMSSid;
	}

	public String getAuthSMSToken() {
		return authSMSToken;
	}

	public void setAuthSMSToken(String authSMSToken) {
		this.authSMSToken = authSMSToken;
	}

	public String getFromSMSNumber() {
		return fromSMSNumber;
	}

	public void setFromSMSNumber(String fromSMSNumber) {
		this.fromSMSNumber = fromSMSNumber;
	}

	public String getAssignGrpSMS() {
		return assignGrpSMS;
	}

	public void setAssignGrpSMS(String assignGrpSMS) {
		this.assignGrpSMS = assignGrpSMS;
	}

	public String getSmsUrl() {
		return smsUrl;
	}

	public void setSmsUrl(String smsUrl) {
		this.smsUrl = smsUrl;
	}

	public Date getStartTimeSMS() {
		return startTimeSMS;
	}

	public void setStartTimeSMS(Date startTimeSMS) {
		this.startTimeSMS = startTimeSMS;
	}

	public Date getEndTimeSMS() {
		return endTimeSMS;
	}

	public void setEndTimeSMS(Date endTimeSMS) {
		this.endTimeSMS = endTimeSMS;
	}

	public boolean isEnabledSMS() {
		return enabledSMS;
	}

	public void setEnabledSMS(boolean enabledSMS) {
		this.enabledSMS = enabledSMS;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public String getSupportWindowSMS() {
		return supportWindowSMS;
	}

	public void setSupportWindowSMS(String supportWindowSMS) {
		this.supportWindowSMS = supportWindowSMS;
	}



	public String getPrimarySMSNumber() {
		return primarySMSNumber;
	}



	public void setPrimarySMSNumber(String primarySMSNumber) {
		this.primarySMSNumber = primarySMSNumber;
	}



	public String getSecondarySMSNumber() {
		return secondarySMSNumber;
	}



	public void setSecondarySMSNumber(String secondarySMSNumber) {
		this.secondarySMSNumber = secondarySMSNumber;
	}



	public String getEscalationSMSNumber() {
		return escalationSMSNumber;
	}



	public void setEscalationSMSNumber(String escalationSMSNumber) {
		this.escalationSMSNumber = escalationSMSNumber;
	}

}
