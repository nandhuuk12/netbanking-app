package com.myalert.model;

public class AssignmentGroup implements Comparable<AssignmentGroup>{

	private int mappingId;
	private String groupName;
	private String snowSysId;
	private String applicationGroup;

	public int getMappingId() {
		return mappingId;
	}

	public void setMappingId(int mappingId) {
		this.mappingId = mappingId;
	}

	public String getGroupName() {
		return groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getSnowSysId() {
		return snowSysId;
	}

	public void setSnowSysId(String snowSysId) {
		this.snowSysId = snowSysId;
	}

	public String getApplicationGroup() {
		return applicationGroup;
	}

	public void setApplicationGroup(String applicationGroup) {
		this.applicationGroup = applicationGroup;
	}

	@Override
	public int compareTo(AssignmentGroup grp) {

		int diff = 0;

		if(!groupName.equalsIgnoreCase(grp.getGroupName())){

			diff  = groupName.compareTo(grp.getGroupName());
		}

		return diff;
	}

}
