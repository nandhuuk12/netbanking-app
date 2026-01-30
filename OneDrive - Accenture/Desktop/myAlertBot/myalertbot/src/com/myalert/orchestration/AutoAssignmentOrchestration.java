package com.myalert.orchestration;

import static com.myalert.services.AutoTicketAssignmentService.populateAssignmentStatus;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.text.StrSubstitutor;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.Alert.Scheduler.ReadSplunkBean;
import com.google.common.base.Strings;
import com.myalert.DAOImpl.AutoAssignmentDAOImpl;
import com.myalert.DAOImpl.CallAlertDAOImpl;
import com.myalert.DAOImpl.FailOverDAOImpl;
import com.myalert.DAOImpl.IncidentDAOImpl;
import com.myalert.DAOImpl.TeamsChannelStatusDAOImpl;
import com.myalert.biz.IncidentAutoAssignmentBizManagerImpl;
import com.myalert.biz.LoadBalancedAssignmentBizManagerImpl;
import com.myalert.model.AssignmentMappingStatus;
import com.myalert.model.CallAlertBean;
import com.myalert.model.FailOverFunction;
import com.myalert.model.Incident;
import com.myalert.model.ResourceData;
import com.myalert.model.RuleBean;
import com.myalert.model.ShiftView;
import com.myalert.utils.Configurations;
import com.myalert.utils.MakeCall;
import com.myalert.utils.MyAlertBizConstants;
import com.myalert.utils.SendSMS;
import com.myalert.utils.ServiceNowIntegrator;
import com.myalert.utils.ShiftViewComparator;
import com.myalert.utils.Utility;

@Service
public class AutoAssignmentOrchestration extends MyAlertBizConstants {
	private final static Logger logger = Logger.getLogger(AutoAssignmentOrchestration.class);
	static AutoAssignmentDAOImpl autoAssignmentDAO = new AutoAssignmentDAOImpl();

	static CallAlertDAOImpl callAlertDAO = new CallAlertDAOImpl();
	static LoadBalancedAssignmentBizManagerImpl loadBalancedAssignmentBizManager = new LoadBalancedAssignmentBizManagerImpl();
	private static final Map<String, String> mapConfig = Configurations.GetConfig();
	private static final ShiftView shiftView = null;
	private static final List<ShiftView> shiftViewList = null;
	private static int statusCode = 0;

	public static void triggerRule(int ruleNumber) {

		switch (ruleNumber) {
		case 1:
			monitorIncidentUpdateAndAlert();
			break;
		case 2:
			processEscalationMatrix();
			break;
		case 3:
			monitorIncidentUpdateAndAssignIncidentToSecondSupporter();
			break;
		case 4:
			processEscalationMatrixForSecondSupporterAssignment();
			break;
		case 5:
			monitorIncidentForUpdateAndAssignIncidentToEscalationManager();
			break;
		}

	}

//    samiksha: start --- added for comments update rule
	public static void triggerRulesForCommentAlerting(int ruleNumber, int ruleDays) {

		switch (ruleNumber) {

		case 1:
			monitorHighPriorityIncidentsForCall(ruleDays);
			break;
		case 2:
			monitorAllPriorityIncidentsForCall(ruleDays);
			break;
		case 3:
			monitorHighPriorityIncidentsForSMS(ruleDays);
			break;
		case 4:
			monitorAllPriorityIncidentsForSMS(ruleDays);
			break;
		case 5:
			monitorHighPriorityIncidentsForTeamsNotification(ruleDays);
			break;
		case 6:
			monitorLowPriorityIncidentsForTeamsNotification(ruleDays);
			break;
		}
	}

	private static void monitorAllPriorityIncidentsForSMS(int ruleDays) {
		// TODO Auto-generated method stub
		IncidentDAOImpl incidentDAO = new IncidentDAOImpl();
		List<Incident> incidentList = incidentDAO.getInProgressIncidentsForCommentsAlertingAllPriority();
		List<Incident> newIncidentList = new ArrayList<>();
		try {
			for (Incident incident : incidentList) {
				if (checkCommentsUpdateForDays(incident,ruleDays)) {
					newIncidentList.add(incident);
				}
			}
			Map<String, List<Incident>> assigneeIncidentMap = new HashMap<>();
			for (Incident incident : newIncidentList) {
				String assignee = incident.getAssigned_to();
				assigneeIncidentMap.computeIfAbsent(assignee, k -> new ArrayList<>()).add(incident);
			}
			System.out.println(assigneeIncidentMap);
			List<ResourceData> resourceDataList = Configurations.getResourceDetails();
			CallAlertDAOImpl callAlertDAOImpl = new CallAlertDAOImpl();
			for (Map.Entry<String, List<Incident>> entry : assigneeIncidentMap.entrySet()) {
				String assignee = entry.getKey();
				List<Incident> incidentsForAssignee = entry.getValue();
				int incidentCount = incidentsForAssignee.size();
				String call_message = "";
//				String sms_message = "Hi " + assignee + ", you have " + incidentCount+ " incidents in your bucket from more than "+ruleDays+" days for which comments are not updated.";
				String sms_message = "Hello " + assignee + ", You have  " + incidentCount+ " incidents open for over "+ruleDays+" days with no comment updates. Appreciate if you review and update them promptly. Thank you. MyAlertBot Dingle Transformation";
//
				System.out.println(call_message);
				System.out.println(sms_message);

				Optional<String> resourceId = resourceDataList.stream()
						.filter(resourceData -> resourceData.getResourceName().equalsIgnoreCase(assignee))
						.map(ResourceData::getResourceId).findFirst();
				if (resourceId.isPresent()) {
					String phoneNumber = callAlertDAOImpl.getPhoneNumberForCommentsUpdate(resourceId.get(),
							getCurrentDate());
					if (!autoAssignmentDAO.isCommentAlertTriggredSMS(assignee, getCurrentDate(),ruleDays)) {
						triggerCommunicationForCommentAlert(assignee,call_message, sms_message,phoneNumber,ruleDays);
					}
//
				}
			}
		}
		catch (ParseException e) {
			e.printStackTrace();
		}

	}

