package com.myalert.model;

public class EventDetailsBean {

	private long eventId;
	private String eventName;
	private String eventDescription;
	private String eventDate;
	private String eventStartTime;
	private String evetEndTime;
	private int levelId;
	private String emailId;
	private String callNumber;
	private String commChannel;
	private String loggedat;
	private String processed;
	private int callCount;



	public int getCallCount() {
		return callCount;
	}
	public void setCallCount(int callCount) {
		this.callCount = callCount;
	}

	public long getEventId() {
		return eventId;
	}
	public void setEventId(long eventId) {
		this.eventId = eventId;
	}
	public String getEventName() {
		return eventName;
	}
	public void setEventName(String eventName) {
		this.eventName = eventName;
	}
	public String getEventDescription() {
		return eventDescription;
	}
	public void setEventDescription(String eventDescription) {
		this.eventDescription = eventDescription;
	}
	public String getEventDate() {
		return eventDate;
	}
	public void setEventDate(String eventDate) {
		this.eventDate = eventDate;
	}
	public String getEventStartTime() {
		return eventStartTime;
	}
	public void setEventStartTime(String eventStartTime) {
		this.eventStartTime = eventStartTime;
	}
	public String getEvetEndTime() {
		return evetEndTime;
	}
	public void setEvetEndTime(String evetEndTime) {
		this.evetEndTime = evetEndTime;
	}
	public int getLevelId() {
		return levelId;
	}
	public void setLevelId(int levelId) {
		this.levelId = levelId;
	}
	public String getEmailId() {
		return emailId;
	}
	public void setEmailId(String emailId) {
		this.emailId = emailId;
	}
	public String getCallNumber() {
		return callNumber;
	}
	public void setCallNumber(String callNumber) {
		this.callNumber = callNumber;
	}
	public String getCommChannel() {
		return commChannel;
	}
	public void setCommChannel(String commChannel) {
		this.commChannel = commChannel;
	}
	public String getLoggedat() {
		return loggedat;
	}
	public void setLoggedat(String loggedat) {
		this.loggedat = loggedat;
	}
	public String getProcessed() {
		return processed;
	}
	public void setProcessed(String processed) {
		this.processed = processed;
	}


}
