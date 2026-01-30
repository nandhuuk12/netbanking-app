package com.myalert.biz;

import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.lang3.text.StrSubstitutor;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.google.common.base.Strings;
import com.myalert.DAOImpl.AutoAssignmentDAOImpl;
import com.myalert.DAOImpl.BASDAssignmentGroupReplacementDAOImpl;
import com.myalert.DAOImpl.CallAlertDAOImpl;
import com.myalert.model.AssignmentMappingStatus;
import com.myalert.model.CallAlertStatusBean;
import com.myalert.model.CommunicationAPIConfig;
import com.myalert.model.Incident;
import com.myalert.model.ResourceData;
import com.myalert.model.ShiftView;
import com.myalert.utils.Configurations;
import com.myalert.utils.MakeCall;
import com.myalert.utils.MyAlertBizConstants;
import com.myalert.utils.SendSMS;
import com.myalert.utils.ServiceNowIntegrator;
import com.myalert.utils.ShiftViewComparator;
import com.myalert.utils.Utility;

@Service
public class IncidentAutoAssignmentBizManagerImpl extends MyAlertBizConstants {
	private final static Logger logger = Logger.getLogger(IncidentAutoAssignmentBizManagerImpl.class);

	private static AutoAssignmentDAOImpl autoAssignmentDAO = null;
	private static final CallAlertDAOImpl callAlertDAO = new CallAlertDAOImpl();

	private static List<AssignmentMappingStatus> mappingStatusList = null;
	private static List<ShiftView> shiftViewList, criticalViewList = null;

	private static final Map<String, String> mapConfig = Configurations.GetConfig();
	private static String status = "";
	private static int statusCode = 0;

	public static List<AssignmentMappingStatus> assignIncidentAndSendSMS(String lastSnowQueryRunTime) {

		try {

			autoAssignmentDAO = new AutoAssignmentDAOImpl();
			Map<String, List<ShiftView>> shiftViewMap = autoAssignmentDAO.getShiftView();

			if (shiftViewMap.containsKey(SHIFT_LIST)) {
				shiftViewList = shiftViewMap.get(SHIFT_LIST);
			}
			if (shiftViewMap.containsKey(CRITICAL_LIST)) {
				criticalViewList = shiftViewMap.get(CRITICAL_LIST);
			}
			mappingStatusList = new ArrayList<>();
			ShiftViewComparator shiftViewComparator = new ShiftViewComparator();
			ShiftView shiftView = new ShiftView();

			List<Incident> unAssignedIncidents = autoAssignmentDAO.getAllUnAssignedIncidents();
			logger.debug("unAssignedIncidents Size in assignIncidentAndSendSMS " + unAssignedIncidents.size());
			if (unAssignedIncidents != null && unAssignedIncidents.size() > 0) {

				List<Incident> highPriorityIncidents = unAssignedIncidents.stream()
						.filter(incident -> incident.getPriority().equals(P1) || incident.getPriority().equals(P2))
						.collect(Collectors.toList());

				logger.debug("highPriorityIncidents Size in unAssignedIncidents " + unAssignedIncidents.size());

				if (!highPriorityIncidents.isEmpty()) {
					highPriorityIncidents.forEach(incident -> {
						getShiftViewAndAssignIncident(incident, mappingStatusList, criticalViewList, shiftViewList,
								shiftViewComparator, shiftView, true);
					});
				}

				List<Incident> lowPriorityIncidents = unAssignedIncidents
						.stream().filter(incident -> incident.getPriority().equals(P3)
								|| incident.getPriority().equals(P4) || incident.getPriority().equals(P5))
						.collect(Collectors.toList());

				logger.debug("lowPriorityIncidents Size in unAssignedIncidents " + unAssignedIncidents.size());

				lowPriorityIncidents.forEach(incident -> {
					if (shiftViewList.size() > 0) {
						getShiftViewAndAssignIncident(incident, mappingStatusList, criticalViewList, shiftViewList,
								shiftViewComparator, shiftView, false);
					}
				});
			}

			/*
			 * if (mappingStatusList != null && mappingStatusList.size() > 0) {
			 * autoAssignmentDAO.insertAssignmentStatus(mappingStatusList); }
			 */

			mappingStatusList.forEach(assignmentMappingStatus -> {
				logger.debug("In assignIncidentAndSendSMS");
				logger.debug(assignmentMappingStatus.getIncidentNumber() + "=" + assignmentMappingStatus.getAssignee());
			});

		} catch (Exception e) {
			logger.error("Exception in assignTickets method of IncidentAutoAssignment :"
					+ Arrays.toString(e.getStackTrace()));
		}
		return mappingStatusList;
	}