	private static void monitorLowPriorityIncidentsForTeamsNotification(int ruleDays) {
		// TODO Auto-generated method stub
			IncidentDAOImpl incidentDAO = new IncidentDAOImpl();
			List<Incident> incidentList = incidentDAO.getInProgressIncidentsForCommentsAlertingLowPriority();
			List<Incident> newIncidentList = new ArrayList<>();
			try {
				for (Incident incident : incidentList) {
					if (checkCommentsUpdateForDays(incident,ruleDays)) {
						newIncidentList.add(incident);
					}
				}
				Map<String, List<Incident>> assignmentGroupIncidentMap = new HashMap<>();
				for (Incident incident : newIncidentList) {
					String assignmentGroup = incident.getAssignedGroup();
					assignmentGroupIncidentMap.computeIfAbsent(assignmentGroup, k -> new ArrayList<>()).add(incident);
				}
				System.out.println(assignmentGroupIncidentMap);
				for (Map.Entry<String, List<Incident>> entry : assignmentGroupIncidentMap.entrySet()) {
					String assgnGrp = entry.getKey();
					List<Incident> incidentsForAssgnGrp = entry.getValue();
					ReadSplunkBean.processTeamsChannelCommunicationForCommentsAlerting(assgnGrp,incidentsForAssgnGrp, ruleDays, "low",getCurrentDate());
				}
			}
			catch (Exception e) {
				e.printStackTrace();
			}

	}
	private static void monitorHighPriorityIncidentsForTeamsNotification(int ruleDays) {
	// TODO Auto-generated method stub
		IncidentDAOImpl incidentDAO = new IncidentDAOImpl();
		List<Incident> incidentList = incidentDAO.getInProgressIncidentsForCommentsAlertingHighPriority();
		List<Incident> newIncidentList = new ArrayList<>();
		try {
			for (Incident incident : incidentList) {
				if (checkCommentsUpdateForDays(incident,ruleDays)) {
					newIncidentList.add(incident);
				}
			}
			Map<String, List<Incident>> assignmentGroupIncidentMap = new HashMap<>();
			for (Incident incident : newIncidentList) {
				String assignmentGroup = incident.getAssignedGroup();
				assignmentGroupIncidentMap.computeIfAbsent(assignmentGroup, k -> new ArrayList<>()).add(incident);
			}
			System.out.println(assignmentGroupIncidentMap);
			for (Map.Entry<String, List<Incident>> entry : assignmentGroupIncidentMap.entrySet()) {
				String assgnGrp = entry.getKey();
				List<Incident> incidentsForAssgnGrp = entry.getValue();
				ReadSplunkBean.processTeamsChannelCommunicationForCommentsAlerting(assgnGrp,incidentsForAssgnGrp, ruleDays, "high",getCurrentDate());
			}
		}
		catch (Exception e) {
			e.printStackTrace();
		}

}

	private static void monitorHighPriorityIncidentsForCall(int ruleDays) {

		IncidentDAOImpl incidentDAO = new IncidentDAOImpl();
		List<Incident> incidentList = incidentDAO.getInProgressIncidentsForCommentsAlertingHighPriority();
		List<Incident> newIncidentList = new ArrayList<>();
//    	for loop on this incidentList
//    	for each list in if(checkCommentsUpdateForFiveDays()) {add incidents to this newIncidentList}
		try {
			for (Incident incident : incidentList) {
				if (checkCommentsUpdateForDays(incident,ruleDays)) {
					newIncidentList.add(incident);
				}
			}
			Map<String, List<Incident>> assigneeIncidentMap = new HashMap<>();
			for (Incident incident : newIncidentList) {
				String assignee = incident.getAssigned_to();
				assigneeIncidentMap.computeIfAbsent(assignee, k -> new ArrayList<>()).add(incident);
			}
			System.out.println(assigneeIncidentMap);

//    	group the list for similar asignee / create MAP where key is assignee and value is list of incidents
//    	traverse around this MAP and count the number of incidents for each asignee
			List<ResourceData> resourceDataList = Configurations.getResourceDetails();
			CallAlertDAOImpl callAlertDAOImpl = new CallAlertDAOImpl();
			for (Map.Entry<String, List<Incident>> entry : assigneeIncidentMap.entrySet()) {
				String assignee = entry.getKey();
				List<Incident> incidentsForAssignee = entry.getValue();
				int incidentCount = incidentsForAssignee.size();
				String sms_message = "";
				String call_message = "Hello " + assignee + ", You have  " + incidentCount+ " incidents open for over "+ruleDays+" days with no comment updates. Appreciate if you review and update them promptly. Thank you. MyAlertBot Dingle Transformation";
//				String call_message = "Hi " + assignee + ", you have " + incidentCount+ " incidents in your bucket from more than "+ruleDays+" days for which comments are not updated.";

				System.out.println(call_message);
				System.out.println(sms_message);

				Optional<String> resourceId = resourceDataList.stream()
						.filter(resourceData -> resourceData.getResourceName().equalsIgnoreCase(assignee))
						.map(ResourceData::getResourceId).findFirst();
				if (resourceId.isPresent()) {
//          hit call_alert_config db where resourceid (select phone_number from call_alertconfig where resource_id =  ResourceId)
					String phoneNumber = callAlertDAOImpl.getPhoneNumberForCommentsUpdate(resourceId.get(),
							getCurrentDate());
//		            check auto _assignment_status_Detail tb for this assignee entry for current date
//		            If entry not present trigger communication else leave it
//		            copy and create new method similar to triggerCommunication();
					if (!autoAssignmentDAO.isCommentAlertTriggred(assignee, getCurrentDate(),ruleDays)) {
						triggerCommunicationForCommentAlert(assignee,call_message, sms_message,phoneNumber,ruleDays);
					}
//
				}
			} // for loop end
		} // try end
		catch (ParseException e) {
			e.printStackTrace();
		} // catch end
	}


