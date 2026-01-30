package com.myalert.model;

public class AlertHistoryLog {
	private String alertID;
	private String processType;
	private String alertDescription;
	private String loggedAt;

	public String getAlertID() {
		return alertID;
	}

	public void setAlertID(String alertID) {
		this.alertID = alertID;
	}

	public String getProcessType() {
		return processType;
	}

	public void setProcessType(String processType) {
		this.processType = processType;
	}

	public String getAlertDescription() {
		return alertDescription;
	}

	public void setAlertDescription(String alertDescription) {
		this.alertDescription = alertDescription;
	}

	public String getLoggedAt() {
		return loggedAt;
	}

	public void setLoggedAt(String loggedAt) {
		this.loggedAt = loggedAt;
	}

}