	public static ShiftView getAssigneeDetails(List<ShiftView> shiftViewList, Incident incident,
			boolean isCriticalLookup) {
		LoadBalancedAssignmentBizManagerImpl loadBalancedAssignmentBizManager = new LoadBalancedAssignmentBizManagerImpl();
		return loadBalancedAssignmentBizManager.getAssigneeDetails(shiftViewList, incident, isCriticalLookup);

	}

	public static void getShiftViewAndAssignIncident(Incident incident, List<AssignmentMappingStatus> mappingStatusList,
			List<ShiftView> criticalViewList, List<ShiftView> shiftViewList, ShiftViewComparator shiftViewComparator,
			ShiftView shiftViewBean, boolean criticalLookup) {

		List<ShiftView> assigneeLkupList = null;
		ShiftView shiftView = null;

		try {

			logger.debug("Incident Id in getShiftViewAndAssignIncident " + incident.getNumber() + ", criticalLookup="
					+ criticalLookup);

			if (criticalLookup) {

				assigneeLkupList = criticalViewList;
			} else {

				assigneeLkupList = shiftViewList;
			}

			Collections.sort(assigneeLkupList, shiftViewComparator);

			if (incident.getAssignedGroup().equalsIgnoreCase(REPLACEMENT_ASSIGNMENT_GROUP)) {
				BASDAssignmentGroupReplacementDAOImpl basdAssignmentGroupReplacementDAO = new BASDAssignmentGroupReplacementDAOImpl();
				String newAssignmentGroup = basdAssignmentGroupReplacementDAO
						.getReplacementAssignmentGroup(incident.getApplication(), incident.getAssignedGroup());
				if (!Strings.isNullOrEmpty(newAssignmentGroup)) {
					incident.setAssignedGroup(newAssignmentGroup);
					incident.setBASDAssignmentGroup(true);
				}
			}

			shiftView = getAssigneeDetails(assigneeLkupList, incident, criticalLookup);
			if (shiftView != null) {

				assignIncident(incident, mappingStatusList, shiftView, criticalLookup, criticalViewList, shiftViewList,
						shiftViewComparator);
			} else {
				logger.info("No Shift view detail found");
			}
			/*
			 * else {
			 *
			 * AutoAssignmentBizManagerImpl autoAssignmentBizManager = new
			 * AutoAssignmentBizManagerImpl(); List<Incident> incidentList = new
			 * ArrayList<>(); incidentList.add(incident);
			 * autoAssignmentBizManager.assignTickets(incidentList); }
			 */

		} catch (Exception e) {

			logger.error(
					"Exception in getShiftViewAndAssignIncident method of IncidentAutoAssignmentBizManagerImpl : " + e);
		}
	}

