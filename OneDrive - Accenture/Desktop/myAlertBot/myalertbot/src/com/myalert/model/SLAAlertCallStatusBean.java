package com.myalert.model;


public class SLAAlertCallStatusBean implements Comparable<SLAAlertCallStatusBean> {

	private String incidentNo;
	private String alertId;

	public String getAlertId() {
		return alertId;
	}
	public void setAlertId(String alertId) {
		this.alertId = alertId;
	}
	public String getIncidentNo() {
		return incidentNo;
	}
	public void setIncidentNo(String incidentNo) {
		this.incidentNo = incidentNo;
	}


	@Override
	public int compareTo(SLAAlertCallStatusBean o) {
		return this.incidentNo.compareTo(o.getIncidentNo());
	}

}