	private static void monitorHighPriorityIncidentsForSMS(int ruleDays) {
		IncidentDAOImpl incidentDAO = new IncidentDAOImpl();
		List<Incident> incidentList = incidentDAO.getInProgressIncidentsForCommentsAlertingHighPriority();
		List<Incident> newIncidentList = new ArrayList<>();
		try {
			for (Incident incident : incidentList) {
				if (checkCommentsUpdateForDays(incident,ruleDays)) {
					newIncidentList.add(incident);
				}
			}
			Map<String, List<Incident>> assigneeIncidentMap = new HashMap<>();
			for (Incident incident : newIncidentList) {
				String assignee = incident.getAssigned_to();
				assigneeIncidentMap.computeIfAbsent(assignee, k -> new ArrayList<>()).add(incident);
			}
			System.out.println(assigneeIncidentMap);

			List<ResourceData> resourceDataList = Configurations.getResourceDetails();
			CallAlertDAOImpl callAlertDAOImpl = new CallAlertDAOImpl();
			for (Map.Entry<String, List<Incident>> entry : assigneeIncidentMap.entrySet()) {
				String assignee = entry.getKey();
				List<Incident> incidentsForAssignee = entry.getValue();
				int incidentCount = incidentsForAssignee.size();
				String call_message = "";
				String sms_message = "Hello " + assignee + ", You have  " + incidentCount+ " incidents open for over "+ruleDays+" days with no comment updates. Appreciate if you review and update them promptly. Thank you. MyAlertBot Dingle Transformation";
//				String sms_message = "Hi " + assignee + ", you have " + incidentCount+ " incidents in your bucket from more than "+ruleDays+" days for which comments are not updated.";

				Optional<String> resourceId = resourceDataList.stream()
						.filter(resourceData -> resourceData.getResourceName().equalsIgnoreCase(assignee))
						.map(ResourceData::getResourceId).findFirst();
				if (resourceId.isPresent()) {

					String phoneNumber = callAlertDAOImpl.getPhoneNumberForCommentsUpdate(resourceId.get(),
							getCurrentDate());

					if (!autoAssignmentDAO.isCommentAlertTriggredSMS(assignee, getCurrentDate(),ruleDays)) {
						triggerCommunicationForCommentAlert(assignee,call_message, sms_message,phoneNumber,ruleDays);
					}
				}
			}
		}
		catch (ParseException e) {
			e.printStackTrace();
		}
	}


	private static void monitorAllPriorityIncidentsForCall(int ruleDays) {
		IncidentDAOImpl incidentDAO = new IncidentDAOImpl();
		List<Incident> incidentList = incidentDAO.getInProgressIncidentsForCommentsAlertingAllPriority();
		List<Incident> newIncidentList = new ArrayList<>();
		try {
			for (Incident incident : incidentList) {
				if (checkCommentsUpdateForDays(incident,ruleDays)) {
					newIncidentList.add(incident);
				}
			}
			Map<String, List<Incident>> assigneeIncidentMap = new HashMap<>();
			for (Incident incident : newIncidentList) {
				String assignee = incident.getAssigned_to();
				assigneeIncidentMap.computeIfAbsent(assignee, k -> new ArrayList<>()).add(incident);
			}
			System.out.println(assigneeIncidentMap);
			List<ResourceData> resourceDataList = Configurations.getResourceDetails();
			CallAlertDAOImpl callAlertDAOImpl = new CallAlertDAOImpl();
			for (Map.Entry<String, List<Incident>> entry : assigneeIncidentMap.entrySet()) {
				String assignee = entry.getKey();
				List<Incident> incidentsForAssignee = entry.getValue();
				int incidentCount = incidentsForAssignee.size();
				String sms_message = "";
//				String call_message = "Hi " + assignee + ", you have " + incidentCount+ " incidents in your bucket from more than "+ruleDays+" days for which comments are not updated.";
				String call_message = "Hello " + assignee + ", You have  " + incidentCount+ " incidents open for over "+ruleDays+" days with no comment updates. Appreciate if you review and update them promptly. Thank you. MyAlertBot Dingle Transformation";
//
				System.out.println(call_message);
				System.out.println(sms_message);

				Optional<String> resourceId = resourceDataList.stream()
						.filter(resourceData -> resourceData.getResourceName().equalsIgnoreCase(assignee))
						.map(ResourceData::getResourceId).findFirst();
				if (resourceId.isPresent()) {
					String phoneNumber = callAlertDAOImpl.getPhoneNumberForCommentsUpdate(resourceId.get(),
							getCurrentDate());
					if (!autoAssignmentDAO.isCommentAlertTriggred(assignee, getCurrentDate(),ruleDays)) {
						triggerCommunicationForCommentAlert(assignee,call_message, sms_message,phoneNumber,ruleDays);
					}
//
				}
			}
		}
		catch (ParseException e) {
			e.printStackTrace();
		}

	}

//  samiksha: end --- added for comments update rule

