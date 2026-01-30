package com.myalert.biz;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.lang3.text.StrSubstitutor;
import org.apache.http.HttpStatus;
import org.apache.log4j.Logger;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.google.common.base.Strings;
import com.myalert.DAOImpl.AutoAssignmentDAOImpl;
import com.myalert.DAOImpl.BASDAssignmentGroupReplacementDAOImpl;
import com.myalert.DAOImpl.CallAlertDAOImpl;
import com.myalert.DAOImpl.IncidentDAOImpl;
import com.myalert.model.AssignmentMapping;
import com.myalert.model.AssignmentMappingStatus;
import com.myalert.model.CallAlertStatusBean;
import com.myalert.model.CommunicationAPIConfig;
import com.myalert.model.Incident;
import com.myalert.model.ResourceData;
import com.myalert.utils.Configurations;
import com.myalert.utils.MyAlertBizConstants;
import com.myalert.utils.SendSMS;
import com.myalert.utils.ServiceNowIntegrator;
import com.myalert.utils.TeamsHelper;
import com.myalert.utils.Utility;

@Service
public class AutoAssignmentBizManagerImpl extends MyAlertBizConstants {

	private final static Logger logger = Logger.getLogger(AutoAssignmentBizManagerImpl.class);

	private final static String NEW ="New", RESOLVED="Resolved", CLOSED="Closed",
			                    SUCCESS = "Success", FAILED = "Failed", YES = "Y";

	private final static int SUCCESS_CODE = 200;
	DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	DateFormat timeFormat = new SimpleDateFormat("HH:mm");

	@Autowired
	AutoAssignmentDAOImpl autoAssignmentDAOImpl;