	public static void assignIncident(Incident incident, List<AssignmentMappingStatus> mappingStatusList,
			ShiftView shiftView, boolean criticalLookup, List<ShiftView> criticalViewList,
			List<ShiftView> shiftViewList, ShiftViewComparator shiftViewComparator) {

		logger.debug("Incident in assignIncident " + incident.getNumber() + ",criticalLookup=" + criticalLookup
				+ ", Assignee " + shiftView.getAssignee());
		ServiceNowIntegrator serviceNowIntegrator = new ServiceNowIntegrator();
		Optional<String> optionalResourceName;
		Optional<String> optionalResourceId;

		List<ResourceData> resourceDataList = Configurations.getResourceDetails();
		optionalResourceId = resourceDataList.stream()
				.filter(resourceData -> resourceData.getResourceId().equalsIgnoreCase(shiftView.getAssignee()))
				.map(ResourceData::getResourceId).findFirst();

		logger.debug("Incident in assignIncident " + incident.getNumber() + ",criticalLookup=" + criticalLookup
				+ ", optionalResourceId " + optionalResourceId);

		optionalResourceName = resourceDataList.stream()
				.filter(resourceData -> resourceData.getResourceName().equalsIgnoreCase(shiftView.getAssignee()))
				.map(ResourceData::getResourceId).findFirst();

		logger.debug("Incident in assignIncident " + incident.getNumber() + ",criticalLookup=" + criticalLookup
				+ ", optionalResourceName " + optionalResourceName);

		// changed as part of Sabadell

		/*
		 * try { if (optionalResourceId.isPresent()) { JiraClient jiraClient=new
		 * JiraClient(); statusCode=
		 * jiraClient.updateJiraIssue(incident.getNumber(),optionalResourceId.get());
		 *
		 * if (!incident.isBASDAssignmentGroup()) {
		 *
		 * statusCode = serviceNowIntegrator.assignIncidents(mapConfig.get(
		 * "snow_mulesoft_incident_host"), mapConfig.get("snowUser"),
		 * mapConfig.get("snowPwd"), mapConfig.get("snow_mulesoft_incident_update"),
		 * optionalResourceId.get(), incident.getNumber());
		 *
		 * }else { statusCode =
		 * serviceNowIntegrator.changeAssignmentGroupAndAssignIncident(mapConfig.get(
		 * "snow_mulesoft_incident_host"), mapConfig.get("snowUser"),
		 * mapConfig.get("snowPwd"), mapConfig.get("snow_mulesoft_incident_update"),
		 * optionalResourceId.get(), incident.getNumber(), incident.getAssignedGroup());
		 *
		 * if (statusCode == HttpStatus.SC_OK){ IncidentDAOImpl incidentDAO = new
		 * IncidentDAOImpl(); incidentDAO.insertReplacementLog(incident.getNumber(),
		 * REPLACEMENT_ASSIGNMENT_GROUP,incident.getAssignedGroup()); } } } else {
		 * status = "RESOURCE ID OR NAME ABSENT"; }
		 *
		 * } catch (Exception e) {
		 * logger.error("Exception in assignTickets method of assignIncidents :" +
		 * Arrays.toString(e.getStackTrace())); }
		 *
		 * if (statusCode == SUCCESS_CODE) {
		 *
		 * try { TeamsHelper teamsHelper = new TeamsHelper();
		 * teamsHelper.sendTeamsChannelCommunication(shiftView.getAssignee(), incident);
		 * } catch (Exception e) {
		 * logger.error("Teams channel communication failed for the incident : " +
		 * incident.getNumber()); }
		 *
		 * if (incident.getPriority().equals(P3) || incident.getPriority().equals(P4) ||
		 * incident.getPriority().equals(P5)) { if
		 * (!Strings.isNullOrEmpty(shiftView.getPhoneNumber()) && shiftView.getLevelId()
		 * == 10) { String resourceName = optionalResourceName.orElse(null);
		 * triggerCommunication(shiftView, incident, resourceName); } }
		 *
		 * if (incident.getPriority().equals(P1) || incident.getPriority().equals(P2)) {
		 * if (!Strings.isNullOrEmpty(shiftView.getPhoneNumber()) &&
		 * shiftView.getLevelId() == 1) { String resourceName =
		 * optionalResourceName.orElse(null); triggerCommunication(shiftView, incident,
		 * resourceName); } }
		 *
		 *
		 *
		 * status = SUCCESS;
		 *
		 * if (criticalLookup) {
		 *
		 * incrementIncidentCount(criticalViewList, shiftView, criticalLookup); } else {
		 *
		 * incrementIncidentCount(shiftViewList, shiftView, criticalLookup); } } else {
		 * status = FAILED; }
		 */
		// replaced status to 0
		AssignmentMappingStatus mappingStatus = new AssignmentMappingStatus();
		if (optionalResourceName.isPresent()) {
			logger.debug("Incident in assignIncident " + incident.getNumber() + ",criticalLookup=" + criticalLookup
					+ ", optionalResourceName " + optionalResourceName.isPresent());
			populateAssignmentStatus(incident, mappingStatus, optionalResourceName.get(), "0",
					mapConfig.get("snowTimeZone"));
		} else {
			populateAssignmentStatus(incident, mappingStatus, null, "0", mapConfig.get("snowTimeZone"));
		}
		mappingStatusList.add(mappingStatus);

	}

	/*
	 * private static void assignUserAcceptedIncident(User user, Incident incident,
	 * List<AssignmentMappingStatus> mappingStatusList) throws Exception {
	 * ServiceNowIntegrator serviceNowIntegrator = new ServiceNowIntegrator();
	 * statusCode = serviceNowIntegrator.assignIncidents(mapConfig.get(
	 * "snow_mulesoft_incident_host"), mapConfig.get("snowUser"),
	 * mapConfig.get("snowPwd"), mapConfig.get("snow_mulesoft_incident_update"),
	 * user.getUserId(), incident.getNumber());
	 *
	 * if (statusCode == SUCCESS_CODE) { try { IncidentDAOImpl incidentDAO = new
	 * IncidentDAOImpl(); String formattedIncident = "'" + incident.getNumber() +
	 * "'"; String userId = user.getUserName() != null ? user.getUserName() :
	 * user.getUserId(); incidentDAO.updateMultipleStatus(formattedIncident,
	 * userId); TeamsHelper teamsHelper = new TeamsHelper();
	 * teamsHelper.sendTeamsChannelCommunication(user.getUserId(), incident); }
	 * catch (Exception e) {
	 * logger.error("Teams channel communication failed for the incident : " +
	 * incident.getNumber()); } } AssignmentMappingStatus mappingStatus = new
	 * AssignmentMappingStatus(); populateAssignmentStatus(incident, mappingStatus,
	 * user.getUserId(), SUCCESS, mapConfig.get("snowTimeZone"));
	 * mappingStatusList.add(mappingStatus); }
	 */