	public static void monitorIncidentUpdateAndAlert() {

		getInProgressIncidents().forEach(incident -> {
			try {
				if (!autoAssignmentDAO.isAlertTriggred(incident.getNumber(),
						CHECK_INCIDENT_UPDATE_AND_ALERT_IF_NO_UPDATE)) {
					if (Strings.isNullOrEmpty(incident.getUpdatedBy())
							|| incident.getUpdatedBy().equalsIgnoreCase(AUTO_ASSIGNMENT_USER)) {
						if (isIncidentEligibleToCheckUpdateAndTriggerCall(incident,
								CHECK_INCIDENT_UPDATE_AND_ALERT_IF_NO_UPDATE)) {
							ShiftView view = getShiftView(incident, false);
							if (view != null) {
								triggerCommunication(incident, CHECK_INCIDENT_UPDATE_AND_ALERT_IF_NO_UPDATE,
										mapConfig.get("updateMessage"), view.getLevelId(), view.getPhoneNumber());
							}
						}
					}
				}
			} catch (Exception e) {
				logger.error("exception found while checking incident update and making call to assignee " + e);
			}
		});
	}

	public static void processEscalationMatrix() {
		List<Incident> incidentList = getInProgressIncidents();
		filterIncidentsBasedOnRule(incidentList, CHECK_INCIDENT_UPDATE_AND_ALERT_IF_NO_UPDATE);
		incidentList.forEach(incident -> {
			try {
				if (!autoAssignmentDAO.alertConfirmationStatus(incident.getNumber(),
						CHECK_INCIDENT_UPDATE_AND_ALERT_IF_NO_UPDATE)) {
					if (!autoAssignmentDAO.isAlertTriggred(incident.getNumber(),
							PROCESS_ESCALATION_MATRIX_IF_CALL_NOT_ANSWERED)) {
						if (Strings.isNullOrEmpty(incident.getUpdatedBy())
								|| incident.getUpdatedBy().equalsIgnoreCase(AUTO_ASSIGNMENT_USER)) {
							if (isIncidentEligibleToCheckUpdateAndTriggerCall(incident,
									PROCESS_ESCALATION_MATRIX_IF_CALL_NOT_ANSWERED)) {
								escalationCall(incident, PROCESS_ESCALATION_MATRIX_IF_CALL_NOT_ANSWERED, P2,
										mapConfig.get("escalationMessage"));
								if (!autoAssignmentDAO.alertConfirmationStatus(incident.getNumber(),
										PROCESS_ESCALATION_MATRIX_IF_CALL_NOT_ANSWERED)) {
									escalationCall(incident, PROCESS_ESCALATION_MATRIX_IF_CALL_NOT_ANSWERED, P3,
											mapConfig.get("escalationMessageSecondLevel"));
								}
							}
						}
					}

				}
			} catch (ParseException e) {
				logger.error("exception found while checking following escalation matrix " + e);
			}
		});
	}

	public static void monitorIncidentUpdateAndAssignIncidentToSecondSupporter() {
		List<Incident> incidentList = getInProgressIncidents();
		filterIncidentsBasedOnRule(incidentList, PROCESS_ESCALATION_MATRIX_IF_CALL_NOT_ANSWERED);
		incidentList.forEach(incident -> {
			try {
				if (!autoAssignmentDAO.isAlertTriggred(incident.getNumber(),
						CHECK_INCIDENT_UPDATE_AND_REASSIGN_TO_NEXT_RESOURCE_AND_ALERT)) {
					if (Strings.isNullOrEmpty(incident.getUpdatedBy())
							|| incident.getUpdatedBy().equalsIgnoreCase(AUTO_ASSIGNMENT_USER)) {
						if (isIncidentEligibleToCheckUpdateAndTriggerCall(incident,
								CHECK_INCIDENT_UPDATE_AND_REASSIGN_TO_NEXT_RESOURCE_AND_ALERT)) {
							ShiftView shiftView = getShiftView(incident, true);
							assert shiftView != null;
							assignIncident(incident, CHECK_INCIDENT_UPDATE_AND_REASSIGN_TO_NEXT_RESOURCE_AND_ALERT,
									mapConfig.get("secondAssignee"), shiftView.getAssignee(), shiftView.getLevelId(),
									shiftView.getPhoneNumber());
						}
					}
				}

			} catch (Exception e) {
				logger.error("exception found while checking incident update and making call to assignee " + e);
			}

		});
	}

	public static void processEscalationMatrixForSecondSupporterAssignment() {
		List<Incident> incidentList = getInProgressIncidents();
		filterIncidentsBasedOnRule(incidentList, CHECK_INCIDENT_UPDATE_AND_REASSIGN_TO_NEXT_RESOURCE_AND_ALERT);

		incidentList.forEach(incident -> {
			try {
				if (!autoAssignmentDAO.alertConfirmationStatus(incident.getNumber(),
						CHECK_INCIDENT_UPDATE_AND_REASSIGN_TO_NEXT_RESOURCE_AND_ALERT)) {
					if (!autoAssignmentDAO.isAlertTriggred(incident.getNumber(),
							PROCESS_ESCALATION_MATRIX_IF_CALL_NOT_ANSWERED_BY_NEXT_RESOURCE)) {
						if (Strings.isNullOrEmpty(incident.getUpdatedBy())
								|| incident.getUpdatedBy().equalsIgnoreCase(AUTO_ASSIGNMENT_USER)) {
							if (isIncidentEligibleToCheckUpdateAndTriggerCall(incident,
									PROCESS_ESCALATION_MATRIX_IF_CALL_NOT_ANSWERED_BY_NEXT_RESOURCE)) {
								escalationCall(incident,
										PROCESS_ESCALATION_MATRIX_IF_CALL_NOT_ANSWERED_BY_NEXT_RESOURCE, P3,
										mapConfig.get("escalationMessageSecondLevel"));
							}
						}
					}

				}
			} catch (ParseException e) {
				logger.error("exception found while checking following escalation matrix " + e);
			}
		});
	}

