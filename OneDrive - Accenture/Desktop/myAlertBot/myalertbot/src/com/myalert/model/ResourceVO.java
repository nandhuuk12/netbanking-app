package com.myalert.model;

import java.io.Serializable;

public class ResourceVO implements Serializable, Comparable<ResourceVO>{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	private String resourceID;
	private String resourceName;
	private String assignmentGroup;
	private String application;
	private String phoneNumber;

	public String getPhoneNumber() {
		return phoneNumber;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	public String getResourceID() {
		return resourceID;
	}
	public void setResourceID(String resourceID) {
		this.resourceID = resourceID;
	}
	public String getResourceName() {
		return resourceName;
	}
	public void setResourceName(String resourceName) {
		this.resourceName = resourceName;
	}
	public String getAssignmentGroup() {
		return assignmentGroup;
	}
	public void setAssignmentGroup(String assignmentGroup) {
		this.assignmentGroup = assignmentGroup;
	}
	public String getApplication() {
		return application;
	}
	public void setApplication(String application) {
		this.application = application;
	}
	@Override
	public int compareTo(ResourceVO otherVO) {

	    int diff = 0;

		if(!resourceName.equalsIgnoreCase(otherVO.getResourceName())){

			diff = resourceName.compareToIgnoreCase(otherVO.getResourceName());
		}

		return diff;
	}
}
