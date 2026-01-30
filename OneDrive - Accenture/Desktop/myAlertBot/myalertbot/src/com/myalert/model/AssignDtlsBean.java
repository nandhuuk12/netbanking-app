package com.myalert.model;

public class AssignDtlsBean implements Comparable<AssignDtlsBean>{

	String assignmentGroup;
	String criticalCount;
	String normalTicketCount;
	String assignee;
	String service_request_count;
	public String getAssignmentGroup() {
		return assignmentGroup;
	}
	public void setAssignmentGroup(String aasignmentGroup) {
		this.assignmentGroup = aasignmentGroup;
	}
	public String getCriticalCount() {
		return criticalCount;
	}
	public void setCriticalCount(String criticalCount) {
		this.criticalCount = criticalCount;
	}
	public String getNormalTicketCount() {
		return normalTicketCount;
	}
	public void setNormalTicketCount(String normalTicketCount) {
		this.normalTicketCount = normalTicketCount;
	}
	public String getAssignee() {
		return assignee;
	}
	public void setAssignee(String assignee) {
		this.assignee = assignee;
	}

	public String getService_request_count() {
		return service_request_count;
	}

	public void setService_request_count(String service_request_count) {
		this.service_request_count = service_request_count;
	}

	@Override
	public int compareTo(AssignDtlsBean o) {

		int diff = 0;

		if(assignmentGroup.equalsIgnoreCase(o.getAssignmentGroup())){

			if(!assignee.equalsIgnoreCase(o.getAssignee())){

				diff = assignee.compareToIgnoreCase(o.getAssignee());
			}
		}else{

			diff = assignmentGroup.compareToIgnoreCase(o.getAssignmentGroup());
		}
		return diff;
	}

}
