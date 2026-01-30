package com.myalert.services;

import java.util.List;

import com.myalert.model.Incident;

public interface IncidentTypeService {

public List<Incident> getIncidents(String snowFilterQuery,String mlFlag);


}
