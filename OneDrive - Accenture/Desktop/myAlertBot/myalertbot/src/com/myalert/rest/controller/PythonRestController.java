package com.myalert.rest.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.Alert.Scheduler.ReadSplunkBean;
import com.myalert.DAOImpl.AutoAssignmentDAOImpl;
import com.myalert.DAOImpl.FailOverDAOImpl;
import com.myalert.biz.IncidentAutoAssignmentBizManagerImpl;
import com.myalert.biz.SLAAlertBizManagerImpl;
import com.myalert.model.AssignmentMappingStatus;
import com.myalert.model.FailOverFunction;
import com.myalert.model.Incident;
import com.myalert.utils.Configurations;

@RestController
@RequestMapping("/service")
public class PythonRestController {
	@Autowired
	private final static Logger logger = Logger.getLogger(PythonRestController.class);

	@RequestMapping(value = "/sendIncidents", method = RequestMethod.POST)
	public String sendIncidents(@RequestBody String incidents) {

		String status = "SUCCESS";
		try {
			List<Incident> incidentList = new ArrayList<>();
			incidents = "{\"data\":" + incidents + "}";
			logger.info("sendIncidents: " + incidents);
			System.out.println("sendIncidents: " + incidents);
			JSONObject jsonObj = new JSONObject(incidents);
			String response_incidents = jsonObj.getString("data");
			JSONArray response = new JSONArray(response_incidents);
			System.out.println("size of incidents " + response.length());
			String queueNames = Configurations.getSnowFilterQuery();
			List<String> assignmentGrplist = Stream.of(queueNames.split(",")).map(String::trim)
					.collect(Collectors.toList());
			JSONObject Obj;
			for (int i = 0; i < response.length(); i++) {
				Incident incident = new Incident();
				Obj = (JSONObject) response.get(i);
				if (assignmentGrplist.contains(Obj.getString("assignment_grp"))) {
					incident.setNumber(Obj.getString("number"));
					incident.setCommentCount(Obj.getString("comment_count"));
					incident.setCommentAuthor(Obj.getString("comment_author"));
					if (Obj.getString("comment_max_updated_date") == ""
							|| Obj.getString("comment_max_updated_date").isEmpty()
							|| Obj.getString("comment_max_updated_date").equalsIgnoreCase("")) {
						incident.setmaxUpdatedDate(Obj.getString("opened_at"));
					} else {
						incident.setmaxUpdatedDate(Obj.getString("comment_max_updated_date"));
					}
					incident.setShort_description(Obj.getString("summary"));
					incident.setPriority(Obj.getString("priority"));
					incident.setUpdatedBy(Obj.getString("updated_by"));
					incident.setOpened_at(Obj.getString("opened_at"));
					incident.setUpdated_on(Obj.getString("updated_on"));
					incident.setIncident_state(Obj.getString("status"));
					incident.setAssignedGroup(Obj.getString("assignment_grp"));
					incident.setAssigned_to(Obj.getString("assignee"));
					incident.setApplication(Obj.getString("application"));
					incident.setIsCommentUpdate(Obj.getString("isCommentUpdate"));
					incidentList.add(incident);
				}
			}
			ReadSplunkBean.saveIncidents(incidentList);
		} catch (Exception e) {

			logger.error(e.getMessage());
			status = "FAILED";

		}
		return status;

	}

	@RequestMapping(value = "/sendIncidentsReassignment", method = RequestMethod.POST)
	public String sendIncidentsProcessReassignment(@RequestBody String incidents) {

		String status = "SUCCESS";
		try {
			List<String> incidentList = new ArrayList<>();
			incidents = "{\"data\":" + incidents + "}";
			logger.info("sendIncidentsProcessReassignment: " + incidents);
			System.out.println("sendIncidents: " + incidents);
			JSONObject jsonObj = new JSONObject(incidents);
			String response_incidents = jsonObj.getString("data");
			JSONArray response = new JSONArray(response_incidents);
			System.out.println("size of incidents " + response.length());
			String queueNames = Configurations.getSnowFilterQuery();
			List<String> assignmentGrplist = Stream.of(queueNames.split(",")).map(String::trim)
					.collect(Collectors.toList());
			JSONObject Obj;
			for (int i = 0; i < response.length(); i++) {
				Obj = (JSONObject) response.get(i);
				if (!assignmentGrplist.contains(Obj.getString("assignment_grp"))) {

					incidentList.add(Obj.getString("number"));
				}
			}
			SLAAlertBizManagerImpl.processReAssignments(incidentList);
		} catch (Exception e) {

			logger.error(e.getMessage());
			status = "FAILED";

		}
		return status;

	}

	@RequestMapping(value = "/callAutoAssignment", method = RequestMethod.POST)
	public List<AssignmentMappingStatus> callAutoAssignment(@RequestBody String timestamp) {

		List<AssignmentMappingStatus> assignmentStatus = new ArrayList<>();
		try {
			JSONObject jsonObj = new JSONObject(timestamp);
			String lastSnowQueryTime = jsonObj.getString("timestamp");
			System.out.println(lastSnowQueryTime);
			List<FailOverFunction> failOverFunctionList = FailOverDAOImpl.getFailOverConfig();
			Optional<String> enabledForAutoAssignment = FailOverDAOImpl.getEnabledStatus("Incident AutoAssignment",
					failOverFunctionList);
			if (enabledForAutoAssignment.isPresent() && enabledForAutoAssignment.get().equalsIgnoreCase("Y")) {
				assignmentStatus = IncidentAutoAssignmentBizManagerImpl.assignIncidentAndSendSMS(lastSnowQueryTime);
			}

			if (assignmentStatus != null) {
				assignmentStatus.forEach(assignmentMappingStatus -> {
					logger.debug("In callAutoAssignment API");
					logger.debug(
							assignmentMappingStatus.getIncidentNumber() + "=" + assignmentMappingStatus.getAssignee());
				});
			}

		}  catch (Exception e) {
		    logger.error("Exception in callAutoAssignment: " + e.getMessage());
		    return assignmentStatus; // Still return empty list
		}

		// appendPrimaryCallAttendedStatus(assignmentStatus);
		/*
		 * if(assignmentStatus.size()>0) {
		 *
		 * }
		 */
		logger.info("callAutoAssignment " + assignmentStatus.size() + "," + assignmentStatus.get(0).getAssignee());

		return assignmentStatus;

	}

