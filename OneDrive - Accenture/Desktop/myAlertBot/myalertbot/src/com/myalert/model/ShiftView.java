package com.myalert.model;


import com.myalert.utils.Utility;

public class ShiftView implements Comparable<ShiftView>{

	private long viewId;
	private String assignmentGroup;
	private String assignee;
	private int levelId;
	private String phoneNumber;
	private String shiftStartTime;
	private String shiftEndTime;
	private int criticalTicketCount;
	private int normalTicketCount;
	private String serviceOffering;
	private int srCount;

	public long getViewId() {
		return viewId;
	}
	public void setViewId(long viewId) {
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
	public int getCriticalTicketCount() {
		return criticalTicketCount;
	}
	public void setCriticalTicketCount(int criticalTicketCount) {
		this.criticalTicketCount = criticalTicketCount;
	}
	public int getNormalTicketCount() {
		return normalTicketCount;
	}
	public void setNormalTicketCount(int normalTicketCount) {
		this.normalTicketCount = normalTicketCount;
	}

	public String getServiceOffering() {
		return serviceOffering;
	}

	public void setServiceOffering(String serviceOffering) {
		this.serviceOffering = serviceOffering;
	}

	public int getSrCount() {
		return srCount;
	}

	public void setSrCount(int srCount) {
		this.srCount = srCount;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (assignee == null ? 0 : assignee.hashCode());
		result = prime * result + (assignmentGroup == null ? 0 : assignmentGroup.hashCode());
		result = prime * result + (serviceOffering == null ? 0 : serviceOffering.hashCode());
		result = prime * result + (shiftStartTime == null ? 0 : shiftStartTime.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		ShiftView other = null;
		if (this == obj) {
			return true;
		}
		boolean eqls = obj != null && getClass().isAssignableFrom(obj.getClass());
		if (eqls) {
			other = (ShiftView) obj;
		}
		eqls = eqls && Utility.isEqual(assignee, other.assignee);
		eqls = eqls && Utility.isEqual(assignmentGroup, other.assignmentGroup);
		eqls = eqls && Utility.isEqual(serviceOffering,other.getServiceOffering());
		eqls = eqls && Utility.isEqual(shiftStartTime, other.shiftStartTime);
		return eqls;
	}

	@Override
	public int compareTo(ShiftView o) {
		int diff = 0;

		if(assignmentGroup.equalsIgnoreCase(o.getAssignmentGroup())){

			diff = assignee.compareToIgnoreCase(o.getAssignee());
		}else{

			diff = assignmentGroup.compareToIgnoreCase(o.getAssignmentGroup());
		}

		return diff;
	}
}