	public static void updateCallStatus() {
		autoAssignmentDAO = new AutoAssignmentDAOImpl();
		List<String> sidList = autoAssignmentDAO.getCallSid();
		Map<String, String> commConfig = new HashMap<>();
		CommunicationAPIConfig apiConfig;
		apiConfig = Configurations.getCommunicationAPIConfig();
		if (!sidList.isEmpty()) {
			sidList.forEach(sid -> {
				commConfig.put("check", "true");
				commConfig.put("sid", sid);
				commConfig.put("ACCOUNT_SID", apiConfig.getCallAccountSID());
				commConfig.put("AUTH_TOKEN", apiConfig.getAuthToken());
				try {
					Map<String, String> lmap = MakeCall.CheckCallStatus(commConfig);

					if (lmap != null) {
						status = lmap.get("status");
						autoAssignmentDAO.updateCallStatus(sid, status);
					}
				} catch (URISyntaxException e) {
					e.printStackTrace();
				}

			});
		}
	}

	private static void triggerCommunication(ShiftView shiftView, Incident incident, String resourceName) {
		Map<String, String> commConfig = new HashMap<>();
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

		try {
			logger.info("SMS Alert , Incident: " + incident.getNumber() + " Assignment Group: "
					+ incident.getAssignedGroup() + " AlertId : " + shiftView.getLevelId() + " Call number : "
					+ shiftView.getPhoneNumber());
			alertStatusBean = new CallAlertStatusBean();
			valuesMap = new HashMap<>();
			if (resourceName != null) {
				valuesMap.put("name", resourceName);
			}
			valuesMap.put("severity", "Priority " + incident.getPriority());
			valuesMap.put("IncidentNumber", incident.getNumber());
			valuesMap.put("AssignmentGroup", incident.getAssignedGroup());
			sub = new StrSubstitutor(valuesMap);

			alertStatusBean.setIncidentNo(incident.getNumber());
			alertStatusBean.setAlertId(shiftView.getLevelId());
			alertStatusBean.setCallNumber(shiftView.getPhoneNumber());
			alertStatusBean.setAssignmentGroup(incident.getAssignedGroup());
			alertStatusBean.setCallTime(Utility.getCurrentDatetime(timeZone));
			alertStatusBean.setCommChannel("sms");
			alertStatusBean.setCriteriaDtl(incident.getPriority());
			commConfig.put("text", sub.replace(smsMessage));
			commConfig.put("to_number_SMS", shiftView.getPhoneNumber());
			commMap = SendSMS.SendSMSMsg(commConfig);
			if (commMap != null) {
				alertStatusBean.setCallSID(commMap.get("sid"));
				callAlertDAO.insertSMSCommStatus(alertStatusBean);
			}
		} catch (Exception e) {
			logger.error("Exception in send SMS for method of IncidentAutoAssignment  : " + e);
		}
	}

	private static void populateAssignmentStatus(Incident incident, AssignmentMappingStatus assignmentMappingStatus,
			String assignee, String status, String timeZone) {

		String currentTime;

		try {
			assignmentMappingStatus.setIncidentNumber(incident.getNumber());
			assignmentMappingStatus.setAssignmentGroup(incident.getAssignedGroup());
			assignmentMappingStatus.setAssignee(assignee);
			assignmentMappingStatus.setAssignmentStatus(status);
			assignmentMappingStatus.setPriority(incident.getPriority());

			currentTime = Utility.getCurrentDatetime(timeZone);

			assignmentMappingStatus.setCreatedTime(currentTime);
			assignmentMappingStatus.setLastUpdatedTime(currentTime);
			logger.debug("Incident in populateAssignmentStatus = " + incident.getNumber() + ", assignee=" + assignee);
		} catch (Exception e) {

			logger.error("Exception in populateAssignmentStatus method of AutoTicketAssignmentService : "
					+ e.getStackTrace()[2].getLineNumber());
		}

	}

