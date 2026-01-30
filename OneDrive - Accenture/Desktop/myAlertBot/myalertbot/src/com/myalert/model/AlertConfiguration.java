package com.myalert.model;

public class AlertConfiguration implements Comparable<AlertConfiguration>{

	private int alertConfigID;
    private int alertTypeID;
	private int levelID;
	private String callNumber;
	private long startMinutes;
	private long endMinutes;
	private String commStartTime;
	private String commEndTime;
	private String commChannel;
	private String enabled;

	public int getAlertConfigID() {
		return alertConfigID;
	}
	public void setAlertConfigID(int alertConfigID) {
		this.alertConfigID = alertConfigID;
	}
	public int getAlertTypeID() {
		return alertTypeID;
	}
	public void setAlertTypeID(int alertTypeID) {
		this.alertTypeID = alertTypeID;
	}
	public int getLevelID() {
		return levelID;
	}
	public void setLevelID(int levelID) {
		this.levelID = levelID;
	}
	public String getCallNumber() {
		return callNumber;
	}
	public void setCallNumber(String callNumber) {
		this.callNumber = callNumber;
	}
	public long getStartMinutes() {
		return startMinutes;
	}
	public void setStartMinutes(long startMinutes) {
		this.startMinutes = startMinutes;
	}
	public long getEndMinutes() {
		return endMinutes;
	}
	public void setEndMinutes(long endMinutes) {
		this.endMinutes = endMinutes;
	}
	public String getCommStartTime() {
		return commStartTime;
	}
	public void setCommStartTime(String commStartTime) {
		this.commStartTime = commStartTime;
	}
	public String getCommEndTime() {
		return commEndTime;
	}
	public void setCommEndTime(String commEndTime) {
		this.commEndTime = commEndTime;
	}
	public String getCommChannel() {
		return commChannel;
	}
	public void setCommChannel(String commChannel) {
		this.commChannel = commChannel;
	}
	public String getEnabled() {
		return enabled;
	}
	public void setEnabled(String enabled) {
		this.enabled = enabled;
	}
	@Override
	public int compareTo(AlertConfiguration o) {

		int diff = 0;

		if(alertTypeID == o.getAlertTypeID()){

			if(startMinutes <= o.getStartMinutes()&&
			   endMinutes >= o.getStartMinutes()){

				diff = 0;
			}else{

				diff = (int)(startMinutes - o.getStartMinutes());
			}
		}else{

			diff = alertTypeID - o.getAlertTypeID();
		}

		return diff;
	}

}
