package com.myalert.model;

import java.io.Serializable;

import javax.faces.bean.SessionScoped;

@SessionScoped
public class CommStatusBean implements Serializable{

	/**
	 *
	 */
	private static final long serialVersionUID = 3317068488068003294L;


	private Integer alertId;
	private String incidentNo;
	private String assignmentGroup;
	private String resourceName;
	private String commChannel;
	private String commNumber;
	private String callSID;
	private String callStatus;
	private String callProcessStatus="false";
	private String smsNumber;
	private String smsStatus="false";
	private String numberLevel;
	private String noOfAttempt;
	private String sourceDtls;
	private String ticketCount;
	private String levelStatus="false";
	private String criteriaDtl;
	private String commTime;

	private Integer seqId;
	private String fromId;
	private String subject;
	private String status;
	private String sid;



	public CommStatusBean(Integer alertId, String incidentNo, String assignmentGroup, String resourceName,
			String commChannel, String commNumber, String callSID, String callStatus, String callProcessStatus,
			String smsNumber, String smsStatus, String numberLevel, String noOfAttempt, String sourceDtls,
			Integer seqId, String fromId, String subject, String status, String sid, String ticketCount, String levelStatus, String criteriaDtl) {
		super();
		this.alertId = alertId;
		this.incidentNo = incidentNo;
		this.assignmentGroup = assignmentGroup;
		this.resourceName = resourceName;
		this.commChannel = commChannel;
		this.commNumber = commNumber;
		this.callSID = callSID;
		this.callStatus = callStatus;
		this.callProcessStatus = callProcessStatus;
		this.smsNumber = smsNumber;
		this.smsStatus = smsStatus;
		this.numberLevel = numberLevel;
		this.noOfAttempt = noOfAttempt;
		this.sourceDtls = sourceDtls;
		this.seqId = seqId;
		this.fromId = fromId;
		this.subject = subject;
		this.status = status;
		this.sid = sid;
		this.ticketCount = ticketCount;
		this.levelStatus = levelStatus;
		this.criteriaDtl= criteriaDtl;
	}
	public CommStatusBean() {

	}

	public String getCommTime() {
		return commTime;
	}
	public void setCommTime(String commTime) {
		this.commTime = commTime;
	}
	public Integer getAlertId() {
		return alertId;
	}
	public void setAlertId(Integer alertId) {
		this.alertId = alertId;
	}
	public String getIncidentNo() {
		return incidentNo;
	}
	public void setIncidentNo(String incidentNo) {
		this.incidentNo = incidentNo;
	}
	public String getCommChannel() {
		return commChannel;
	}
	public void setCommChannel(String commChannel) {
		this.commChannel = commChannel;
	}
	public String getCommNumber() {
		return commNumber;
	}
	public void setCommNumber(String commNumber) {
		this.commNumber = commNumber;
	}
	public String getSmsStatus() {
		return smsStatus;
	}
	public void setSmsStatus(String smsStatus) {
		this.smsStatus = smsStatus;
	}
	public String getAssignmentGroup() {
		return assignmentGroup;
	}
	public String getResourceName() {
		return resourceName;
	}
	public String getCallStatus() {
		return callStatus;
	}
	public String getCallProcessStatus() {
		return callProcessStatus;
	}
	public String getSmsNumber() {
		return smsNumber;
	}
	public void setAssignmentGroup(String assignmentGroup) {
		this.assignmentGroup = assignmentGroup;
	}
	public void setResourceName(String resourceName) {
		this.resourceName = resourceName;
	}
	public void setCallStatus(String callStatus) {
		this.callStatus = callStatus;
	}
	public void setCallProcessStatus(String callProcessStatus) {
		this.callProcessStatus = callProcessStatus;
	}
	public void setSmsNumber(String smsNumber) {
		this.smsNumber = smsNumber;
	}
	public String getCallSID() {
		return callSID;
	}
	public void setCallSID(String callSID) {
		this.callSID = callSID;
	}
	public String getNumberLevel() {
		return numberLevel;
	}
	public void setNumberLevel(String numberLevel) {
		this.numberLevel = numberLevel;
	}
	public String getNoOfAttempt() {
		return noOfAttempt;
	}
	public void setNoOfAttempt(String noOfAttempt) {
		this.noOfAttempt = noOfAttempt;
	}
	public Integer getSeqId() {
		return seqId;
	}
	public void setSeqId(Integer seqId) {
		this.seqId = seqId;
	}
	public String getFromId() {
		return fromId;
	}
	public void setFromId(String fromId) {
		this.fromId = fromId;
	}
	public String getSubject() {
		return subject;
	}
	public void setSubject(String subject) {
		this.subject = subject;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getSid() {
		return sid;
	}
	public void setSid(String sid) {
		this.sid = sid;
	}
	/**
	 * @return the sourceDtls
	 */
	public String getSourceDtls() {
		return sourceDtls;
	}
	/**
	 * @param sourceDtls the sourceDtls to set
	 */
	public void setSourceDtls(String sourceDtls) {
		this.sourceDtls = sourceDtls;
	}
	public String getTicketCount() {
		return ticketCount;
	}
	public void setTicketCount(String ticketCount) {
		this.ticketCount = ticketCount;
	}
	public String getLevelStatus() {
		return levelStatus;
	}
	public void setLevelStatus(String levelStatus) {
		this.levelStatus = levelStatus;
	}
	public String getCriteriaDtl() {
		return criteriaDtl;
	}
	public void setCriteriaDtl(String criteriaDtl) {
		this.criteriaDtl = criteriaDtl;
	}
}
