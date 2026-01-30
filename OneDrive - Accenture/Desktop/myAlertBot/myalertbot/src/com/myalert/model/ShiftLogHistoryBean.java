package com.myalert.model;

public class ShiftLogHistoryBean  {

	private int viewId;

	private String assignmentGroup;

	private String assignee;

	private int levelId;

	private String phoneNumber;

	private String shiftStartTime;

	private String shiftEndTime;

	private int criticalTktCount;

	private int ticketCount;

	private String lastLoggedTime;

	public int getViewId() {
		return viewId;
	}

	public void setViewId(int viewId) {
		this.viewId = viewId;
	}

	public String getAssignmentGroup() {
		return assignmentGroup;
	}

	public void setAssignmentGroup(String assignmentGroup) {
		this.assignmentGroup = assignmentGroup;
	}

	public String getAssignee() {
		return assignee;
	}

	public void setAssignee(String assignee) {
		this.assignee = assignee;
	}

	public int getLevelId() {
		return levelId;
	}

	public void setLevelId(int levelId) {
		this.levelId = levelId;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getShiftStartTime() {
		return shiftStartTime;
	}

	public void setShiftStartTime(String shiftStartTime) {
		this.shiftStartTime = shiftStartTime;
	}

	public String getShiftEndTime() {
		return shiftEndTime;
	}

	public void setShiftEndTime(String shiftEndTime) {
		this.shiftEndTime = shiftEndTime;
	}

	public int getCriticalTktCount() {
		return criticalTktCount;
	}

	public void setCriticalTktCount(int criticalTktCount) {
		this.criticalTktCount = criticalTktCount;
	}

	public int getTicketCount() {
		return ticketCount;
	}

	public void setTicketCount(int ticketCount) {
		this.ticketCount = ticketCount;
	}




	public String getLastLoggedTime() {
		return lastLoggedTime;
	}

	public void setLastLoggedTime(String lastLoggedTime) {
		this.lastLoggedTime = lastLoggedTime;
	}



}