	public static void incrementIncidentCount(List<ShiftView> assigneeLkupList, ShiftView shiftViewBean,
			boolean criticalLookup) {

		ShiftView shiftView = null;

		String assignee = "";
		int index = 0, iter = 0, listSize = 0;
		try {

			Collections.sort(assigneeLkupList);
			index = Collections.binarySearch(assigneeLkupList, shiftViewBean);
			listSize = assigneeLkupList.size();

			if (index >= 0) {

				iter = index;
				shiftView = assigneeLkupList.get(index);

				if (shiftView != null) {

					assignee = shiftView.getAssignee();
				}

				while (assignee != null && assignee.equalsIgnoreCase(shiftViewBean.getAssignee()) && iter < listSize) {

					if (criticalLookup) {

						assigneeLkupList.get(iter).setCriticalTicketCount(shiftViewBean.getCriticalTicketCount() + 1);
					} else {

						assigneeLkupList.get(iter).setNormalTicketCount(shiftViewBean.getNormalTicketCount() + 1);
					}

					iter++;

					if (iter < listSize) {

						shiftView = assigneeLkupList.get(iter);

						if (shiftView != null) {

							assignee = shiftView.getAssignee();
						}
					}
				}
			}

		} catch (Exception e) {

			logger.error("Exception in incrementIncidentCount method of IncidentAutoAssignmentBizManagerImpl : " + e);
		}
	}

	public static List<AssignmentMappingStatus> updateAutoAssigmentAndSendSMS(String lastSnowQueryRunTime) {

		try {

			autoAssignmentDAO = new AutoAssignmentDAOImpl();
			Map<String, List<ShiftView>> shiftViewMap = autoAssignmentDAO.getShiftView();

			if (shiftViewMap.containsKey(SHIFT_LIST)) {
				shiftViewList = shiftViewMap.get(SHIFT_LIST);
			}
			if (shiftViewMap.containsKey(CRITICAL_LIST)) {
				criticalViewList = shiftViewMap.get(CRITICAL_LIST);
			}
			mappingStatusList = new ArrayList<>();
			ShiftViewComparator shiftViewComparator = new ShiftViewComparator();
			ShiftView shiftView = new ShiftView();

			List<Incident> unAssignedIncidents = autoAssignmentDAO.getAllUnAutoAssignedIncidents();
			logger.debug("unAutoAssignedIncidents Size in updateAutoAssigmentAndSendSMS " + unAssignedIncidents.size());
			if (unAssignedIncidents != null && unAssignedIncidents.size() > 0) {

				logger.debug("unAutoAssignedIncidents Size in updateAutoAssigmentAndSendSMS " + unAssignedIncidents.size());

				if (!unAssignedIncidents.isEmpty()) {
					unAssignedIncidents.forEach(incident -> {
						getShiftViewAndAssignIncident(incident, mappingStatusList, criticalViewList, shiftViewList,
								shiftViewComparator, shiftView, true);
					});
				}

			}

			mappingStatusList.forEach(assignmentMappingStatus -> {
				logger.debug("In updateAutoAssigmentAndSendSMS");
				logger.debug(assignmentMappingStatus.getIncidentNumber() + "=" + assignmentMappingStatus.getAssignee());
			});

		} catch (Exception e) {
			logger.error("Exception in updateAutoAssigmentAndSendSMS method of IncidentAutoAssignment :"
					+ Arrays.toString(e.getStackTrace()));
		}
		return mappingStatusList;
	}

//	samiksha update call status for comment updating
	public static void updateCallStatusForCommentsAlerting() {
		autoAssignmentDAO = new AutoAssignmentDAOImpl();
		List<String> sidList = autoAssignmentDAO.getCallSidForComments();
		Map<String, String> commConfig = new HashMap<>();
		CommunicationAPIConfig apiConfig;
		apiConfig = Configurations.getCommunicationAPIConfig();
		if (!sidList.isEmpty()) {
			sidList.forEach(sid -> {
				commConfig.put("check", "true");
				commConfig.put("sid", sid);
				commConfig.put("ACCOUNT_SID", apiConfig.getCallAccountSID());
				commConfig.put("AUTH_TOKEN", apiConfig.getAuthToken());
				try {
					Map<String, String> lmap = MakeCall.CheckCallStatus(commConfig);

					if (lmap != null) {
						status = lmap.get("status");
						autoAssignmentDAO.updateCallStatusForCommentsUpdate(sid, status);
					}
				} catch (URISyntaxException e) {
					e.printStackTrace();
				}

			});
		}
	}
}
