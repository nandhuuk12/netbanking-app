package com.myalert.model;

import lombok.Data;

@Data
public class AlertLog {

	private String alertID;
	private int alertTypeID;
	private String alertDescription;
	private String loggedAt;
	private String commProcessed;
	private String resourceId;

	public int getAlertTypeID() {
		return alertTypeID;
	}
	public void setAlertTypeID(int alertTypeID) {
		this.alertTypeID = alertTypeID;
	}
	public String getAlertID() {
		return alertID;
	}
	public void setAlertID(String alertID) {
		this.alertID = alertID;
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
	public String getCommProcessed() {
		return commProcessed;
	}
	public void setCommProcessed(String commProcessed) {
		this.commProcessed = commProcessed;
	}
}
