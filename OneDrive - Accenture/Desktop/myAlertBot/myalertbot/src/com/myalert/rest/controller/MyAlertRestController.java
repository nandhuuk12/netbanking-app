package com.myalert.rest.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.myalert.biz.HealthCheckBizManagerImpl;
import com.myalert.biz.IncidentBizManagerImpl;
import com.myalert.model.AssignmentGroup;
import com.myalert.model.HealthCheckValues;
import com.myalert.utils.Configurations;
import com.myalert.utils.ServiceNow;

@RestController
@RequestMapping("/myAlertRest")
public class MyAlertRestController {

	@Autowired
	HealthCheckBizManagerImpl healthCheckBizManagerImpl;

	@Autowired
	IncidentBizManagerImpl incidentBizManagerImpl;

	@GetMapping(value="/getLastSnowConnect")
	@ResponseBody
	public String getLastSnowConnect(){

		String lastSnowConnect = "";

		lastSnowConnect = ServiceNow.getSnowLastQueryRuntime();
		return lastSnowConnect;
	}

	@GetMapping(value="/getHealthCheckValues")
	@ResponseBody
	public List<HealthCheckValues> getHealthCheckValues(){

		List<HealthCheckValues> valuesList = null;

		valuesList = healthCheckBizManagerImpl.getHealthCheckValues();
		return valuesList;
	}

	@GetMapping(value="/getIncidentsForReport")
	@ResponseBody
	public Map<String,List> getIncidentListForReport(){

		Map<String,List> incidentMap = null;

		incidentMap = incidentBizManagerImpl.getOpenIncidentList();

		return incidentMap;
	}

	@GetMapping(value="/getAssignmentGroupDetails")
	@ResponseBody
	public List<AssignmentGroup> getAssignmentGroupDetails(){

		List<AssignmentGroup> assignmentGroups = null;

		assignmentGroups = Configurations.getAssignmentGroups();

		return assignmentGroups;
	}
}
