package com.myalert.model;

public class AlertLookup implements Comparable<AlertLookup>{

	private int lookupID;
	private int alertTypeID;
	private String alertDescription;
	private String assignmentGroup;
	private String priority;
	private String systemName;
	private String interfaceName;
	private String errorType;
	private String serverName;

	public int getLookupID() {
		return lookupID;
	}
	public void setLookupID(int lookupID) {
		this.lookupID = lookupID;
	}
	public int getAlertTypeID() {
		return alertTypeID;
	}
	public void setAlertTypeID(int alertTypeID) {
		this.alertTypeID = alertTypeID;
	}
	public String getAlertDescription() {
		return alertDescription;
	}
	public void setAlertDescription(String alertDescription) {
		this.alertDescription = alertDescription;
	}
	public String getAssignmentGroup() {
		return assignmentGroup;
	}
	public void setAssignmentGroup(String assignmentGroup) {
		this.assignmentGroup = assignmentGroup;
	}
	public String getPriority() {
		return priority;
	}
	public void setPriority(String priority) {
		this.priority = priority;
	}
	public String getSystemName() {
		return systemName;
	}
	public void setSystemName(String systemName) {
		this.systemName = systemName;
	}
	public String getInterfaceName() {
		return interfaceName;
	}
	public void setInterfaceName(String interfaceName) {
		this.interfaceName = interfaceName;
	}
	public String getErrorType() {
		return errorType;
	}
	public void setErrorType(String errorType) {
		this.errorType = errorType;
	}
	public String getServerName() {
		return serverName;
	}
	public void setServerName(String serverName) {
		this.serverName = serverName;
	}
	@Override
	public int compareTo(AlertLookup alertlookup) {

		int diff = 0;

		if(!alertDescription.equalsIgnoreCase(alertlookup.getAlertDescription())){

			if(alertlookup.getAlertDescription().toLowerCase().indexOf(alertDescription.toLowerCase()) < 0){

				diff = alertDescription.compareToIgnoreCase(alertlookup.getAlertDescription());
			}
		}

		return diff;
	}

}
