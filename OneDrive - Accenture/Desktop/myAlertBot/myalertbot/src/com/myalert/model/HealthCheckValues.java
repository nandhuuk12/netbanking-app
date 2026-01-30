package com.myalert.model;

public class HealthCheckValues {

	private String component;
	private long minutesDifference;
	private long thresholdMinutes;

	public String getComponent() {
		return component;
	}
	public void setComponent(String component) {
		this.component = component;
	}
	public long getMinutesDifference() {
		return minutesDifference;
	}
	public void setMinutesDifference(long minutesDifference) {
		this.minutesDifference = minutesDifference;
	}
	public long getThresholdMinutes() {
		return thresholdMinutes;
	}
	public void setThresholdMinutes(long thresholdMinutes) {
		this.thresholdMinutes = thresholdMinutes;
	}
}
