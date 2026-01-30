package com.myalert.model;


import lombok.Data;

@Data
public class SLAAlertStautsBean implements Comparable<SLAAlertStautsBean>{

	private int commId;
	private String incidentNo;
	private String assignmentGroup;
	private String commChannel;
	private String callNumber;
	private String callSID;
	private String callStatus;
	private String callProcessStatus="false";
	private String smsNumber;
	private String smsStatus="false";
	private String criteriaDtl;
	private String callTime;
	private long alertId;
	private String resourceId;

	public String getResourceId() {
		return resourceId;
	}
	public void setResourceId(String resourceId) {
		this.resourceId = resourceId;
	}
	public int getCommId() {
		return commId;
	}
	public void setCommId(int commId) {
		this.commId = commId;
	}
	public long getAlertId() {
		return alertId;
	}
	public void setAlertId(long alertId) {
		this.alertId = alertId;
	}
	public String getIncidentNo() {
		return incidentNo;
	}
	public void setIncidentNo(String incidentNo) {
		this.incidentNo = incidentNo;
	}
	public String getAssignmentGroup() {
		return assignmentGroup;
	}
	public void setAssignmentGroup(String assignmentGroup) {
		this.assignmentGroup = assignmentGroup;
	}
	public String getCommChannel() {
		return commChannel;
	}
	public void setCommChannel(String commChannel) {
		this.commChannel = commChannel;
	}
	public String getCallNumber() {
		return callNumber;
	}
	public void setCallNumber(String callNumber) {
		this.callNumber = callNumber;
	}
	public String getCallSID() {
		return callSID;
	}
	public void setCallSID(String callSID) {
		this.callSID = callSID;
	}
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
	public String getSmsNumber() {
		return smsNumber;
	}
	public void setSmsNumber(String smsNumber) {
		this.smsNumber = smsNumber;
	}
	public String getSmsStatus() {
		return smsStatus;
	}
	public void setSmsStatus(String smsStatus) {
		this.smsStatus = smsStatus;
	}
	public String getCriteriaDtl() {
		return criteriaDtl;
	}
	public void setCriteriaDtl(String criteriaDtl) {
		this.criteriaDtl = criteriaDtl;
	}

	public String getCallTime() {
		return callTime;
	}
	public void setCallTime(String callTime) {
		this.callTime = callTime;
	}

	@Override
	public int compareTo(SLAAlertStautsBean alertStatusBean) {

		int diff = 0;

		if(incidentNo.equalsIgnoreCase(alertStatusBean.getIncidentNo())){

			if(alertId==alertStatusBean.getAlertId()){

				if(callNumber.equalsIgnoreCase(alertStatusBean.getCallNumber())){

					if(callStatus.equalsIgnoreCase(alertStatusBean.getCallStatus())){

						diff=0;
					}else{

						diff = callStatus.compareToIgnoreCase(alertStatusBean.getCallStatus());
					}
				}
				else{

					diff = callNumber.compareTo(alertStatusBean.getCallNumber());
				}
			}else{

				diff = (int) (alertId - alertStatusBean.getAlertId());
			}
		}else{

			diff = incidentNo.compareTo(alertStatusBean.getIncidentNo());
		}

		return diff;
	}

}