	public static void monitorIncidentForUpdateAndAssignIncidentToEscalationManager() {

		List<Incident> incidentList = getInProgressIncidents();
		filterIncidentsBasedOnRule(incidentList, PROCESS_ESCALATION_MATRIX_IF_CALL_NOT_ANSWERED_BY_NEXT_RESOURCE);
		incidentList.forEach(incident -> {
			try {
				if (!autoAssignmentDAO.isAlertTriggred(incident.getNumber(),
						CHECK_INCIDENT_UPDATE_AND_REASSIGN_TO_ESCALATION_AND_ALERT)) {
					if (Strings.isNullOrEmpty(incident.getUpdatedBy())
							|| incident.getUpdatedBy().equalsIgnoreCase(AUTO_ASSIGNMENT_USER)) {
						if (isIncidentEligibleToCheckUpdateAndTriggerCall(incident,
								CHECK_INCIDENT_UPDATE_AND_REASSIGN_TO_ESCALATION_AND_ALERT)) {

							List<CallAlertBean> callAlertBeanList = callAlertDAO.getCallAlertConfig(getCurrentDate(),
									incident.getAssignedGroup(), P3, P2);

							Optional<CallAlertBean> alertBean = callAlertBeanList.stream().findFirst();

							if (alertBean.isPresent()) {
								String resourceName = autoAssignmentDAO
										.getResourceName(alertBean.get().getCallNumber());
								assignIncident(incident, CHECK_INCIDENT_UPDATE_AND_REASSIGN_TO_ESCALATION_AND_ALERT,
										mapConfig.get("escalationAssignee"), resourceName,
										Math.toIntExact(alertBean.get().getAlertId()), alertBean.get().getCallNumber());
							}
						}
					}

				}
			} catch (Exception e) {
				logger.error("exception found while checking incident update and making call to assignee " + e);
			}
		});
	}

	private static void assignIncident(Incident incident, int ruleNumber, String message, String assignee, int levelId,
			String phoneNumber) {
		triggerCommunication(incident, ruleNumber, message, levelId, phoneNumber);
		ServiceNowIntegrator serviceNowIntegrator = new ServiceNowIntegrator();
		List<AssignmentMappingStatus> mappingStatusList = new ArrayList<>();

		try {
			statusCode = serviceNowIntegrator.assignIncidents(mapConfig.get("snow_mulesoft_incident_host"),
					mapConfig.get("snowUser"), mapConfig.get("snowPwd"), mapConfig.get("snow_mulesoft_incident_update"),
					assignee, incident.getNumber());

		} catch (Exception e) {
			logger.error("Exception in assignTickets to second supporter method of assignIncidents :" + e);
		}
		String status;
		if (statusCode == SUCCESS_CODE) {
			status = SUCCESS;
			assert false;
			IncidentAutoAssignmentBizManagerImpl.incrementIncidentCount(shiftViewList, shiftView, false);
		} else {
			status = FAILED;
		}
		AssignmentMappingStatus mappingStatus = new AssignmentMappingStatus();
		assert false;
		populateAssignmentStatus(incident, mappingStatus, assignee, status, mapConfig.get("snowTimeZone"));
		mappingStatusList.add(mappingStatus);
		if (mappingStatusList != null && mappingStatusList.size() > 0) {
			autoAssignmentDAO.insertAssignmentStatus(mappingStatusList);
		}
	}

	private static void escalationCall(Incident incident, Integer checkAcknowledgementAndEscalateAlertRule,
			String alertNumber, String alertMessage) throws ParseException {
		List<CallAlertBean> callAlertBeanListEscalation = callAlertDAO.getCallAlertConfig(getCurrentDate(),
				incident.getAssignedGroup(), alertNumber, incident.getPriority());
		Optional<CallAlertBean> alertBeanEscalation = callAlertBeanListEscalation.stream().findFirst();
		alertBeanEscalation.ifPresent(bean -> triggerCommunication(incident, checkAcknowledgementAndEscalateAlertRule,
				alertMessage, Math.toIntExact(bean.getAlertId()), bean.getCallNumber()));

	}

	private static List<Incident> getInProgressIncidents() {
		IncidentDAOImpl incidentDAO = new IncidentDAOImpl();
		return incidentDAO.getInProgressIncidents();
	}

	private static boolean isIncidentEligibleToCheckUpdateAndTriggerCall(Incident incident, int ruleNumber)
			throws ParseException {
		List<RuleBean> ruleBeanList = autoAssignmentDAO.getRules(incident.getAssignedGroup(), ruleNumber,
				incident.getPriority());
		Optional<RuleBean> ruleBean = ruleBeanList.stream().findFirst();
		if (ruleBean.isPresent()) {
			int minutes = getMinutes(incident);
			if (minutes >= ruleBean.get().getStartMinutes() && minutes <= ruleBean.get().getEndMinutes()) {
				return Boolean.TRUE;
			}
		}
		return Boolean.FALSE;
	}