	@RequestMapping(value = "/updateSnowQueryDetails", method = RequestMethod.POST)
	public List<AssignmentMappingStatus> updateSnowQueryDetails(@RequestBody String timestamp) {

		List<AssignmentMappingStatus> assignmentStatus = new ArrayList<>();
		try {
			JSONObject jsonObj = new JSONObject(timestamp);
			String lastSnowQueryTime = jsonObj.getString("timestamp");
			System.out.println(lastSnowQueryTime);
			ReadSplunkBean.updateLastQueryRuntime(lastSnowQueryTime);

		} catch (Exception e) {

			logger.error(e.getMessage());

		}
		return assignmentStatus;

	}

	@RequestMapping(value = "/populateAssignmentStatus", method = RequestMethod.POST)
	public void populateAssignmentStatus(@RequestBody String incidents) {

		AutoAssignmentDAOImpl autoAssignmentDAO = new AutoAssignmentDAOImpl();
		try {

			incidents = "{\"data\":" + incidents + "}";
			JSONObject jsonObj = new JSONObject(incidents);
			String response_incidents = jsonObj.getString("data");
			List<AssignmentMappingStatus> assignmentMappingStatusList = new ArrayList<>();
			JSONArray response = new JSONArray(response_incidents);
			System.out.println("size of incidents populateAssignmentStatus: " + response.length());

			JSONObject Obj;
			for (int i = 0; i < response.length(); i++) {
				AssignmentMappingStatus assignmentMappingStatus = new AssignmentMappingStatus();
				Obj = (JSONObject) response.get(i);
				assignmentMappingStatus.setIncidentNumber(Obj.getString("incidentNumber"));
				assignmentMappingStatus.setAssignee(Obj.getString("assignee"));
				assignmentMappingStatus.setAssignmentGroup(Obj.getString("assignmentGroup"));
				assignmentMappingStatus.setCreatedTime(Obj.getString("createdTime"));
				assignmentMappingStatus.setLastUpdatedTime(Obj.getString("lastUpdatedTime"));
				assignmentMappingStatus.setPriority(Obj.getString("priority"));
				assignmentMappingStatus.setAssignmentStatus(Obj.getString("assignmentStatus"));
				assignmentMappingStatusList.add(assignmentMappingStatus);
			}

			//autoAssignmentDAO.bulkCallAutoAssignmentSuccess(assignmentMappingStatusList);

			logger.info("before updateAssignedTo : " + assignmentMappingStatusList.size());
			System.out.println("before updateAssignedTo : " + assignmentMappingStatusList.size());
			autoAssignmentDAO.updateAssignedTo(assignmentMappingStatusList);

			logger.info("after updateAssignedTo");
			System.out.println("after updateAssignedTo");
			autoAssignmentDAO.insertAssignmentStatus(assignmentMappingStatusList);

		} catch (Exception e) {
			logger.error(e.getMessage());
		}

	}

	@RequestMapping(value = "/updateAutoAssignment", method = RequestMethod.POST)
	public List<AssignmentMappingStatus> updateAutoAssignment(@RequestBody String timestamp) {

		List<AssignmentMappingStatus> assignmentStatus = new ArrayList<>();
		try {
			JSONObject jsonObj = new JSONObject(timestamp);
			String lastSnowQueryTime = jsonObj.getString("timestamp");
			System.out.println(lastSnowQueryTime);
			List<FailOverFunction> failOverFunctionList = FailOverDAOImpl.getFailOverConfig();
			Optional<String> enabledForAutoAssignment = FailOverDAOImpl.getEnabledStatus("Update AutoAssignment",
					failOverFunctionList);
			if (enabledForAutoAssignment.isPresent() && enabledForAutoAssignment.get().equalsIgnoreCase("Y")) {
				assignmentStatus = IncidentAutoAssignmentBizManagerImpl.updateAutoAssigmentAndSendSMS(lastSnowQueryTime);
			}

			if(assignmentStatus!=null) {
				assignmentStatus.forEach(assignmentMappingStatus -> {
					logger.debug("In updateAutoAssignment API");
					logger.debug(assignmentMappingStatus.getIncidentNumber() + "=" + assignmentMappingStatus.getAssignee());
				});
			}

		} catch (Exception e) {
			logger.error(e.getMessage());
		}

		logger.info("updateAutoAssignment " + assignmentStatus.size() + "," + assignmentStatus.get(0).getAssignee());

		return assignmentStatus;

	}

	public void appendPrimaryCallAttendedStatus(List<AssignmentMappingStatus> assignmentStatus) {

		com.myalert.DAOImpl.CallAlertDAOImpl callAlertDAOImpl = new com.myalert.DAOImpl.CallAlertDAOImpl();
		for (AssignmentMappingStatus element : assignmentStatus) {
			element.setPrimaryCallAttended(
					callAlertDAOImpl.getCallAlertStatusForInProgress(element.getIncidentNumber()));
		}
	}

}
