package com.myalert.model;

import java.io.Serializable;

public class TicketSLA implements Serializable{

	private static final long serialVersionUID = 1L;

	private String priority;
	private int slaMinutes;
	private int redPercent;
	private int amberPercent;
	private int alertThresholdPercent;

	public int getAlertThresholdPercent() {
		return alertThresholdPercent;
	}
	public void setAlertThresholdPercent(int alertThresholdPercent) {
		this.alertThresholdPercent = alertThresholdPercent;
	}
	public String getPriority() {
		return priority;
	}
	public void setPriority(String priority) {
		this.priority = priority;
	}
	public int getSlaMinutes() {
		return slaMinutes;
	}
	public void setSlaMinutes(int slaMinutes) {
		this.slaMinutes = slaMinutes;
	}
	public int getRedPercent() {
		return redPercent;
	}
	public void setRedPercent(int redPercent) {
		this.redPercent = redPercent;
	}
	public int getAmberPercent() {
		return amberPercent;
	}
	public void setAmberPercent(int amberPercent) {
		this.amberPercent = amberPercent;
	}

}