	private static ShiftView getShiftView(Incident incident, boolean isSecondSupporter) {
		ShiftViewComparator shiftViewComparator;
		Map<String, List<ShiftView>> shiftViewMap = autoAssignmentDAO.getShiftView();
		List<ShiftView> shiftViewList = null;
		if (shiftViewMap.containsKey(SHIFT_LIST)) {
			shiftViewList = shiftViewMap.get(SHIFT_LIST);
		}
		assert shiftViewList != null;

		if (!isSecondSupporter) {
			Optional<ShiftView> shiftView = shiftViewList.stream()
					.filter(view -> view.getAssignee().equalsIgnoreCase(incident.getAssigned_to())).findFirst();
			return shiftView.orElse(null);
		} else {
			shiftViewComparator = new ShiftViewComparator();
			shiftViewList.sort(shiftViewComparator);

			if (shiftViewList.size() > 0) {
				return loadBalancedAssignmentBizManager.getNextAssigneeDetails(shiftViewList, incident);
			}
		}
		return null;
	}

	private static int getMinutes(Incident incident) throws ParseException {
		int timeDifference;
		String currentTime;
		Date ticketCreatedDate, currentDate;
		DateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		currentTime = Utility.getCurrentDatetime("CET");
		currentDate = dateTimeFormat.parse(currentTime);
		ticketCreatedDate = dateTimeFormat.parse(incident.getLogged_at());
		timeDifference = Utility.getDifferenceInMinutes(ticketCreatedDate, currentDate);
		return timeDifference;
	}

	private static void filterIncidentsBasedOnRule(List<Incident> incidentList, int ruleNumber) {
		List<String> incidents = autoAssignmentDAO.getIncidentsBasedOnRuleNumber(ruleNumber);
		if (!incidents.isEmpty()) {
			incidents.forEach(inc -> incidentList.removeIf(incident -> !incident.getNumber().equalsIgnoreCase(inc)));
		}
	}

	private static String getCurrentDate() throws ParseException {
		String currentTime;
		String currentDate;
		DateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		Map<String, String> mapConfig = Configurations.GetConfig();
		String timeZone = mapConfig.get("snowTimeZone");
		currentTime = Utility.getCurrentDatetime(timeZone);
		currentDate = dateFormat.format(dateTimeFormat.parse(currentTime));
		return currentDate;
	}

	private static String getCurrentTime() {
		Map<String, String> mapConfig = Configurations.GetConfig();
		String timeZone = mapConfig.get("snowTimeZone");
		return Utility.getCurrentDatetime(timeZone);
	}

	private static void triggerCommunication(Incident incident, int ruleNumber, String callMessage, Integer levelId,
			String phoneNumber) {

		System.out.println("inside trigger communication");
		Map<String, String> commConfig = getCommMap();
		Map<String, String> commMap = null, valuesMap, commMapSms = null;
		StrSubstitutor sub;

		try {
			logger.info("Auto Assignment Call Alert , Incident: " + incident.getNumber() + " Assignment Group: "
					+ incident.getAssignedGroup() + " AlertId : " + levelId + " Call number : " + phoneNumber);
			valuesMap = new HashMap<>();
			valuesMap.put("severity", "Priority " + incident.getPriority());
			valuesMap.put("IncidentNumber", incident.getNumber());
			sub = new StrSubstitutor(valuesMap);

			commConfig.put("callmsg", sub.replace(callMessage));
			commConfig.put("to_number", phoneNumber);

			commConfig.put("text", sub.replace(callMessage));
			commConfig.put("to_number_SMS", phoneNumber);

			Map<String, String> mapConfig = Configurations.GetConfig();
			String makecall = mapConfig.get("makecall");
			String sendsms = mapConfig.get("sendsms");
			System.out.println("makecall " + makecall);
			System.out.println("sendsms " + sendsms);

			String call_sid = "";
			String sms_sid = "";
			if (StringUtils.equalsIgnoreCase(makecall, "Y")) {
				commMap = MakeCall.Makecall(commConfig);
				if (commMap != null) {
					call_sid = commMap.get("sid");
				}
			}
			if (StringUtils.equalsIgnoreCase(sendsms, "Y")) {
				commMapSms = SendSMS.SendSMSMsg(commConfig);
				if (commMapSms != null) {
					sms_sid = commMapSms.get("sid");
				}
			}

			if (commMap != null || commMapSms != null) {
				autoAssignmentDAO.insertIncidentStatusForRuleMatch(ruleNumber, incident.getNumber(), call_sid,
						phoneNumber, getCurrentTime(), sms_sid);
			}

		} catch (Exception e) {
			logger.error("Exception in makeCall method of IncidentAutoAssignment  : " + e);
		}
	}

	public static void triggerRuleForComments(Integer ruleNumber) {
		switch (ruleNumber) {
		case 1:
			monitorIncidentForCommentsUpdate();
			break;
		case 2:
			processEscalationMatrixForComments();
			break;
		// case 4:
		// processEscalationMatrixForSecondSupporterAssignmentForComments();
		// break;
		}

	}