	@Autowired
	ServiceNowIntegrator serviceNowIntegrator;

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Async
	public void assignTickets(List<Incident> incidentsList){
		AutoAssignmentDAOImpl autoAssignmentDAOImpl;
		IncidentDAOImpl incidentDAOImpl;
		ServiceNowIntegrator serviceNowIntegrator;

		List<AssignmentMapping> mappingList = null, assignmentConfigList;
		List<AssignmentMappingStatus> mappingStatusList;
		List<Incident> incidents;

		AssignmentMapping mapping, mappingObj;
		AssignmentMappingStatus mappingStatus;

		Map <String,String> mapConfig;
		Map<Object,Object> assignmentMap;
		Map<String,List<AssignmentMapping>> assignmentConfigMap = null;

		DateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		DateFormat timeFormat = new SimpleDateFormat("HH:mm");

		Date shiftStartTime = null,shiftEndTime = null,currentDate=null,currentTimepart=null;

		DateTime currentDateTime , endDateTime;

		StringBuffer incidentBuffer;

		String snowHost,snowUsr,snowPwd,snowAutoAssignUrl, timeZone, incidentsStr,currentTime,currentTimeString,currentDateStr, key;
		int searchIndex, statusCode;

		boolean timeMatch = false, dayMatch = false;

		try{

			//removePredicate = (Incident incident) -> removeIncidents(incident);
			autoAssignmentDAOImpl = new AutoAssignmentDAOImpl();
			incidents = incidentsList;

			if(incidents.size() > 0){

				//incidents.removeIf(removePredicate);

				mappingStatusList = new ArrayList<>();

				incidentDAOImpl = new IncidentDAOImpl();

				mapConfig = Configurations.GetConfig();

				snowHost = mapConfig.get("snow_mulesoft_incident_host");
				snowUsr = mapConfig.get("snowUser");
				snowPwd = mapConfig.get("snowPwd");
				snowAutoAssignUrl = mapConfig.get("snow_mulesoft_incident_update");
				timeZone  = mapConfig.get("snowTimeZone");

				currentTime  = Utility.getCurrentDatetime(timeZone);

				currentDate = dateTimeFormat.parse(currentTime);
				currentDateStr = dateFormat.format(currentDate);
				currentTimeString = timeFormat.format(currentDate);
				currentTimepart = timeFormat.parse(currentTimeString);

				currentDateTime = new DateTime(currentDate);

				assignmentMap = autoAssignmentDAOImpl.getAssignmentMapping(currentDateStr);

				if(assignmentMap.containsKey(LIST_NAME)){

					mappingList = (List)assignmentMap.get(LIST_NAME);
				}
				if(assignmentMap.containsKey(MAP_NAME)){

					assignmentConfigMap = (Map)assignmentMap.get(MAP_NAME);
				}

				assert mappingList != null;
				if(mappingList.size() > 0){

					serviceNowIntegrator = new ServiceNowIntegrator();

					Collections.sort(mappingList);
					mapping = new AssignmentMapping();

					incidentBuffer = new StringBuffer();

					for(Incident incident: incidents){
						if (incident.getAssignedGroup().equalsIgnoreCase(REPLACEMENT_ASSIGNMENT_GROUP)){
							BASDAssignmentGroupReplacementDAOImpl basdAssignmentGroupReplacementDAO = new BASDAssignmentGroupReplacementDAOImpl();
							String newAssignmentGroup = basdAssignmentGroupReplacementDAO.getReplacementAssignmentGroup(incident.getApplication(),incident.getAssignedGroup());
							if (!Strings.isNullOrEmpty(newAssignmentGroup)){
								incident.setAssignedGroup(newAssignmentGroup);
								incident.setBASDAssignmentGroup(true);
							}
						}

						mapping.setAssignmentGroup(incident.getAssignedGroup());
						mapping.setPriority(incident.getPriority());
						mapping.setApplication(incident.getApplication());

						searchIndex = Collections.binarySearch(mappingList, mapping);

						if(searchIndex < 0 && mapping.getApplication()!=null && !mapping.getApplication().equalsIgnoreCase(DEFAULT)){
							mapping.setApplication(DEFAULT);
							searchIndex = Collections.binarySearch(mappingList, mapping);
						}

						logger.info("Auto assignment incident : "+incident.getNumber());

						if(searchIndex >=0){

							mappingObj = mappingList.get(searchIndex);

							logger.info("Auto assignment incident : "+incident.getNumber() +" Mapped Assignee : "+mappingObj.getAssignee());

							key = String.format("%s%s%s%s%s", mappingObj.getAssignmentGroup(), DELIMITER,mappingObj.getApplication(),
									DELIMITER,mappingObj.getPriority());

							if(assignmentConfigMap!=null && assignmentConfigMap.containsKey(key)){

								assignmentConfigList = assignmentConfigMap.get(key);

								for(AssignmentMapping configObj : assignmentConfigList){

									timeMatch = Utility.isTimeInBetween(configObj.getShiftStartTime(),configObj.getShiftEndTime(),currentTime);
									dayMatch = Utility.isDayInBetween(configObj.getStartDay(), configObj.getEndDay(), currentDateTime.getDayOfWeek());

									if (dayMatch && timeMatch){
										if (!incident.isBASDAssignmentGroup()) {
											statusCode = serviceNowIntegrator.assignIncidents(snowHost, snowUsr, snowPwd, snowAutoAssignUrl, configObj.getAssignee(), incident.getNumber());
										}else {
											statusCode = serviceNowIntegrator.changeAssignmentGroupAndAssignIncident(mapConfig.get("snow_mulesoft_incident_host"),
													mapConfig.get("snowUser"),
													mapConfig.get("snowPwd"),
													mapConfig.get("snow_mulesoft_incident_update"),
													configObj.getAssignee(),
													incident.getNumber(),
													incident.getAssignedGroup());

											if (statusCode == HttpStatus.SC_OK){
												IncidentDAOImpl incidentDAO = new IncidentDAOImpl();
												incidentDAO.insertReplacementLog(incident.getNumber(),REPLACEMENT_ASSIGNMENT_GROUP,incident.getAssignedGroup());
											}
										}

										mappingStatus  = populateAssignmentStatus(incident,configObj,statusCode, timeZone);
										mappingStatusList.add(mappingStatus);

										if(statusCode == SUCCESS_CODE){
											try {
												TeamsHelper teamsHelper = new TeamsHelper();
												teamsHelper.sendTeamsChannelCommunication(configObj.getAssignee(),incident);
											}catch (Exception e){
												logger.error("Teams channel communication failed for the incident : " + incident.getNumber());
											}
											incidentBuffer.append("'").append(incident.getNumber()).append("',");
											triggerCommunication(incident,configObj.getAssignee());
											break;
										}
									}
								}
							}
						}
					}

					if(mappingStatusList.size() > 0){

						autoAssignmentDAOImpl.insertAssignmentStatus(mappingStatusList);
					}

					if(incidentBuffer.length() > 0){

						incidentsStr = incidentBuffer.toString().substring(0,incidentBuffer.toString().lastIndexOf(","));
						incidentDAOImpl.updateIncidentStatus(incidentsStr, timeZone);
					}
				}
			}

		}catch(Exception e){

			logger.error("Exception in assignTickets method of AutoAssignmentBizManagerImpl : "+ e.getStackTrace()[2].getLineNumber());
		}
	}

