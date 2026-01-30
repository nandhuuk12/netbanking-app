package com.Alert.Scheduler;

import java.util.List;

import com.myalert.model.Incident;

public interface IncidentTypeService {

public List<Incident> getIncidents(String snowFilterQuery);

}