	private static void processEscalationMatrixForComments() {
		List<Incident> incidentList = getInProgressIncidentsForComments();
		// filterIncidentsBasedOnRule(incidentList,
		// CHECK_INCIDENT_UPDATE_AND_ALERT_IF_NO_UPDATE);

		incidentList.forEach(incident -> {
			try {
				Map<String, String> mapConfig = null;
				mapConfig = Configurations.GetConfig();
				List<FailOverFunction> failOverFunctionList = FailOverDAOImpl.getFailOverConfig();
				// if (!autoAssignmentDAO.alertConfirmationStatus(incident.getNumber(),
				// CHECK_INCIDENT_UPDATE_AND_ALERT_IF_NO_UPDATE)) {
				if (!autoAssignmentDAO.isAlertTriggred(incident.getNumber(),
						PROCESS_ESCALATION_MATRIX_IF_CALL_NOT_ANSWERED)) {
					if (checkCommentsUpdateForEscalation(incident)) {
						// String msg="Escalation Level 1 alert - Comments not updated for Incident
						// number "+incident.getNumber();
						String msg = mapConfig.get("escalation_comment_msg") + " " + incident.getNumber();
						escalationCall(incident, PROCESS_ESCALATION_MATRIX_IF_CALL_NOT_ANSWERED, P2, msg);

						List<Incident> incidents = new ArrayList<Incident>();
						incidents.add(incident);
						Optional<String> enabledForTeamsCommunication = FailOverDAOImpl
								.getEnabledStatus("teams_channel_communication", failOverFunctionList);
						if (enabledForTeamsCommunication.isPresent()
								&& enabledForTeamsCommunication.get().equalsIgnoreCase("Y")) {
							if (incidents != null && !TeamsChannelStatusDAOImpl.checkAlertEntry(incidents, 2)) {
								ReadSplunkBean.processTeamsChannelCommunicationForComments(incidents, 2);
							}
						}

					}

				}

				// }
			} catch (ParseException e) {
				logger.error("exception found while checking following escalation matrix " + e);
			}
		});

	}

	private static void monitorIncidentForCommentsUpdate() {
		Map<String, String> mapConfig = Configurations.GetConfig();
		List<FailOverFunction> failOverFunctionList = FailOverDAOImpl.getFailOverConfig();
		getInProgressIncidentsForComments().forEach(incident -> {
			// String msg = "Initial Alert - Comments not updated for Incident number " +
			// incident.getNumber();
			String msg = mapConfig.get("initial_comment_msg") + " " + incident.getNumber();
			try {
				if (!autoAssignmentDAO.isAlertTriggred(incident.getNumber(),
						CHECK_INCIDENT_UPDATE_AND_ALERT_IF_NO_UPDATE)) {
					if (checkCommentsUpdate(incident)) {
						ShiftView view = getShiftView(incident, false);
						if (view != null) {
							triggerCommunication(incident, CHECK_INCIDENT_UPDATE_AND_ALERT_IF_NO_UPDATE, msg,
									view.getLevelId(), view.getPhoneNumber());

						}
						List<Incident> incidents = new ArrayList<Incident>();
						incidents.add(incident);
						Optional<String> enabledForTeamsCommunication = FailOverDAOImpl
								.getEnabledStatus("teams_channel_communication", failOverFunctionList);
						if (enabledForTeamsCommunication.isPresent()
								&& enabledForTeamsCommunication.get().equalsIgnoreCase("Y")) {
							if (incidents != null && !TeamsChannelStatusDAOImpl.checkAlertEntry(incidents, 1)) {
								ReadSplunkBean.processTeamsChannelCommunicationForComments(incidents, 1);
							}
						}
					}

				}
			} catch (Exception e) {
				logger.error("exception found while checking incident update and making call to assignee " + e);
			}
		});

	}

	private static List<Incident> getInProgressIncidentsForComments() {
		IncidentDAOImpl incidentDAO = new IncidentDAOImpl();
		return incidentDAO.getIncidentListForComments();
	}

