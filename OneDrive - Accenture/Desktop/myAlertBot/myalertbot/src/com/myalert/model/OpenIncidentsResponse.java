package com.myalert.model;

import java.util.ArrayList;
import java.util.List;

public class OpenIncidentsResponse {


	private List<Incident> incidentList = new ArrayList<>();
	private boolean alertSound;
	public List<Incident> getIncidentList() {
		return incidentList;
	}
	public void setIncidentList(List<Incident> incidentList) {
		this.incidentList = incidentList;
	}
	public boolean getAlertSound() {
		return alertSound;
	}
	public void setAlertSound(boolean alertSound) {
		this.alertSound = alertSound;
	}



}