	private static void triggerCommunication(Incident incident, String resourceId) {
		Map<String, String> commConfig = new HashMap<>();
		Map<String, String> mapConfig = Configurations.GetConfig();
		String smsMessage = mapConfig.get("smsMessage");
		String timeZone = mapConfig.get("snowTimeZone");
		CommunicationAPIConfig apiConfig;
		apiConfig = Configurations.getCommunicationAPIConfig();
		commConfig.put("ACCOUNT_SID_SMS", apiConfig.getCallAccountSID());
		commConfig.put("AUTH_TOKEN_SMS", apiConfig.getAuthToken());
		commConfig.put("from_number_SMS", apiConfig.getCallFromNumber());
		CallAlertStatusBean alertStatusBean;
		Map<String, String> commMap, valuesMap;
		StrSubstitutor sub;

		List<ResourceData> resourceDataList = Configurations.getResourceDetails();
		Optional<ResourceData> optionalResourceData = resourceDataList.stream()
				.filter(resourceData -> resourceData.getResourceId().equalsIgnoreCase(resourceId))
				.findFirst();

		if (optionalResourceData.isPresent()) {
			try {
				alertStatusBean = new CallAlertStatusBean();
				valuesMap = new HashMap<>();
				if (optionalResourceData.get().getResourceName() != null) {
					valuesMap.put("name", optionalResourceData.get().getResourceName());
				}
				valuesMap.put("severity", "Priority " + incident.getPriority());
				valuesMap.put("IncidentNumber", incident.getNumber());
				valuesMap.put("AssignmentGroup", incident.getAssignedGroup());
				sub = new StrSubstitutor(valuesMap);

				alertStatusBean.setIncidentNo(incident.getNumber());
				alertStatusBean.setAlertId(1);
				alertStatusBean.setCallNumber(optionalResourceData.get().getPhoneNumber());
				alertStatusBean.setAssignmentGroup(incident.getAssignedGroup());
				alertStatusBean.setCallTime(Utility.getCurrentDatetime(timeZone));
				alertStatusBean.setCommChannel("sms");
				alertStatusBean.setCriteriaDtl(incident.getPriority());
				commConfig.put("text", sub.replace(smsMessage));
				commConfig.put("to_number_SMS", optionalResourceData.get().getPhoneNumber());
				commMap = SendSMS.SendSMSMsg(commConfig);
				if (commMap != null) {
					alertStatusBean.setCallSID(commMap.get("sid"));
					new CallAlertDAOImpl().insertSMSCommStatus(alertStatusBean);
				}
			} catch (Exception e) {
				logger.error("Exception in send SMS for method of Auto assignment Bizmanager  : " + e);
			}
		}
	}


	public void assignTickets(){
		List<Incident> incidents;
		incidents = autoAssignmentDAOImpl.getUnAssignedIncidents();
		assignTickets(incidents);
	}

	private AssignmentMappingStatus populateAssignmentStatus(Incident incident, AssignmentMapping mappingObj,int statusCode, String timeZone){

		AssignmentMappingStatus assignmentMappingStatus = null;

		String currentTime = null;

		try{

			assignmentMappingStatus = new AssignmentMappingStatus();
			assignmentMappingStatus.setIncidentNumber(incident.getNumber());
			assignmentMappingStatus.setAssignmentGroup(incident.getAssignedGroup());
			assignmentMappingStatus.setAssignee(mappingObj.getAssignee());
			assignmentMappingStatus.setPriority(incident.getPriority());

			if(statusCode == SUCCESS_CODE){

				assignmentMappingStatus.setAssignmentStatus(SUCCESS);
			}else{

				assignmentMappingStatus.setAssignmentStatus(FAILED);
			}

			currentTime = Utility.getCurrentDatetime(timeZone);

			assignmentMappingStatus.setCreatedTime(currentTime);
			assignmentMappingStatus.setLastUpdatedTime(currentTime);

		}catch(Exception e){

			logger.error("Exception in populateAssignmentStatus method of AutoAssignmentBizManagerImpl : "+e.getStackTrace()[2].getLineNumber());
		}

		return assignmentMappingStatus;
	}

	private static boolean removeIncidents(Incident incident) {

		if (incident.getIncident_state().equalsIgnoreCase(RESOLVED) ||
			incident.getIncident_state().equalsIgnoreCase(CLOSED)||
			(incident.getAssigned_to() !=null &&
			 !incident.getAssigned_to().trim().equalsIgnoreCase(""))) {

			return true;
		}

		return false;
	}
}