	private static boolean checkCommentsUpdate(Incident incident) {

		Map<String, String> mapConfig = null;
		mapConfig = Configurations.GetConfig();

		String timeZone = mapConfig.get("snowTimeZone");
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		String commentCount = incident.getCommentCount();
		String commentAuthor = incident.getCommentAuthor();
		String createdAt = incident.getOpened_at();
		String commentUpdatedOn = incident.getmaxUpdatedDate();
		String currentTime = null;

		try {

			Date createdAtDate = dateFormat.parse(createdAt);
			currentTime = Utility.getCurrentSnowQueryTime(timeZone);
			Date currentTimeFormatted = dateFormat.parse(currentTime);
			Date commentUpdatedOnDate = dateFormat.parse(commentUpdatedOn);

			long timeDifference = currentTimeFormatted.getTime() - commentUpdatedOnDate.getTime();
			long hoursDifference = timeDifference / (60 * 60 * 1000);

			String jira_user = mapConfig.get("jira_user");
			int p1_sla = Integer.parseInt(mapConfig.get("p1_sla"));
			int p2_sla = Integer.parseInt(mapConfig.get("p2_sla"));
			int p3_sla = Integer.parseInt(mapConfig.get("p3_sla"));
			int p_sla = Integer.parseInt(mapConfig.get("p_sla"));

			if (commentCount.equals("0") || (!commentCount.equals("0") && commentAuthor.equals(jira_user))
					|| (!commentCount.equals("0") && !commentAuthor.equals(jira_user))) {
				if (incident.getPriority().equals("1") && hoursDifference >= p1_sla) {
					return true;
				} else if (incident.getPriority().equals("2") && hoursDifference >= p2_sla) {
					return true;
				} else if (incident.getPriority().equals("3") && hoursDifference >= p3_sla) {
					return true;
				} else if ((incident.getPriority().equals("4"))
						|| incident.getPriority().equals("5") && hoursDifference >= p_sla) {
					return true;
				}
			}
			return false;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;

	}

	private static boolean checkCommentsUpdateForEscalation(Incident incident) {
		Map<String, String> mapConfig = null;
		mapConfig = Configurations.GetConfig();

		String timeZone = mapConfig.get("snowTimeZone");
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		String commentCount = incident.getCommentCount();
		String commentAuthor = incident.getCommentAuthor();
		String createdAt = incident.getOpened_at();
		String commentUpdatedOn = incident.getmaxUpdatedDate();
		String currentTime = null;

		try {

			Date createdAtDate = dateFormat.parse(createdAt);
			currentTime = Utility.getCurrentSnowQueryTime(timeZone);
			Date currentTimeFormatted = dateFormat.parse(currentTime);
			Date commentUpdatedOnDate = dateFormat.parse(commentUpdatedOn);

			long timeDifference = currentTimeFormatted.getTime() - commentUpdatedOnDate.getTime();
			long hoursDifference = timeDifference / (60 * 60 * 1000);

			String jira_user = mapConfig.get("jira_user");
			int p1_sla = Integer.parseInt(mapConfig.get("p1_sla"));
			int p2_sla = Integer.parseInt(mapConfig.get("p2_sla"));
			int p3_sla = Integer.parseInt(mapConfig.get("p3_sla"));
			int p_sla = Integer.parseInt(mapConfig.get("p_sla"));

			if (commentCount.equals("0") || (!commentCount.equals("0") && commentAuthor.equals(jira_user))
					|| (!commentCount.equals("0") && !commentAuthor.equals(jira_user))) {
				if (incident.getPriority().equals("1") && hoursDifference >= p1_sla + 1) {
					return true;
				} else if (incident.getPriority().equals("2") && hoursDifference >= p2_sla + 1) {
					return true;
				} else if (incident.getPriority().equals("3") && hoursDifference >= p3_sla + 1) {
					return true;
				} else if ((incident.getPriority().equals("4"))
						|| incident.getPriority().equals("5") && hoursDifference >= p_sla + 1) {
					return true;
				}
			}

			return false;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;

	}



//	samiksha : added for 5 days
	private static boolean checkCommentsUpdateForDays(Incident incident, int days) {

		Map<String, String> mapConfig = null;
		mapConfig = Configurations.GetConfig();

		String timeZone = mapConfig.get("snowTimeZone");
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		String commentCount = incident.getCommentCount();
		String commentAuthor = incident.getCommentAuthor();
		String createdAt = incident.getOpened_at();
//		String commentUpdatedOn = incident.getmaxUpdatedDate();
		String currentTime = null;

		try {

			Date createdAtDate = dateFormat.parse(createdAt);
			currentTime = Utility.getCurrentSnowQueryTime(timeZone);
			Date currentTimeFormatted = dateFormat.parse(currentTime);
//			Date commentUpdatedOnDate = dateFormat.parse(commentUpdatedOn);
//			long timeDifference = currentTimeFormatted.getTime() - commentUpdatedOnDate.getTime();

			long timeDifference = currentTimeFormatted.getTime() - createdAtDate.getTime();

			long hoursDifference = timeDifference / (60 * 60 * 1000);
			String jira_user = mapConfig.get("jira_user");
			if (commentCount.equals("0") || (!commentCount.equals("0") && commentAuthor.equals(jira_user))) {
				if (hoursDifference >= days * 24) {
					return true;
				}
			}
			return false;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;

	}


//	samiksha : comment update trigger communication

	private static void triggerCommunicationForCommentAlert(String assignee, String callMessage,String smsMessage,String phoneNumber,int ruleDays) {

		Map<String, String> commConfig = getCommMap();
		Map<String, String> commMap = null, valuesMap, commMapSms = null;
		StrSubstitutor sub;

		try {
			logger.info("Comments Call Alert , Call number : " + phoneNumber +"assignee : " + assignee);
			valuesMap = new HashMap<>();

			sub = new StrSubstitutor(valuesMap);

			commConfig.put("callmsg", sub.replace(callMessage));
			commConfig.put("to_number", phoneNumber);

			commConfig.put("text", sub.replace(smsMessage));
			commConfig.put("to_number_SMS", phoneNumber);

			Map<String, String> mapConfig = Configurations.GetConfig();
			String makecall = mapConfig.get("makecall");
			String sendsms = mapConfig.get("sendsms");
			System.out.println("makecall " + makecall);
			System.out.println("sendsms " + sendsms);

			String call_sid = "";
			String sms_sid = "";
			if (StringUtils.equalsIgnoreCase(makecall, "Y") && !StringUtils.equalsIgnoreCase(callMessage, "")) {
				commMap = MakeCall.Makecall(commConfig);
				if (commMap != null) {
					call_sid = commMap.get("sid");
				}
			}
			if (StringUtils.equalsIgnoreCase(sendsms, "Y") && !StringUtils.equalsIgnoreCase(smsMessage, "")) {
				commMapSms = SendSMS.SendSMSMsg(commConfig);
				if (commMapSms != null) {
					sms_sid = commMapSms.get("sid");
				}
			}
			//harcoded please remove later
//			call_sid = "call_sid_zzzz";
//			sms_sid = "sms_sid_xxxx";
			if (commMap != null || commMapSms != null) {
				autoAssignmentDAO.insertAsigneeStatusForCommentsUpdate(assignee, call_sid, sms_sid, phoneNumber, getCurrentDate(), ruleDays);
			}

		} catch (Exception e) {
			logger.error("Exception in makeCall method of IncidentAutoAssignment  : " + e);
		}
	}

}
