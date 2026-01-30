package com.Alert.Scheduler;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Serializable;
import java.net.HttpURLConnection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.text.StrSubstitutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.google.common.base.Strings;
import com.google.common.io.Files;
import com.myalert.DAOImpl.AssignmentGroupDAOImpl;
import com.myalert.DAOImpl.AutoAssignmentDAOImpl;
import com.myalert.DAOImpl.CallAlertDAOImpl;
import com.myalert.DAOImpl.FailOverDAOImpl;
import com.myalert.DAOImpl.IncidentDAOImpl;
import com.myalert.DAOImpl.TeamsChannelStatusDAOImpl;
import com.myalert.biz.ApplicationClassifierBizManagerImpl;
import com.myalert.biz.AssignmentGrpAutoAssignBizManagerImpl;
import com.myalert.biz.AutoAssignmentBizManagerImpl;
import com.myalert.biz.CallAlertManagerBizImpl;
import com.myalert.biz.IncidentBizManagerImpl;
import com.myalert.biz.YMAdapterImpl;
import com.myalert.model.CallStatus;
import com.myalert.model.CommStatusBean;
import com.myalert.model.CommunicationAPIConfig;
import com.myalert.model.FailOverFunction;
import com.myalert.model.HeighPriorityAlertMember;
import com.myalert.model.Incident;
import com.myalert.model.IncidentLog;
import com.myalert.model.TeamsChannelMessageStatus;
import com.myalert.model.UserComments;
import com.myalert.utils.Configurations;
import com.myalert.utils.DBUtil;
import com.myalert.utils.MakeCall;
import com.myalert.utils.SendSMS;
import com.myalert.utils.ServiceNow;
import com.myalert.utils.TeamsIntegrator;
import com.myalert.utils.Utility;

@Component
public class ReadSplunkBean implements Serializable {

	private static final long serialVersionUID = -518916505963203749L;
	private final static String threexclamation = "!!!";
	private final static String RESOLVED = "Resolved", CLOSED = "Closed", COMPLETED = "completed", YES = "Y";
	private final static String INITIAL_COMMUNICATION = "IC";

	private final static Logger logger = LoggerFactory.getLogger(ReadSplunkBean.class);

	@Autowired
	private static AutoAssignmentBizManagerImpl autoAssignmentBizManagerImpl;
	@Autowired
	private static IncidentDAOImpl incidentDAO;
	@Autowired
	private static CallAlertDAOImpl callAlertDAO;

	private static AssignmentGroupDAOImpl assignmentGroupDAO;
	private static TeamsIntegrator teamsIntegrator;
	private static TeamsChannelStatusDAOImpl teamsChannelStatusDAO;

	@Autowired
	public ReadSplunkBean(AssignmentGroupDAOImpl assignmentGroupDAO, TeamsIntegrator teamsIntegrator,
			TeamsChannelStatusDAOImpl teamsChannelStatusDAO) {

		ReadSplunkBean.assignmentGroupDAO = assignmentGroupDAO;
		ReadSplunkBean.teamsIntegrator = teamsIntegrator;
		ReadSplunkBean.teamsChannelStatusDAO = teamsChannelStatusDAO;
	}

	public static void getEmailData(String snowFilterQuery, List<FailOverFunction> failOverFunctionList) {

		IncidentTypeService incidentService = IncidentFactory.getIncidentTypeInstance();
		IncidentBizManagerImpl incidentBizManagerImpl = new IncidentBizManagerImpl();
		AutoAssignmentBizManagerImpl autoAssignmentBizManagerImpl = new AutoAssignmentBizManagerImpl();
		AssignmentGrpAutoAssignBizManagerImpl assignmentGrpAutoAssignBizManagerImpl = new AssignmentGrpAutoAssignBizManagerImpl();
		ApplicationClassifierBizManagerImpl applicationClassifierBizManagerImpl = new ApplicationClassifierBizManagerImpl();
		CallAlertManagerBizImpl callManagerImpl = new CallAlertManagerBizImpl();

		CommStatusBean stat = null;

		InputStream inStream = null;
		List<CommStatusBean> list = null;
		Map<String, String> fileMap = new HashMap<>(), outputMap = null, commInputMap = null,
				mapConfig = null, inputMap = null;

		Map<String, List<Incident>> incGroupMap = null;
		List<Incident> incGroupList = null;

		StrSubstitutor sub = null;
		BufferedReader br = null;

		Scanner scan = null;
		// Incident incidentBean = null;

		StringBuffer incidentBuffer = null;

		String snowHost = "", snowUsr = "", snowPwd = "", snowGetUrl = "", timeZone = "", priority = "",
				code_group = "", incidentNo = "", mkey = "", incidentsStr = "", currentTime = "", autoAssignment = "",
				assignmentGrpMLPrediction = "", assigneeMLPrediction = "", comment_count = "", comment_updated_on = "";

		boolean commTriggered = false, isReAssigned = false;

		List<Incident> newIncidents = null;

		try {
			mapConfig = new HashMap<>();
			inputMap = new HashMap<>();
			incGroupMap = new HashMap<>();
			mapConfig = Configurations.GetConfig();

			/* ServiceNow Integration changes start */
			snowHost = mapConfig.get("snowHost");
			snowUsr = mapConfig.get("snowUser");
			snowPwd = mapConfig.get("snowPwd");
			snowGetUrl = mapConfig.get("snowUrlGet");
			timeZone = mapConfig.get("snowTimeZone");
			autoAssignment = mapConfig.get("autoAssignment");
			assignmentGrpMLPrediction = mapConfig.get("assignmentGrpMLPrediction");
			assigneeMLPrediction = mapConfig.get("assigneeMLPrediction");

			String lastSnowQueryTime = ServiceNow.getSnowLastQueryRuntime();
			/*
			 * List<Incident> incidents = incidentService.getIncidents(snowFilterQuery);
			 * logger.info("incidents "+incidents.size()); incidentBuffer = new
			 * StringBuffer();
			 *
			 * if(timeZone!=null){
			 *
			 * currentTime = Utility.getCurrentDatetime(timeZone); }else{
			 *
			 * currentTime = Utility.getCurrentDatetime(); }
			 *
			 * for(Incident incident : incidents){
			 *
			 * incidentNo=incident.getNumber(); priority=incident.getPriority(); code_group
			 * = incident.getAssignedGroup(); // samiksha: get 2 values to add in
			 * incidentlog table comment_count = incident.getCommentCount();
			 * comment_updated_on = incident.getmaxUpdatedDate();
			 *
			 *
			 * mkey = null;
			 *
			 * incident.setShort_description(incident.getShort_description().replaceAll("'",
			 * "''")); incident.setShort_description(incident.getShort_description().
			 * replaceAll("\\\\", " ")); incident.setPriority(priority.trim());
			 * incident.setLogged_at(currentTime); if
			 * (!Strings.isNullOrEmpty(incident.getAssigned_to())) {
			 * incident.setRespondedAt(currentTime); }
			 *
			 * if (priority != null && code_group != null &&
			 * !incident.getIncident_state().equalsIgnoreCase(RESOLVED) &&
			 * !incident.getIncident_state().equalsIgnoreCase(CLOSED)) {
			 *
			 * mkey = code_group + "" + threexclamation + "" + priority;
			 *
			 * if(incGroupMap.containsKey(mkey)){
			 *
			 * incGroupMap.get(mkey).add(incident); }else{
			 *
			 * incGroupList = new ArrayList<Incident>(); incGroupList.add(incident);
			 * incGroupMap.put(mkey, incGroupList); } }
			 *
			 * incidentBuffer.append("'"+incident.getNumber()+"',"); }
			 *
			 * Incident Insertion/Updation Starts if(incidentBuffer.length() > 0){
			 * incidentsStr = incidentBuffer.toString(); newIncidents =
			 * incidentBizManagerImpl.processIncidentData(incidents,
			 * incidentsStr.substring(0,incidentsStr.lastIndexOf(",")),timeZone);
			 *
			 * }
			 *
			 * Optional<String> enabledForTeamsCommunication =
			 * FailOverDAOImpl.getEnabledStatus("teams_channel_communication",
			 * failOverFunctionList); if (enabledForTeamsCommunication.isPresent() &&
			 * enabledForTeamsCommunication.get().equalsIgnoreCase("Y")) { if (newIncidents
			 * != null) { processTeamsChannelCommunication(newIncidents); } }
			 *
			 *
			 * Optional<String> enabledForAssignmentGroupPrediction =
			 * FailOverDAOImpl.getEnabledStatus("assignment_group_prediction",
			 * failOverFunctionList); if (enabledForAssignmentGroupPrediction.isPresent() &&
			 * enabledForAssignmentGroupPrediction.get().equalsIgnoreCase(YES) &&
			 * newIncidents !=null) {
			 *
			 * Optional<String> enabledForAssignmentGroupServiceUpdatePrediction =
			 * FailOverDAOImpl.getEnabledStatus(
			 * "assignment_group_prediction_service_now_update", failOverFunctionList);
			 * String serviceNowUpdateFlag = "N"; if
			 * (enabledForAssignmentGroupServiceUpdatePrediction.isPresent()){
			 * serviceNowUpdateFlag =
			 * enabledForAssignmentGroupServiceUpdatePrediction.get(); }
			 * assignmentGrpAutoAssignBizManagerImpl.autoAssignAssignmentGrp(
			 * serviceNowUpdateFlag,newIncidents); }
			 *
			 */
			if (StringUtils.equalsIgnoreCase(assigneeMLPrediction, YES)) {

				applicationClassifierBizManagerImpl.classifyApplication();
			}

			/*
			 * Optional<String> enabledForAutoAssignment =
			 * FailOverDAOImpl.getEnabledStatus("Incident AutoAssignment",
			 * failOverFunctionList); if (enabledForAutoAssignment.isPresent() &&
			 * enabledForAutoAssignment.get().equalsIgnoreCase("Y")) {
			 * IncidentAutoAssignmentBizManagerImpl.assignIncidentAndSendSMS(
			 * lastSnowQueryTime); }
			 */
			Optional<String> enabledForGchatCommunication = FailOverDAOImpl.getEnabledStatus("google_chat_acceptance",
					failOverFunctionList);
			if (enabledForGchatCommunication.isPresent() && enabledForGchatCommunication.get().equalsIgnoreCase("Y")) {
				AutoAssignmentDAOImpl autoAssignmentDAO = new AutoAssignmentDAOImpl();
				List<Incident> highPriorityUnAssignedIncidents = autoAssignmentDAO.getHighPriorityUnAssignedIncidents();
				if (highPriorityUnAssignedIncidents != null) {
					List<Incident> incidentList = highPriorityUnAssignedIncidents.stream()
							.filter(x -> x.getPriority().equals("1") || x.getPriority().equals("2"))
							.collect(Collectors.toList());
					if (incidentList.size() > 0) {
						YMAdapterImpl ymAdapter = new YMAdapterImpl();
						ymAdapter.processIncidentNotification(incidentList);
					}
				}
			}
			/* Incident Auto-Assignment Ends */

			/* Call Multiple Numbers configured in Call_alert_config table start */
			Optional<String> enabled = FailOverDAOImpl.getEnabledStatus("Primary Communication", failOverFunctionList);
			if (enabled.isPresent() && enabled.get().equalsIgnoreCase("Y")) {
				callManagerImpl.handleMultiCallNumbers();
			}
			/* Call Multiple Numbers configured in Call_alert_config table end */

			/* check comments update time lines ends */

			//Collections.sort(incidents);
			/* myAlert Primary Call/SMS */
			/*for (Map.Entry<String, List<Incident>> entry : incGroupMap.entrySet()) {

				scan = new Scanner(entry.getKey());
				scan.useDelimiter(threexclamation);
				while (scan.hasNext()) {
					inputMap.put("code_group", scan.next());
					inputMap.put("priority", scan.next());
				}
				scan.close();

				incGroupList = entry.getValue();

				inputMap.put("count", String.valueOf(incGroupList.size()));

				logger.debug("Code Group = " + inputMap.get("code_group"));
				logger.debug("Priority = " + inputMap.get("priority"));
				logger.debug("Count = " + inputMap.get("count"));

				commTriggered = false;

				for (Incident incidentBean : incGroupList) {

					inputMap.put("incident", incidentBean.getNumber());
					inputMap.put("created_at", incidentBean.getOpened_at());
					inputMap.put("status", incidentBean.getIncident_state());
					inputMap.put("short_desc", incidentBean.getShort_description());

					logger.debug("Incident = " + inputMap.get("incident"));
					logger.debug("Opened_at = " + inputMap.get("created_at"));
					logger.debug("IncidentStatus = " + inputMap.get("status"));

					if (fileMap != null && fileMap.containsKey(entry.getKey())) {

						inputMap.put("fileName", fileMap.get(entry.getKey()));
					}

					inputMap.put("timeZone", timeZone);

					if (!commTriggered) {

						isReAssigned = incidentBizManagerImpl.checkForReAssignment(incidents, incidentBean);

						 Call Multiple Numbers configured in Call_alert_config table start
						// callManagerImpl.handleMultiCallNumbers(inputMap,incidents,isReAssigned);
						 Call Multiple Numbers configured in Call_alert_config table end

						stat = new CommStatusBean();
						stat.setIncidentNo(incidentBean.getNumber());
						stat.setCriteriaDtl(incidentBean.getPriority());
						stat.setAssignmentGroup(incidentBean.getAssignedGroup());

						if (!isReAssigned) {

							list = selectCommData(stat);
						}

						if (!"".equals(inputMap.get("incident")) && (list == null || list.size() == 0)) {

							commInputMap = new HashMap<String, String>();
							commInputMap.put("source", "EMAIL");
							commInputMap.put("priority", inputMap.get("priority").toString());
							commInputMap.put("assignment_group", inputMap.get("code_group").toUpperCase());
							Map<String, String> valuesMap = new HashMap<String, String>();
							valuesMap.put("serverity", commInputMap.get("priority"));
							// valuesMap.put("level", outputMap.get("serverityLevel"));
							valuesMap.put("IncidentNumber", inputMap.get("incident"));
							sub = new StrSubstitutor(valuesMap);

							outputMap = Configurations.getConfigFromDB("call", commInputMap);

							if (outputMap.size() > 0) {

								outputMap.put("INC", inputMap.get("incident").toString());
								outputMap.put("priority", inputMap.get("priority").toString());
								outputMap.put("to_number", outputMap.get("primary_number"));

								String callMsg = mapConfig.get("callMsg");
								if (inputMap.get("count") != null && Integer.parseInt(inputMap.get("count")) > 1) {
									outputMap.put("callmsg",
											"This is an auto generated call. Multiple emails  are received and assigned to "
													+ outputMap.get("assigngrp"));
								} else {
									outputMap.put("callmsg", sub.replace(callMsg));
								}
								if ("true".equals(outputMap.get("callstatus"))) {
									Map<String, String> callMap = MakeCall.Makecall(outputMap);
									if (callMap.get("sid") != null) {

										stat.setIncidentNo(inputMap.get("incident").toString());
										stat.setAssignmentGroup(outputMap.get("assigngrp"));
										stat.setCommNumber(outputMap.get("to_number"));
										stat.setCallSID(callMap.get("sid"));
										stat.setCommChannel("Call");
										stat.setNumberLevel("P");
										stat.setSourceDtls("EMAIL");
										stat.setTicketCount(inputMap.get("count"));
										stat.setLevelStatus("true");
										stat.setCriteriaDtl(outputMap.get("criteria"));
										stat.setCommTime(Utility.getCurrentDatetime(timeZone));
										insertCommData(stat);
										insertCallData(stat);

									}
								}
							}

							outputMap = Configurations.getConfigFromDB("sms", commInputMap);

							if (outputMap.size() > 0) {

								outputMap.put("to_number_SMS", outputMap.get("primary_number_SMS"));
								if ("true".equals(outputMap.get("smsstatus"))) {
									if (inputMap.get("count") != null && Integer.parseInt(inputMap.get("count")) > 1) {
										outputMap.put("text",
												"This is a system generated Message. Multiple emails are received and assigned to "
														+ outputMap.get("assigngrpSMS"));
									} else {
										outputMap.put("text", sub.replace(mapConfig.get("callMsg")));
									}
									System.out.println("SendPrimaryMsg->Datetime - " + new Date());
									Map<String, String> smsMap = SendSMS.SendSMSMsg(outputMap);
									if (smsMap != null && smsMap.containsKey("sid")) {
										stat.setIncidentNo(inputMap.get("incident").toString());
										stat.setAssignmentGroup(outputMap.get("assigngrpSMS"));
										stat.setCommChannel("SMS");
										stat.setCommNumber(null);
										stat.setSmsNumber(outputMap.get("to_number_SMS").toString());
										stat.setCallSID(smsMap.get("sid"));
										stat.setSmsStatus("true");
										stat.setCallProcessStatus("false");
										stat.setNumberLevel("P");
										stat.setSourceDtls("EMAIL");
										stat.setTicketCount(inputMap.get("count"));
										stat.setLevelStatus("true");
										stat.setCriteriaDtl(outputMap.get("criteria"));
										stat.setCommTime(Utility.getCurrentDatetime(timeZone));

										insertCommData(stat);
										insertSMSData(stat);

									}
								}
							}

							commTriggered = true;
						}
					}
				}}*/

	}catch(

	Exception e)
	{
		logger.error("Exception in getEmailData : " + e);
		System.out.println("Exception in getEmailData : " + e);
	}finally
	{

		try {

			if (inStream != null) {

				inStream.close();
			}

			if (br != null) {

				br.close();
			}

		} catch (IOException ioe) {

			logger.error("Exception while closing the inputstream : " + ioe);
		}

	}
	}

	public static void getCallData() {
		try {
			Map<String, String> mapConfig = new HashMap<>();
			mapConfig = Configurations.GetConfig();
			System.out.println("getCallData->Datetime - " + new Date());

			List<IncidentLog> list = fetchCallData();
			for (IncidentLog log : list) {

				CommStatusBean stat = new CommStatusBean();
				stat.setIncidentNo(log.getIncidentNo());
				System.out.println("log.getIncidentNo()" + log.getIncidentNo());

				List<CommStatusBean> list1 = selectCommData(stat);

				Map<String, String> outputMap = new HashMap<>();
				Map<String, String> inputMap = new HashMap<>();
				outputMap.put("source", "EMAIL");
				outputMap.put("priority", log.getIncPriority());
				outputMap.put("assignment_group", log.getAssignGrp());
				inputMap.put("source", "EMAIL");
				inputMap.put("priority", log.getIncPriority());
				inputMap.put("incident", log.getIncidentNo());

				outputMap = Configurations.getConfigFromDB("call", outputMap);

				Map<String, String> valuesMap = new HashMap<>();
				valuesMap.put("serverity", log.getIncPriority());
				valuesMap.put("IncidentNo", log.getIncidentNo());
				StrSubstitutor sub = new StrSubstitutor(valuesMap);
				String callMsg = "Hello! There is a ${serverity}  Incident ${IncidentNo} which is still in New state for more than 1 hour. Please start working on this and update the progress. Thank you for attending the call.";

				if (INCIDENT.AWAITINGFORUSER.getStatus().equalsIgnoreCase(log.getIncidentStatus())) {
					callMsg = "Hello! There is a ${serverity}  Incident ${IncidentNo} which is waiting for your inputs. Please provide a response to close the incident. Thank you for attending the call.";
				}

				outputMap.put("to_number", outputMap.get("primary_number"));
				outputMap.put("callmsg", sub.replace(callMsg));
				System.out.println("callmsg" + callMsg);
				if ("true".equals(outputMap.get("callstatus"))) {
					System.out.println("outputMap.put(incident" + outputMap.get("incident"));
					Map<String, String> callMap = MakeCall.Makecall(outputMap);
					if (list1.size() > 0) {
						stat = list1.get(0);
						if (callMap.get("sid") != null) {

							stat.setCallSID(callMap.get("sid"));
							// stat.setCallSID("");
							stat.setCommChannel("Call");
							stat.setCommNumber(outputMap.get("to_number"));
							stat.setAssignmentGroup(log.getAssignGrp());
							stat.setCriteriaDtl(log.getIncPriority());
							stat.setNumberLevel("P");
							stat.setSourceDtls("EMAIL");
							stat.setLevelStatus("true");
							stat.setCallProcessStatus("false");
							insertIncidentLog(inputMap);
							UpdateCommData(stat);
							updateCallData(stat);
						}
					}

				}
				if ("true".equals(outputMap.get("smsstatus"))) {
					if (stat.getTicketCount() != null && Integer.parseInt(stat.getTicketCount()) > 1) {
						outputMap.put("text", sub.replace(mapConfig.get("callMsg")));
					} else {
						outputMap.put("text", sub.replace(mapConfig.get("callMsg")));
					}
					System.out.println("SendPrimaryMsg->Datetime - " + new Date());
					Map<String, String> smsMap = SendSMS.SendSMSMsg(outputMap);
					if (smsMap.get("sid") != null) {
						stat.setCommChannel("SMS");
						stat.setCommNumber(null);
						stat.setSmsNumber(outputMap.get("to_number_SMS").toString());
						stat.setAssignmentGroup(log.getAssignGrp());
						stat.setCallSID(smsMap.get("sid"));
						stat.setSmsStatus("true");
						stat.setCallProcessStatus("false");
						stat.setNumberLevel("P");
						stat.setSourceDtls("EMAIL");
						stat.setLevelStatus("true");
					}
				}
			}

		} catch (Exception e) {
			logger.error("Exception in getCallData method of ReadSplunkBean : " + e);
		}
	}

	public static void getInprogessIncidents() {
		try {
			Map<String, String> mapConfig = new HashMap<>();
			mapConfig = Configurations.GetConfig();
			List<UserComments> incidentList = fetchInprogressIncidents();

			for (UserComments userComment : incidentList) {

				CommStatusBean stat = new CommStatusBean();
				stat.setIncidentNo(userComment.getIncidentNo());

				List<CommStatusBean> list1 = selectCommData(stat);
				Map<String, String> outputMap = new HashMap<>();
				Map<String, String> inputMap = new HashMap<>();
				outputMap.put("source", "EMAIL");
				outputMap.put("priority", userComment.getPriority());
				outputMap.put("assignment_group", userComment.getAssign_group());
				inputMap.put("source", "EMAIL");
				inputMap.put("priority", userComment.getPriority());
				inputMap.put("incident", userComment.getIncidentNo());
				outputMap = Configurations.getConfigFromDB("call", outputMap);
				String callMsg = "Hello! There is not much  progress  on  the priority ${serverity}  Incident ${IncidentNo} about last 8 hours. "
						+ "Please update the progress details and resolve the issue as early . Thank you for attending the call.";

				Map<String, String> valuesMap = new HashMap<>();
				valuesMap.put("serverity", userComment.getPriority());
				valuesMap.put("IncidentNo", userComment.getIncidentNo());
				StrSubstitutor sub = new StrSubstitutor(valuesMap);
				System.out.println("callmsg" + sub.replace(callMsg));
				outputMap.put("to_number", outputMap.get("primary_number"));
				outputMap.put("callmsg", sub.replace(callMsg));
				if ("true".equals(outputMap.get("callstatus"))) {

					Map<String, String> callMap = MakeCall.Makecall(outputMap);
					if (list1.size() > 0) {
						if (callMap.get("sid") != null) {
							stat = list1.get(0);
							stat.setCommNumber(outputMap.get("to_number"));
							stat.setAssignmentGroup(userComment.getAssign_group());
							stat.setCriteriaDtl(userComment.getPriority());

							stat.setCallSID(callMap.get("sid"));
							stat.setCommChannel("Call");
							stat.setNumberLevel("P");
							stat.setSourceDtls("EMAIL");
							stat.setLevelStatus("true");
							stat.setCallProcessStatus("false");
							insertIncidentLog(inputMap);
							UpdateCommData(stat);
							updateCallData(stat);
						}
					}

				}
				if ("true".equals(outputMap.get("smsstatus"))) {
					if (stat.getTicketCount() != null && Integer.parseInt(stat.getTicketCount()) > 1) {
						outputMap.put("text", sub.replace(mapConfig.get("callMsg")));
					} else {
						outputMap.put("text", sub.replace(mapConfig.get("callMsg")));
					}
					System.out.println("SendPrimaryMsg->Datetime - " + new Date());
					Map<String, String> smsMap = SendSMS.SendSMSMsg(outputMap);
					if (smsMap.get("sid") != null) {
						stat.setCommChannel("SMS");
						stat.setCommNumber(null);
						stat.setSmsNumber(outputMap.get("to_number_SMS").toString());
						stat.setCallSID(smsMap.get("sid"));
						stat.setSmsStatus("true");
						stat.setCallProcessStatus("false");
						stat.setNumberLevel("P");
						stat.setSourceDtls("EMAIL");
						stat.setLevelStatus("true");
					}
				}
			}

		} catch (Exception e) {
			logger.error("Exception in getInprogessIncidents method of ReadSplunkBean : " + e);
		}
	}

	public static void getSystemAlertMessages() {

		Map<String, String> mapConfig = new HashMap<>();
		String timeZone = null;
		try {

			mapConfig = Configurations.GetConfig();
			timeZone = mapConfig.get("snowTimeZone");

			String eventfolder = MessageFormat.format(mapConfig.get("emailfolder"),
					System.getProperty("user.home"));
			String archiveFolder = MessageFormat.format(mapConfig.get("archivefolder"),
					System.getProperty("user.home"));
			final File source_folder = new File("eventfolder");
			final File dest_folder = new File("archivefolder");
			System.out.println("getEmailData->Datetime - " + new Date());
			File[] files = source_folder.listFiles();
			InputStream inStream = null;
			HashMap<String, String> incmap = new HashMap<>();
			Map<String, String> inputMap = new HashMap<>();
			if (source_folder.exists()) {
				if (files.length > 0) {
					for (final File fileEntry : files) {
						File afile = new File(fileEntry.getPath());
						File bfile = new File(dest_folder + "\\" + mapConfig.get("archivedfile") + fileEntry.getName());
						inStream = new FileInputStream(afile);
						Reader r = null;
						BufferedReader br = null;
						r = new InputStreamReader(inStream, "UTF-8");
						br = new BufferedReader(r);
						String fileLine = null;
						StringBuilder sb = new StringBuilder();

						while ((fileLine = br.readLine()) != null) {
							sb.append(fileLine);
						}
						String mkey = null;
						mkey = "INC-" + System.currentTimeMillis() + "";
						inputMap.put("incident", mkey);
						inputMap.put("callmsg", sb.toString());
						br.close();
						if (dest_folder.exists()) {
							Files.copy(afile, bfile);
						}
						inStream.close();
						afile.delete();
					}
					System.out.println("Incident = " + inputMap.get("incident"));
					CommStatusBean stat = new CommStatusBean();
					stat.setIncidentNo(inputMap.get("incident"));
					List<CommStatusBean> list = selectCommData(stat);

					Map<String, String> outputMap = new HashMap<>();
					outputMap.put("source", "SYSTEM ALERT");
					outputMap.put("priority", "PRIO 1 Very High");
					outputMap.put("assignment_group", "PD2-APP IWPP");
					outputMap = Configurations.getConfigFromDB("call", outputMap);
					outputMap.put("INC", inputMap.get("incident").toString());
					outputMap.put("to_number", outputMap.get("primary_number"));

					// } else {
					outputMap.put("callmsg", "This is an auto generated call. " + inputMap.get("primarycallmsg"));
					// }
					System.out.println("call msg" + outputMap.get("primarycallmsg"));
					if ("true".equals(outputMap.get("callstatus"))) {
						Map<String, String> callMap = MakeCall.Makecall(outputMap);
						if (callMap.get("sid") != null) {
							stat.setIncidentNo(inputMap.get("incident").toString());
							stat.setAssignmentGroup(outputMap.get("assigngrp"));
							stat.setCommNumber(outputMap.get("to_number"));
							stat.setCallSID(callMap.get("sid"));
							stat.setCommChannel("Call");
							stat.setNumberLevel("P");
							stat.setSourceDtls("SYSTEM ALERT");
							stat.setTicketCount("1");
							stat.setLevelStatus("true");
							stat.setCriteriaDtl(outputMap.get("criteria"));
							stat.setCommTime(Utility.getCurrentDatetime(timeZone));

							insertCommData(stat);
							insertCallData(stat);
						}
					}

					outputMap.put("source", "SYSTEM ALERT");
					outputMap.put("priority", "PRIO 1 Very High");
					outputMap.put("assignment_group", "PD2-APP IWPP");
					outputMap = Configurations.getConfigFromDB("sms", outputMap);
					outputMap.put("to_number_SMS", outputMap.get("primary_number_SMS"));
					if ("true".equals(outputMap.get("smsstatus"))) {

						outputMap.put("text", "This is a system generated Message." + inputMap.get("primarycallmsg"));

						System.out.println("SendPrimaryMsg->Datetime - " + new Date());
						Map<String, String> smsMap = SendSMS.SendSMSMsg(outputMap);
						if (smsMap.get("sid") != null) {
							stat.setIncidentNo(inputMap.get("incident").toString());
							stat.setAssignmentGroup(outputMap.get("assigngrpSMS"));
							stat.setCommChannel("SMS");
							stat.setCommNumber(null);
							stat.setSmsNumber(outputMap.get("to_number_SMS").toString());
							stat.setCallSID(smsMap.get("sid"));
							stat.setSmsStatus("true");
							stat.setCallProcessStatus("false");
							stat.setNumberLevel("P");
							stat.setSourceDtls("SYSTEM ALERT");
							stat.setTicketCount("1");
							stat.setLevelStatus("true");
							stat.setCriteriaDtl(outputMap.get("criteria"));
							stat.setCommTime(Utility.getCurrentDatetime(timeZone));

							insertCommData(stat);
							insertSMSData(stat);
						}
					}
				}
			}
		} catch (Exception e) {
			logger.error("Exception in getSystemAlertMessages method of ReadSplunkBean : " + e);
		}
	}

	public static List<CommStatusBean> selectCommData(CommStatusBean comm) {

		List<CommStatusBean> statList = null;

		ResultSet rss = null;
		DBUtil dbUtil = null;
		try {

			statList = new ArrayList<>();
			StringBuffer qrys = new StringBuffer();
			qrys.append("select * from comm_status_dtls where incident_id='" + comm.getIncidentNo() + "'");
			qrys.append(" AND ASSGN_GRP_DTL='" + comm.getAssignmentGroup() + "' AND CRITERIA_DTL='"
					+ comm.getCriteriaDtl() + "'");

			dbUtil = new DBUtil();
			rss = dbUtil.executePreparedStatment(qrys.toString());
			while (rss.next()) {
				CommStatusBean stat = new CommStatusBean();
				stat.setIncidentNo(rss.getString(1));
				stat.setAssignmentGroup(rss.getString(2).toUpperCase());
				stat.setCommNumber(rss.getString(3));
				stat.setCallSID(rss.getString(4));
				stat.setCallStatus(rss.getString(5));
				stat.setCallProcessStatus(rss.getString(6));
				stat.setSmsNumber(rss.getString(7));
				stat.setSmsStatus(rss.getString(8));
				stat.setCommChannel(rss.getString(9));
				stat.setNumberLevel(rss.getString(10));
				stat.setTicketCount(rss.getString(11));
				statList.add(stat);
			}

		} catch (SQLException ex) {
			logger.error("SQL Exception in selectCommData method of ReadSplunkBean : " + ex);
		} catch (Exception e) {
			logger.error("Exception in selectCommData method of ReadSplunkBean : " + e);
		} finally {
			dbUtil.closeConnection(rss);
		}
		return statList;

	}

	public static List<IncidentLog> fetchCallData() {

		ResultSet rss = null;
		DBUtil dbUtil = null;

		List<IncidentLog> statList = null;
		try {
			statList = new ArrayList<>();
			Map<String, String> map = Configurations.GetConfig();

			dbUtil = new DBUtil();
			String qrys = "select * from incidentlog where ((incident_status = '" + INCIDENT.New.getStatus() + "'";
			if (!map.get("newstatusthreshold").isEmpty()) {
				qrys += " AND updated_at <= datetime(CURRENT_TIMESTAMP,'localtime','-" + map.get("newstatusthreshold")
						+ " minutes'" + ")) OR (incident_status='" + INCIDENT.AWAITINGFORUSER.getStatus()
						+ "' AND updated_at <= strftime('%Y-%m-%d %H:%M:%S',datetime(CURRENT_TIMESTAMP,'localtime'),'-"
						+ map.get("newstatusthreshold") + " minutes'" + ")))";
			} else {

				qrys += " AND created_at <= datetime(CURRENT_TIMESTAMP,'localtime','-2 hours')) OR (incident_status='"
						+ INCIDENT.AWAITINGFORUSER.getStatus()
						+ "' AND updated_at <= strftime('%Y-%m-%d %H:%M:%S',datetime(CURRENT_TIMESTAMP,'localtime'),'-2 hours'"
						+ ")))";

			}

			rss = dbUtil.executePreparedStatment(qrys);
			while (rss.next()) {
				IncidentLog stat = new IncidentLog();
				System.out.println("rss.getString(1)" + rss.getString(1) + rss.getString(2) + rss.getString(3)
						+ rss.getString(6) + rss.getString(7));
				stat.setIncidentNo(rss.getString(1));
				stat.setAssignGrp(rss.getString(2).toUpperCase());
				stat.setIncPriority(rss.getString(3));
				stat.setIncidentStatus(rss.getString(6));
				stat.setSource(rss.getString(7));

				statList.add(stat);
			}

		} catch (SQLException ex) {
			logger.error("SQL Exception in fetchCallData method of ReadSplunkBean : " + ex);
		} catch (Exception e) {
			logger.error("Exception in fetchCallData method of ReadSplunkBean : " + e);
		} finally {
			dbUtil.closeConnection(rss);
		}
		return statList;

	}

	public static List<UserComments> fetchInprogressIncidents() {

		ResultSet rss = null;
		DBUtil dbUtil = null;

		List<UserComments> statList = null;
		try {
			statList = new ArrayList<>();
			Map<String, String> map = Configurations.GetConfig();

			dbUtil = new DBUtil();
			String qrys = "select c.incident_id,i.ASSGN_GRP_DTL,i.PRIORITY from USERCOMMENTHISTORY c, IncidentLog i where c.incident_id == i.incident_id "
					+ "and i.incident_status=='" + INCIDENT.InProgress.getStatus() + "'";
			String inprogressMins = map.get("min");

			if (!inprogressMins.equals("")) {
				qrys += " and  c.logged_at <= strftime('%Y-%m-%d %H:%M:%S',datetime(CURRENT_TIMESTAMP,'localtime'),'-"
						+ inprogressMins + " minutes'" + ")";
			} else {
				qrys += " and c.logged_at <= strftime('%Y-%m-%d %H:%M:%S',datetime(CURRENT_TIMESTAMP,'localtime'),'-8 hours')";
			}

			rss = dbUtil.executePreparedStatment(qrys);
			System.out.println("result" + rss);
			while (rss.next()) {
				System.out.println("rss.getString(1)" + rss.getString(1));
				UserComments comments = new UserComments();
				comments.setIncidentNo(rss.getString(1));
				comments.setAssign_group(rss.getString(2));
				comments.setPriority(rss.getString(3));

				statList.add(comments);
			}

		} catch (SQLException ex) {
			logger.error("SQL Exception in fetchInprogressIncidents method of ReadSplunkBean : " + ex);
		} catch (Exception e) {
			logger.error("Exception in fetchInprogressIncidents method of ReadSplunkBean : " + e);
		} finally {
			dbUtil.closeConnection(rss);
		}

		return statList;
	}

	public static void insertCommData(CommStatusBean status) {

		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil();
			String qry = "INSERT INTO comm_status_dtls (INCIDENT_ID,ASSGN_GRP_DTL,CALL_NUMBER,CALL_SID,CALL_STATUS,CALL_PROCESS_STATUS,SMS_NUMBER,SMS_STATUS,"
					+ "COMM_CHANNEL,NUMBER_LEVEL,TICKET_COUNT,CRITERIA_DTL,call_time)VALUES('" + status.getIncidentNo()
					+ "','" + status.getAssignmentGroup() + "','" + status.getCommNumber() + "','" + status.getCallSID()
					+ "','" + status.getCallStatus() + "','" + status.getCallProcessStatus() + "','"
					+ status.getSmsNumber() + "','" + status.getSmsStatus() + "','" + status.getCommChannel() + "','"
					+ status.getNumberLevel() + "','" + status.getTicketCount() + "','" + status.getCriteriaDtl()
					+ "','" + status.getCommTime() + "')";
			dbUtil.executeUpdate(qry);

		} catch (Exception e) {
			logger.error("Exception in insertCommData method of ReadSplunkBean : " + e);
		} finally {
			dbUtil.closeConnection(null);
		}
	}

	public static void insertIncidentLog(Map<String, String> inputMap) {

		ResultSet rs = null;
		boolean found = false;
		DBUtil dbUtil = null;

		final String qrys = "select * from incidentlog  where incident_id='" + inputMap.get("incident") + "'",

				commentQuery = "select incident_id,usercomments from UserCommentHistory  where incident_id='"
						+ inputMap.get("incident") + "'";

		String timeZone = "", currentTime = "", qry = "", insertqry = "";

		try {

			dbUtil = new DBUtil();
			rs = dbUtil.executePreparedStatment(qrys);
			found = rs.next();

			if (found) {

				if (!rs.getString("ASSGN_GRP_DTL").equalsIgnoreCase(inputMap.get("code_group"))
						|| !rs.getString("PRIORITY").equalsIgnoreCase(inputMap.get("priority"))
						|| !rs.getString("INCIDENT_STATUS").equalsIgnoreCase(inputMap.get("status"))) {

					qry = "update incidentlog  SET ";
					if (inputMap.containsKey("code_group")) {
						qry += "ASSGN_GRP_DTL='" + inputMap.get("code_group") + "',";
					}
					qry += " PRIORITY='" + inputMap.get("priority") + "'," + " UPDATED_AT='"
							+ Utility.getCurrentDatetime() + "'";
					if (inputMap.containsKey("status")) {
						qry += ",INCIDENT_STATUS='" + inputMap.get("status") + "'";
					}

					qry += " where incident_id ='" + inputMap.get("incident") + "'";

					dbUtil.executeUpdate(qry);

				}

				found = false;
			} else {

				timeZone = inputMap.get("timeZone");

				if (timeZone != null) {

					currentTime = Utility.getCurrentDatetime(timeZone);
				} else {

					currentTime = Utility.getCurrentDatetime();
				}

				inputMap.put("currentTime", currentTime);

				insertqry = "INSERT INTO incidentlog(INCIDENT_ID,short_description,ASSGN_GRP_DTL,PRIORITY,created_at,updated_at,INCIDENT_STATUS,source,file_name,logged_at) VALUES('"
						+ inputMap.get("incident") + "','" + inputMap.get("short_desc") + "','"
						+ inputMap.get("code_group") + "','" + inputMap.get("priority") + "','"
						+ inputMap.get("created_at") + "','" + currentTime + "','" + inputMap.get("status") + "','"
						+ "EMAIL" + "','" + inputMap.get("fileName") + "','" + currentTime + "')";

				dbUtil.executeUpdate(insertqry);

			}

			/*
			 * if(rs!=null && !rs.isClosed()){
			 *
			 * rs.close(); } rs = dbUtil.executePreparedStatment(commentQuery); found =
			 * rs.next();
			 *
			 * if(found){ String updateqry = "update UserCommentHistory  set logged_at='" +
			 * Utility.getCurrentDatetime()+"'"; if (inputMap.containsKey("comments")) {
			 * updateqry+= ",usercomments='" + inputMap.get("comments") + "'"; } updateqry+=
			 * " where incident_id ='"+inputMap.get("incident")+"'";
			 * dbUtil.executeUpdate(updateqry); found = false;
			 *
			 * }else{
			 *
			 * String qry1 = "INSERT INTO UserCommentHistory VALUES('"+
			 * inputMap.get("incident")+"','" + Utility.getCurrentDatetime() +"','"
			 * +inputMap.get("comments")+"')";
			 *
			 * dbUtil.executeUpdate(qry1); }
			 */

		} catch (SQLException ex) {
			logger.error("SQLException in insertIncidentLog method of ReadSplunkBean : " + ex);
		} catch (Exception e) {
			logger.error("Exception in insertIncidentLog method of ReadSplunkBean : " + e);
		} finally {
			dbUtil.closeConnection(rs);
		}
	}

	public static void UpdateCommData(CommStatusBean status) {

		DBUtil dbUtil = null;
		try {

			dbUtil = new DBUtil();
			String qry = "update comm_status_dtls set  number_level='" + status.getNumberLevel()
					+ "', CALL_PROCESS_STATUS='" + status.getCallProcessStatus() + "', assgn_grp_dtl='"
					+ status.getAssignmentGroup() + "', CRITERIA_DTL='" + status.getCriteriaDtl() + "',call_number='"
					+ status.getCommNumber() + "',call_sid='" + status.getCallSID() + "' where incident_id='"
					+ status.getIncidentNo() + "'";

			dbUtil.executeUpdate(qry);

		} catch (Exception e) {
			logger.error("Exception in updateCommData method of ReadSplunkBean : " + e);
		} finally {
			dbUtil.closeConnection(null);
		}
	}

	public static void insertCallData(CommStatusBean status) {
		DBUtil dbUtil = null;

		try {
			dbUtil = new DBUtil();

			String qry = "INSERT INTO call_status_dtls (INCIDENT_ID,CALL_SID,NUMBER_LEVEL,STATUS,PROCESS_STATUS,CRITERIA_DTL,ASSGN_GRP_DTL) "
					+ "VALUES('" + status.getIncidentNo() + "','" + status.getCallSID() + "','"
					+ status.getNumberLevel() + "','" + status.getLevelStatus() + "','" + status.getCallProcessStatus()
					+ "','" + status.getCriteriaDtl() + "','" + status.getAssignmentGroup() + "')";

			dbUtil.executeUpdate(qry);

		} catch (Exception e) {
			logger.error("Exception in insertCallData method of ReadSplunkBean : " + e);
		} finally {
			dbUtil.closeConnection(null);
		}
	}

	public static void insertSMSData(CommStatusBean status) {

		DBUtil dbUtil = null;
		try {

			dbUtil = new DBUtil();
			String qry = "INSERT INTO sms_status_dtls (INCIDENT_ID,SMS_SID,NUMBER_LEVEL,STATUS,PROCESS_STATUS,CRITERIA_DTL,ASSGN_GRP_DTL) "
					+ "VALUES('" + status.getIncidentNo() + "','" + status.getCallSID() + "','"
					+ status.getNumberLevel() + "','" + status.getLevelStatus() + "','" + status.getCallProcessStatus()
					+ "','" + status.getCriteriaDtl() + "','" + status.getAssignmentGroup() + "')";
			dbUtil.executeUpdate(qry);
		} catch (Exception e) {
			logger.error("Exception in insertSMSData method of ReadSplunkBean : " + e);
		} finally {
			dbUtil.closeConnection(null);
		}
	}

	public static void updateCallData(CommStatusBean status) {

		DBUtil dbUtil = null;
		try {
			dbUtil = new DBUtil();
			String qry = "update call_status_dtls cs " + " join (select max(c_id) as c_id from call_status_dtls csd "
					+ "          where csd.incident_id = '" + status.getIncidentNo() + "' "
					+ "            and csd.criteria_dtl = '" + status.getCriteriaDtl() + "' "
					+ "            and csd.assgn_grp_dtl = '" + status.getAssignmentGroup() + "') as csdt "
					+ " on cs.c_id = csdt.c_id " + " set cs.call_sid ='" + status.getCallSID() + "', cs.number_level='"
					+ status.getNumberLevel() + "', cs.status='" + status.getLevelStatus() + "', cs.process_status='"
					+ status.getCallProcessStatus() + "'";

			dbUtil.executeUpdate(qry);

		} catch (Exception e) {
			logger.error("Exception in updateCallData method of ReadSplunkBean : " + e);
		} finally {
			dbUtil.closeConnection(null);
		}
	}

	public static void updateSMSData(CommStatusBean status) {

		DBUtil dbUtil = null;
		try {

			dbUtil = new DBUtil();
			String qry = "update sms_status_dtls set " + "sms_sid ='" + status.getCallSID() + "', number_level='"
					+ status.getNumberLevel() + "', status='" + status.getLevelStatus() + "', process_status='"
					+ status.getCallProcessStatus() + "' where incident_id='" + status.getIncidentNo() + "'";

			dbUtil.executeUpdate(qry);

		} catch (Exception e) {
			logger.error("Exception in updateSMSData method of ReadSplunkBean : " + e);
		}
	}

	public static void updateSIDStatus() {
		try {
			updateMultiCallAlertStatus();
			updateSLAAlertStatus();
		} catch (Exception e) {
			logger.error("Exception in UpdateSIDStatus method of ReadSplunkBean : " + e);
		}
	}

	public static void updateSLAAlertStatus() {

		CommunicationAPIConfig apiConfig = null;
		Map<String, String> lmap = null, maps = new HashMap<>();

		final StringBuffer queryBuffer = new StringBuffer();

		queryBuffer.append("select ssd.comm_id as comm_id ,ssd.incident_id as incident_id, ssd.CALL_SID as SID  ");
		queryBuffer.append("from sla_alert_status_dtls ssd, sla_alert_details sad ");
		queryBuffer.append("where sad.ASSGN_GRP_DTL = ssd.ASSGN_GRP_DTL ");
		queryBuffer.append("and sad.CRITERIA_DTL = ssd.CRITERIA_DTL ");
		queryBuffer.append("and sad.alert_id = ssd.alert_id ");
		queryBuffer.append("and sad.call_number = ssd.CALL_NUMBER ");
		queryBuffer.append("and upper(sad.ENABLED) = 'Y' ");
		queryBuffer.append("and upper(ssd.COMM_CHANNEL) = 'CALL' ");
		queryBuffer.append("and ((ssd.CALL_STATUS is null) OR ");
		queryBuffer.append(" (upper(ssd.call_status) != 'COMPLETED' AND UPPER(ssd.call_status) != 'FAILED' ");
		queryBuffer.append("  AND UPPER(ssd.call_status) != 'NO-ANSWER' AND UPPER(ssd.call_status) != 'BUSY')) ");

		StringBuffer updateBuffer = null;

		DBUtil dbUtil = null;
		ResultSet rss = null;

		String duration = "", status = "";

		try {

			dbUtil = new DBUtil();

			apiConfig = Configurations.getCommunicationAPIConfig();
			maps.put("ACCOUNT_SID", apiConfig.getCallAccountSID());
			maps.put("AUTH_TOKEN", apiConfig.getAuthToken());
			maps.put("check", "true");

			rss = dbUtil.executePreparedStatment(queryBuffer.toString());

			while (rss.next()) {

				maps.put("sid", rss.getString("SID"));
				lmap = MakeCall.CheckCallStatus(maps);

				if (lmap != null) {

					duration = lmap.get("duration");
					status = lmap.get("status");

					updateBuffer = new StringBuffer();
					updateBuffer.append("update sla_alert_status_dtls ");
					updateBuffer.append("set CALL_STATUS = '" + status + "', CALL_PROCESS_STATUS = 'true' ");
					updateBuffer.append("where comm_id =  " + rss.getString("comm_id"));

					dbUtil.executeUpdate(updateBuffer.toString());
				}
			}

		} catch (Exception e) {

			logger.error("Exception in updateSLAAlertStatus method of ReadSplunkBean : " + e);
		} finally {

			dbUtil.closeConnection(rss);
		}
	}

	private static Incident validateIncidentAutoAssignmentEligibility(String incidentNo) {
		IncidentDAOImpl incidentDAO = new IncidentDAOImpl();
		/* CallAlertDAOImpl callAlertDAO = new CallAlertDAOImpl(); */
		Incident incident = incidentDAO.getIncidentDetails("'" + incidentNo + "'").get(0);
		if (Strings.isNullOrEmpty(incident.getAssigned_to())) {
			if (incident.getPriority().equalsIgnoreCase("1") || incident.getPriority().equalsIgnoreCase("2")) {
				return incident;
				/*
				 * if (callAlertDAO.getCallAlertStatus(incidentNo)) { return incident; }
				 */
			}
		}
		return null;
	}

	public static void updateStatus() {

		ResultSet rss = null;
		DBUtil dbUtil = null;
		System.out.println("UpdateStatus->Datetime - " + new Date());
		try {
			dbUtil = new DBUtil();

			String qrys = "SELECT b.call_sid, c.call_account_sid, c.call_auth_token, b.number_level, b.incident_id FROM comm_status_dtls a, "
					+ "call_status_dtls b, call_config c WHERE upper(c.assgn_grp_dtl) = upper(a.assgn_grp_dtl) "
					/* Priority change enhancement starts */
					+ " AND UPPER(c.criteria_dtl) = UPPER(a.criteria_dtl)" + " AND b.incident_id = a.incident_id "
					+ " AND UPPER(b.criteria_dtl) = UPPER(c.criteria_dtl) "
					+ " AND UPPER(b.assgn_grp_dtl) = UPPER(c.assgn_grp_dtl) " + " AND b.call_sid = a.call_sid "
					/* Priority change enhancement ends */
					+ "AND UPPER(a.comm_channel) = 'CALL' AND c.enabled = 'true' AND a.number_level = b.number_level AND b.number_level='E' "
					+ "AND b.call_sid IS NOT NULL AND upper(a.call_status) != 'COMPLETED' AND UPPER(a.call_status) != 'FAILED' "
					+ "AND UPPER(a.call_status) != 'NO-ANSWER' AND UPPER(a.call_status) != 'BUSY' AND b.process_status = 'true'";

			rss = dbUtil.executePreparedStatment(qrys);
			while (rss.next()) {
				Map<String, String> maps = new HashMap<>();
				maps.put("check", "true");
				maps.put("sid", rss.getString(1));
				maps.put("ACCOUNT_SID", rss.getString(2));
				maps.put("AUTH_TOKEN", rss.getString(3));
				maps.put("level", rss.getString(4));
				maps.put("INC", rss.getString(5));
				maps.put("status", MakeCall.CheckCallStatus(maps).get("status"));

				CommStatusBean stat = new CommStatusBean();
				stat.setIncidentNo(maps.get("INC"));
				stat.setCallSID(maps.get("sid"));
				stat.setNumberLevel(maps.get("level"));

				String qry = null;

				if ("E".equals(maps.get("level"))) {
					qry = "update comm_status_dtls set call_status='" + maps.get("status")
							+ "' where number_level='E' and upper(comm_channel)='CALL' and incident_id='"
							+ maps.get("INC") + "'" + " and call_sid = '" + maps.get("sid") + "'";

					dbUtil.executeUpdate(qry);
				}
			}
		} catch (SQLException ex) {
			logger.error("SQL Exception in UpdateStatus method of ReadSplunkBean : " + ex);
		} catch (Exception e) {
			logger.error("Exception in UpdateStatus method of ReadSplunkBean : " + e);
		} finally {

			dbUtil.closeConnection(rss);
		}
	}

	public static void callSecondaryAttempt(Map<String, String> mapConfig) {

		ResultSet rss = null;
		DBUtil dbUtil = null;
		String timeZone = null;

		final StringBuffer queryBuf = new StringBuffer();

		queryBuf.append(
				"SELECT c.call_account_sid, c.call_auth_token, c.call_from_number, c.call_secondary_number, c.criteria_dtl, a.incident_id, c.call_url, c.enabled, ");
		queryBuf.append("    c.assgn_grp_dtl, ");
		queryBuf.append("    a.ticket_count, ");
		queryBuf.append("    CASE ");
		queryBuf.append(
				"        WHEN c.work_end_time > c.work_start_time THEN (CONCAT(DATE(NOW()), ' ',c.work_start_time)) ");
		queryBuf.append("        ELSE (CONCAT(NOW(), ' ', c.work_start_time)) ");
		queryBuf.append("    END AS `c.starttime1`, ");
		queryBuf.append("    CASE ");
		queryBuf.append("        WHEN ");
		queryBuf.append("            c.work_end_time < c.work_start_time ");
		queryBuf.append("        THEN ");
		queryBuf.append("            (CONCAT(DATE_ADD(NOW(), INTERVAL + 1 DAY), ");
		queryBuf.append("                    ' ', ");
		queryBuf.append("                    c.work_end_time)) ");
		queryBuf.append("        ELSE (CONCAT(DATE(NOW()), ' ', c.work_end_time)) ");
		queryBuf.append("    END AS `c.endtime1`, ");
		queryBuf.append("    CASE ");
		queryBuf.append(
				"        WHEN c.work_end_time > c.work_start_time THEN (CONCAT(DATE(NOW()), ' ', c.work_start_time)) ");
		queryBuf.append("        ELSE (CONCAT(DATE_ADD(NOW(), INTERVAL - 1 DAY), ");
		queryBuf.append("                ' ', ");
		queryBuf.append("                c.work_start_time)) ");
		queryBuf.append("    END AS `c.starttime`, ");
		queryBuf.append("    CASE ");
		queryBuf.append(
				"        WHEN c.work_end_time < c.work_start_time THEN (CONCAT(DATE(NOW()), ' ',c.work_end_time)) ");
		queryBuf.append("        ELSE (CONCAT(DATE(NOW()), ' ', c.work_end_time)) ");
		queryBuf.append("    END AS `c.endtime` ");
		queryBuf.append("FROM ");
		queryBuf.append("    comm_status_dtls a, ");
		queryBuf.append("    call_status_dtls b, ");
		queryBuf.append("    call_config c ");
		queryBuf.append("WHERE ");
		queryBuf.append("    UPPER(c.assgn_grp_dtl) = UPPER(a.assgn_grp_dtl) ");
		/* Priority change enhancement starts */
		queryBuf.append("        AND UPPER(c.criteria_dtl) = UPPER(a.criteria_dtl)");
		queryBuf.append("        AND b.incident_id = a.incident_id ");
		queryBuf.append("        AND UPPER(b.criteria_dtl) = UPPER(c.criteria_dtl) ");
		queryBuf.append("        AND UPPER(b.assgn_grp_dtl) = UPPER(c.assgn_grp_dtl) ");
		queryBuf.append("        AND b.call_sid = a.call_sid ");
		/* Priority change enhancement ends */
		queryBuf.append("        AND b.number_level = 'P' ");
		queryBuf.append("        AND b.status = 'true' ");
		queryBuf.append("        AND UPPER(a.comm_channel) = 'CALL' ");
		queryBuf.append("        AND a.call_process_status != 'true' ");
		queryBuf.append("        AND a.call_status IS NOT NULL ");
		queryBuf.append("        AND a.call_status != '' ");
		queryBuf.append("        AND UPPER(a.call_status) != 'COMPLETED' ");
		queryBuf.append("        AND UPPER(a.call_status) != 'RINGING' ");
		queryBuf.append("        AND UPPER(a.call_status) != 'QUEUED' ");
		queryBuf.append("        AND UPPER(a.call_status) != 'NULL' ");
		queryBuf.append("        AND c.enabled = 'true' ");
		queryBuf.append("        AND a.call_sid IS NOT NULL ");
		queryBuf.append("HAVING ((NOW() > `c.starttime1` ");
		queryBuf.append("    AND NOW() < `c.endtime1`) ");
		queryBuf.append("    OR (NOW() > `c.starttime` ");
		queryBuf.append("    AND NOW() < `c.endtime`)) ");

		try {

			CommStatusBean stat = new CommStatusBean();
			timeZone = mapConfig.get("snowTimeZone");

			dbUtil = new DBUtil();
			rss = dbUtil.executePreparedStatment(queryBuf.toString());
			while (rss.next()) {
				Map<String, String> maps = new HashMap<>();
				maps.put("ACCOUNT_SID", rss.getString(1));
				maps.put("AUTH_TOKEN", rss.getString(2));
				maps.put("from_number", rss.getString(3));
				maps.put("to_number", rss.getString(4));
				maps.put("priority", rss.getString(5));
				maps.put("INC", rss.getString(6));
				maps.put("callurl", rss.getString(7));
				maps.put("callstatus", rss.getString(8));
				maps.put("assigngrp", rss.getString(9));

				if (rss.getString(10) != null && Integer.parseInt(rss.getString(10)) > 1) {
					maps.put("callmsg", "This is an auto generated call. Multiple emails are received and assigned to "
							+ rss.getString(9));
				} else {
					maps.put("callmsg",
							"This is an auto generated call. " + rss.getString(5) + " email is received with number "
									+ rss.getString(6) + " and assigned to " + rss.getString(9)
									+ ".But it�s not picked up. Please look into this.");
				}

				Map<String, String> callMap = MakeCall.Makecall(maps);
				if (callMap.get("sid") != null) {
					stat.setIncidentNo(maps.get("INC").toString());
					stat.setAssignmentGroup(maps.get("assigngrp"));
					stat.setCommNumber(maps.get("to_number"));
					stat.setCallSID(callMap.get("sid"));
					stat.setCommChannel("Call");
					stat.setNumberLevel("S");
					stat.setSourceDtls("EMAIL");
					stat.setTicketCount(rss.getString(10));
					stat.setLevelStatus("false");
					stat.setCriteriaDtl(maps.get("priority"));
					stat.setCommTime(Utility.getCurrentDatetime(timeZone));

					insertCommData(stat);
					updateCallData(stat);
				}
			}

		} catch (SQLException ex) {
			logger.error("SQL Exception in callSecondaryAttempt method of ReadSplunkBean : " + ex);
		} catch (Exception e) {
			logger.error("Exception in callSecondaryAttempt method of ReadSplunkBean : " + e);
		} finally {

			dbUtil.closeConnection(rss);
		}
	}

	public static void sendSecondaryMsg(Map<String, String> mapConfig) {

		ResultSet rss = null;
		DBUtil dbUtil = null;
		String timeZone = null;

		final StringBuffer queryBuf = new StringBuffer();
		queryBuf.append("SELECT  ");
		queryBuf.append("    b.secondary_number_sms, ");
		queryBuf.append("    b.account_sms_sid, ");
		queryBuf.append("    b.auth_sms_token, ");
		queryBuf.append("    b.criteria_dtl, ");
		queryBuf.append("    a.incident_id, ");
		queryBuf.append("    b.from_number_sms, ");
		queryBuf.append("    b.enabled, ");
		queryBuf.append("    b.assgn_grp_dtl, ");
		queryBuf.append("    a.ticket_count, ");
		queryBuf.append("    CASE ");
		queryBuf.append(
				"        WHEN b.work_end_time > b.work_start_time THEN (CONCAT(DATE(NOW()), ' ', b.work_start_time)) ");
		queryBuf.append("        ELSE (CONCAT(NOW(), ' ', b.work_start_time)) ");
		queryBuf.append("    END AS `b.starttime1`, ");
		queryBuf.append("    CASE ");
		queryBuf.append("        WHEN ");
		queryBuf.append("            b.work_end_time < b.work_start_time ");
		queryBuf.append("        THEN ");
		queryBuf.append("            (CONCAT(DATE_ADD(NOW(), INTERVAL + 1 DAY), ");
		queryBuf.append("                    ' ', ");
		queryBuf.append("                    b.work_end_time)) ");
		queryBuf.append("        ELSE (CONCAT(DATE(NOW()), ' ', b.work_end_time)) ");
		queryBuf.append("    END AS `b.endtime1`, ");
		queryBuf.append("    CASE ");
		queryBuf.append(
				"        WHEN b.work_end_time > b.work_start_time THEN (CONCAT(DATE(NOW()), ' ', b.work_start_time)) ");
		queryBuf.append("        ELSE (CONCAT(DATE_ADD(NOW(), INTERVAL - 1 DAY), ");
		queryBuf.append("                ' ', ");
		queryBuf.append("                b.work_start_time)) ");
		queryBuf.append("    END AS `b.starttime`, ");
		queryBuf.append("    CASE ");
		queryBuf.append(
				"        WHEN b.work_end_time < b.work_start_time THEN (CONCAT(DATE(NOW()), ' ', b.work_end_time)) ");
		queryBuf.append("        ELSE (CONCAT(DATE(NOW()), ' ', b.work_end_time)) ");
		queryBuf.append("    END AS `b.endtime`, ");
		queryBuf.append("    c.number_level ");
		queryBuf.append("FROM ");
		queryBuf.append("    comm_status_dtls a, ");
		queryBuf.append("    sms_config b, ");
		queryBuf.append("    sms_status_dtls c ");
		queryBuf.append("WHERE ");
		queryBuf.append("    UPPER(b.assgn_grp_dtl) = UPPER(a.assgn_grp_dtl) ");
		queryBuf.append("        AND b.enabled = 'true' ");
		queryBuf.append("        AND a.sms_status = 'true' ");
		queryBuf.append("        AND c.number_level = 'P' ");
		queryBuf.append("        AND a.call_process_status != 'true' ");
		queryBuf.append("        AND UPPER(b.criteria_dtl) = UPPER(a.criteria_dtl) ");
		queryBuf.append("        AND UPPER(a.comm_channel) = 'SMS' ");
		queryBuf.append("HAVING ((NOW() > `b.starttime1` ");
		queryBuf.append("    AND NOW() < `b.endtime1`) ");
		queryBuf.append("    OR (NOW() > `b.starttime` ");
		queryBuf.append("    AND NOW() < `b.endtime`)) ");

		try {
			// String qrys = "select b.secondary_number_sms, b.account_sms_sid,
			// b.auth_sms_token, b.criteria_dtl, a.incident_id, b.from_number_sms,
			// b.enabled, b.assgn_grp_dtl, a.ticket_count , CASE WHEN work_end_time >
			// work_start_time THEN (date('now') || ' ' || work_start_time) ELSE
			// (date('now') || ' ' || work_start_time) END AS starttime1, CASE WHEN
			// work_end_time < work_start_time THEN (date(date('now'), '+1 day') || ' ' ||
			// work_end_time) ELSE (date('now') || ' ' || work_end_time) END AS endtime1,
			// CASE WHEN work_end_time > work_start_time THEN (date('now') || ' ' ||
			// work_start_time) ELSE (date(date('now'),'-1 day') || ' ' || work_start_time)
			// END AS starttime, CASE WHEN work_end_time < work_start_time THEN (date('now')
			// || ' ' || work_end_time) ELSE (date('now') || ' ' || work_end_time) END AS
			// endtime from comm_status_dtls a, sms_config b, sms_status_dtls c where
			// upper(b.assgn_grp_dtl) = upper(a.assgn_grp_dtl) and b.enabled = 'true' and
			// a.sms_status='true' and c.number_level ='P' and a.call_process_status
			// !='true' and upper(b.criteria_dtl) = upper(a.criteria_dtl) and
			// upper(a.comm_channel)='SMS' and ((datetime('now') > starttime1 and
			// datetime('now') < endtime1) or (datetime('now') > starttime and
			// datetime('now') < endtime))";

			timeZone = mapConfig.get("snowTimeZone");
			dbUtil = new DBUtil();
			rss = dbUtil.executePreparedStatment(queryBuf.toString());
			while (rss.next()) {
				Map<String, String> maps = new HashMap<>();
				maps.put("to_number_SMS", rss.getString(1));
				maps.put("ACCOUNT_SID_SMS", rss.getString(2));
				maps.put("AUTH_TOKEN_SMS", rss.getString(3));
				maps.put("priority", rss.getString(4));
				maps.put("INC", rss.getString(5));
				maps.put("from_number_SMS", rss.getString(6));
				maps.put("smsstatus", rss.getString(7));
				maps.put("assigngrpSMS", rss.getString(8));
				maps.put("count", rss.getString(9));

				if ("true".equals(maps.get("smsstatus"))) {

					if (rss.getString(9) != null && Integer.parseInt(rss.getString(9)) > 1) {
						maps.put("text",
								"This is a system generated Message. Multiple emails are received and assigned to "
										+ rss.getString(8));
					} else {
						maps.put("text",
								"This is a system generated Message. We have received an email with " + rss.getString(4)
										+ " . Incident number is " + rss.getString(5) + " and assigned to "
										+ rss.getString(8) + ".But it�s not picked up. Please look into this.");
					}

					Map<String, String> smsMap = SendSMS.SendSMSMsg(maps);
					if (smsMap.get("sid") != null) {
						CommStatusBean stat = new CommStatusBean();
						stat.setIncidentNo(maps.get("INC").toString());
						stat.setAssignmentGroup(maps.get("assigngrpSMS"));
						stat.setCommChannel("SMS");
						stat.setSmsNumber(maps.get("to_number_SMS").toString());
						stat.setCallSID(smsMap.get("sid"));
						stat.setSmsStatus("true");
						stat.setCallProcessStatus("false");
						stat.setNumberLevel("S");
						stat.setLevelStatus("true");
						stat.setTicketCount(maps.get("count"));
						stat.setCriteriaDtl(maps.get("priority"));
						stat.setCommTime(Utility.getCurrentDatetime(timeZone));

						insertCommData(stat);
						updateSMSData(stat);
					}
				}
			}

		} catch (SQLException ex) {
			logger.error("SQL Exception in sendSecondaryMsg method of ReadSplunkBean : " + ex);
		} catch (Exception e) {
			logger.error("Exception in sendSecondaryMsg method of ReadSplunkBean : " + e);
		} finally {

			dbUtil.closeConnection(rss);
		}
	}

	public enum INCIDENT {
		New("New"), InProgress("In-Progress"), AWAITINGFORUSER("Awaiting user info");

		private String status;

		INCIDENT(String status) {
			this.status = status;

		}

		public String getStatus() {
			return this.status;
		}

		public static String getValidStatus() {
			return "'" + INCIDENT.New.getStatus() + "','" + INCIDENT.InProgress.getStatus();
		}

		public static boolean isValidStatus(String status) {
			for (INCIDENT incidentStatus : INCIDENT.values()) {
				if (incidentStatus.getStatus().equalsIgnoreCase(status)
						&& status.equalsIgnoreCase(INCIDENT.New.getStatus())) {
					return true;
				}

			}
			return false;

		}

	}

	public static void processTeamsChannelCommunication(List<Incident> incidents, String updatedFor) {

		Map<String, String> mapConfig = Configurations.GetConfig();

		String teamsMsg = mapConfig.get("teamsChannelMsg");
		String teamsMsgHeighPriority = mapConfig.get("teamsChannelGroupMsg");
		String teamsWebhookLinkForHeighPriority = mapConfig.get("webhookHeighPriority");

		if (!incidents.isEmpty()) {
			System.out.println("Inside processTeamsChannelCommunication");
			logger.info("Inside processTeamsChannelCommunication : " + updatedFor);
			incidents.forEach(incident -> logger.info("New Incident " + incident.getNumber()));
			incidents.forEach(incident -> logger.info("Incident Logged At " + incident.getLogged_at()));
			List<Incident> filteredIncidents = getIncidentsWithTeamsLink(incidents);

			if (filteredIncidents.size() > 0) {

				incidents.forEach(incident -> logger.info(
						"Filtered Incident with link " + incident.getNumber() + "-" + incident.getTeamsWebhookLink()));

				List<TeamsChannelMessageStatus> messageStatusList = new ArrayList<>();
				List<TeamsChannelMessageStatus> p1MessageStatusList = new ArrayList<>();

				filteredIncidents.forEach(incident -> {
					try {
						logger.info("Inside processTeamsChannelCommunication1 : ");
						String message = String.format(teamsMsg, incident.getAssignedGroup(), incident.getPriority(), incident.getNumber());
						logger.info("Inside processTeamsChannelCommunication2 : "+message);

						String formattedMessage = message.replaceAll("[<b></b>]", "");
						logger.info("Inside processTeamsChannelCommunication3 : "+formattedMessage);
						if (!TeamsChannelStatusDAOImpl.isExistingAlertPresent(INITIAL_COMMUNICATION, incident.getNumber(), formattedMessage, "teams_channel_communication_status")) {
							if (sendMessageToChannel(message, incident)) {
								logger.info("Inside processTeamsChannelCommunication4 : "+incident.getNumber());
								messageStatusList.add(getTeamsChannelMessage(formattedMessage, incident));
							}
						}

						logger.info("Inside processTeamsChannelCommunication5 : ");

						if (incident.getPriority().contains("1")) {
							Map<String, String> values = TeamsChannelStatusDAOImpl.getHeighPriorityAlertMemberDetails(incident.getAssignedGroup());

							String domainName = "";

							if(values != null) {
								domainName = values.get("member_name");
							}else {
								domainName = " ";
							}

							String P1Message = String.format(teamsMsgHeighPriority, "" ,incident.getPriority(), incident.getNumber(),domainName);

							if (!TeamsChannelStatusDAOImpl.isExistingAlertPresent(INITIAL_COMMUNICATION, incident.getNumber(), P1Message, "teams_channel_high_priority_comm_status")) {
								logger.info("Inside processTeamsChannelCommunication6 : "+ updatedFor + " == " + incident.getNumber());
								sendHeighPriorityMessageToCommonChannel(teamsMsgHeighPriority, incident, teamsWebhookLinkForHeighPriority, domainName);
								logger.info("Inside processTeamsChannelCommunication7 completed : "+ updatedFor + " == " + incident.getNumber());
								p1MessageStatusList.add(getTeamsChannelMessage(P1Message, incident));
							}

							/*List<HeighPriorityAlertMember> staticContact = getStaticContactData();
							for (Map.Entry<String,String> entry : staticContact.entrySet()) {
								boolean smsAlreadySent = new CallAlertDAOImpl().isP1SMSSentAlready(incident, 1, entry.getValue());
								logger.debug("Inside Send SMS " + incident.getNumber() + " smsAlreadySent=" + smsAlreadySent);
								if(!smsAlreadySent) {
									sendSMSHeighPriority(entry.getValue(), entry.getKey(), teamsMsgHeighPriority, incident, domainName);
									logger.debug("End Send SMS " + incident.getNumber());
								}
							}*/

							List<HeighPriorityAlertMember> alertMembers = getStaticContactData(domainName);
							for (Iterator<HeighPriorityAlertMember> iterator = alertMembers.iterator(); iterator.hasNext();) {
								HeighPriorityAlertMember alertMember = iterator.next();
								boolean smsAlreadySent = new CallAlertDAOImpl().isP1SMSSentAlready(incident, 1, alertMember.getMemberNumber());
								logger.debug("Inside Send SMS " + updatedFor + " == " + incident.getNumber() + " smsAlreadySent=" + smsAlreadySent);
								if(!smsAlreadySent) {
									sendSMSHeighPriority(alertMember.getMemberNumber(), alertMember.getMemberName(), teamsMsgHeighPriority, incident, domainName);
									logger.debug("End Send SMS " + updatedFor + " == " + incident.getNumber());
								}
							}

							logger.info("Inside processTeamsChannelCommunication8 completed : "+incident.getNumber());

						}

						// Initial SMS for level 2 and Level 3 for P1, if its P2 then initial SMS to Level 2 only
						if ("New Incident".equalsIgnoreCase(updatedFor) && (incident.getPriority().contains("1") || incident.getPriority().contains("2"))) {
							String incAppGroup = incident.getAssignedGroup();
							String currentTime = Utility.getCurrentDatetime("CET");
							DateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
							DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
							String currentDateStr = dateFormat.format(dateTimeFormat.parse(currentTime));
							Map<String, String> values = TeamsChannelStatusDAOImpl.getHeighPriorityAlertMemberDetails(incAppGroup);

							String domainName = "";

							if(values != null) {
								domainName = values.get("member_name");
							}else {
								domainName = " ";
							}
							Map<String, String> mapNumbers = new CallAlertDAOImpl().getPhoneNumberByAppGroup(incAppGroup, currentDateStr);
							if(incident.getPriority().contains("1")) {
								String callNumber = mapNumbers.get("12");
								if(callNumber!=null && !"".equals(callNumber)) {
									boolean smsAlreadySent = new CallAlertDAOImpl().isSMSSentAlready(incident, 2, callNumber);
									if(!smsAlreadySent) {
										logger.debug("Start Send SMS P1 level 2 " + updatedFor + " == " + incident.getNumber());
										sendInitialSMSForP1AndP2(callNumber, "", teamsMsgHeighPriority, incident, domainName, 2);
										logger.debug("End Send SMS P1 level 2 " + updatedFor + " == " + incident.getNumber());
									}
								}
								callNumber = mapNumbers.get("13");
								if(callNumber!=null && !"".equals(callNumber)) {
									boolean smsAlreadySent = new CallAlertDAOImpl().isSMSSentAlready(incident, 3, callNumber);
									if(!smsAlreadySent) {
										logger.debug("Start Send SMS P1 level 3 " + updatedFor + " == " + incident.getNumber());
										sendInitialSMSForP1AndP2(callNumber, "", teamsMsgHeighPriority, incident, domainName, 3);
										logger.debug("End Send SMS P1 level 3 " + updatedFor + " == " + incident.getNumber());
									}
								}
							}else {
								String callNumber = mapNumbers.get("22");
								if(callNumber!=null && !"".equals(callNumber)) {
									boolean smsAlreadySent = new CallAlertDAOImpl().isSMSSentAlready(incident, 2, callNumber);
									if(!smsAlreadySent) {
										logger.debug("Start Send SMS P2 level 2 " + updatedFor + " == " + incident.getNumber());
										sendInitialSMSForP1AndP2(callNumber, "", teamsMsgHeighPriority, incident, domainName, 2);
										logger.debug("End Send SMS P2 level 2 " + updatedFor + " == " + incident.getNumber());
									}
								}
							}
						}
						// End Initial SMS for level 2 and Level 3 for P1, if its P2 then initial SMS to Level 2 only

					}catch(Exception e) {
						logger.debug(e.getLocalizedMessage() + " Incident:"+incident.getNumber());
					}
				});
				if (!messageStatusList.isEmpty()) {
					teamsChannelStatusDAO.insertChannelStatus(messageStatusList);
				}
				if( !p1MessageStatusList.isEmpty()) {
					teamsChannelStatusDAO.insertHighPriorityChannelStatus(p1MessageStatusList);
				}
			}
		}
	}

	private static TeamsChannelMessageStatus getTeamsChannelMessage(String message, Incident incident) {
		TeamsChannelMessageStatus teamsChannelMessageStatus = new TeamsChannelMessageStatus();
		teamsChannelMessageStatus.setMessage(message);
		teamsChannelMessageStatus.setLink(incident.getTeamsWebhookLink());
		teamsChannelMessageStatus.setAssignmentGroup(incident.getAssignedGroup());
		teamsChannelMessageStatus.setFeature(INITIAL_COMMUNICATION);
		teamsChannelMessageStatus.setIncident_id(incident.getNumber());
		return teamsChannelMessageStatus;
	}

	private static TeamsChannelMessageStatus getTeamsChannelMessageForComments(String message, Incident incident, int ruleNumber) {
		TeamsChannelMessageStatus teamsChannelMessageStatus = new TeamsChannelMessageStatus();
		teamsChannelMessageStatus.setMessage(message);
		teamsChannelMessageStatus.setLink(incident.getTeamsWebhookLink());
		teamsChannelMessageStatus.setAssignmentGroup(incident.getAssignedGroup());
		teamsChannelMessageStatus.setFeature("CU");
		teamsChannelMessageStatus.setIncident_id(incident.getNumber());
		teamsChannelMessageStatus.setAlertId(ruleNumber);
		return teamsChannelMessageStatus;
	}

	private static List<Incident> getIncidentsWithTeamsLink(List<Incident> incidentList) {

		return incidentList.stream().map(ReadSplunkBean::getIncidentWithTeamsLink)
				.filter(incident -> incident.getTeamsWebhookLink() != null).collect(Collectors.toList());
	}

	private static Incident getIncidentWithTeamsLink(Incident incident) {

		HashMap<String, String> map = new AssignmentGroupDAOImpl()
				.getAccentureTeamsChannelWebhookLink(incident.getAssignedGroup());
		String webhookURL= map.get("teams_channel");
		String app_grp= map.get("app_grp");
		if (!Strings.isNullOrEmpty(webhookURL)) {
			incident.setTeamsWebhookLink(webhookURL);
			incident.setApplicationGroup(app_grp);
			//incident.setMobileNumber(mob_num);
		}

		return incident;
	}

	private static boolean sendMessageToChannel(String teamsMsg, Incident incident) {

		String message = String.format(teamsMsg, incident.getAssignedGroup(), incident.getPriority(),
				incident.getNumber());
		try {

			int statusCode = teamsIntegrator.sendMessageToChannel(incident.getTeamsWebhookLink(), message);

			if (statusCode == HttpURLConnection.HTTP_OK) {
				return Boolean.TRUE;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return Boolean.FALSE;
	}
	private static boolean sendHeighPriorityMessageToCommonChannel(String teamsMsg, Incident incident, String teamsWebhookLinkForHeighPriority, String memberName) {

		//String message = String.format(teamsMsg, memberName ,incident.getPriority(), incident.getNumber(),incident.getAssignedGroup());
		String message = String.format(teamsMsg, "" ,incident.getPriority(), incident.getNumber(),memberName);
		logger.info("Inside sendHeighPriorityMessageToCommonChannel : "+message);
		try {

			int statusCode = teamsIntegrator.sendMessageToChannel(teamsWebhookLinkForHeighPriority, message);

			if (statusCode == HttpURLConnection.HTTP_OK) {
				return Boolean.TRUE;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return Boolean.FALSE;
	}

	private static void sendSMSHeighPriority(String toNumberSMS, String memberName, String messageHeighPriority, Incident incident,String domain) {

		try {
			logger.debug("Inside sendSMSHeighPriority " + incident.getNumber());
			CommunicationAPIConfig apiConfig = Configurations.getCommunicationAPIConfig();
			Map<String, String> commConfig = new HashMap<>();
			commConfig.put("ACCOUNT_SID_SMS", apiConfig.getCallAccountSID());
			commConfig.put("AUTH_TOKEN_SMS", apiConfig.getAuthToken());
			commConfig.put("from_number_SMS", apiConfig.getCallFromNumber());
			commConfig.put("to_number_SMS", toNumberSMS);
			commConfig.put("severity", incident.getPriority());
			commConfig.put("IncidentNumber", incident.getNumber());
			commConfig.put("domain", domain);
			commConfig.put("memberName", memberName);
			commConfig.put("assignedGroup", incident.getAssignedGroup());

			SendSMS.SendSMSMsgStaticGroup(commConfig);
			logger.debug("End sendSMSHeighPriority " + incident.getNumber());
		} catch (Exception e) {
			logger.error("Exception in sendSMSHeighPriority method of ReadSplunkBean : " + e);
		}

	}

	private static void sendInitialSMSForP1AndP2(String toNumberSMS, String memberName, String messageHeighPriority, Incident incident,String domain, int alertId) {

		try {
			logger.debug("Inside sendInitialSMSForP1AndP2 " + incident.getNumber());
			CommunicationAPIConfig apiConfig = Configurations.getCommunicationAPIConfig();
			Map<String, String> commConfig = new HashMap<>();
			commConfig.put("ACCOUNT_SID_SMS", apiConfig.getCallAccountSID());
			commConfig.put("AUTH_TOKEN_SMS", apiConfig.getAuthToken());
			commConfig.put("from_number_SMS", apiConfig.getCallFromNumber());
			commConfig.put("to_number_SMS", toNumberSMS);
			commConfig.put("severity", incident.getPriority());
			commConfig.put("IncidentNumber", incident.getNumber());
			commConfig.put("domain", domain);
			commConfig.put("memberName", memberName);
			commConfig.put("assignedGroup", incident.getAssignedGroup());

			SendSMS.sendInitailSMSMsg(commConfig, alertId);
			logger.debug("End sendInitialSMSForP1AndP2 " + incident.getNumber());
		} catch (Exception e) {
			logger.error("Exception in sendInitialSMSForP1AndP2 method of ReadSplunkBean : " + e);
		}

	}

	public static void updateMultiCallAlertStatus() {
		try {
			// Get SID number from database for all the triggered calls to check call status
			List<CallStatus> sidCallStatusList = CallAlertDAOImpl.getSecurityIdentifiersforMultiCalls();
			// Get the call status from Twilio network carriers based on the security
			// identifiers returned by the Twilio.
			List<CallStatus> callStatusList = getCallStatusBasedOnSecurityIdentifiers(sidCallStatusList);
			// Update call status in call alert status detail table.
			CallAlertDAOImpl.updateCallStatus(callStatusList);
			// update comm Processed field for completed call status incidents in
			// incidentlog table.
			if (!callStatusList.isEmpty()) {
				String completedIncidents = callStatusList.stream()
						.filter(callStatus -> callStatus.getStatus() != null
								&& callStatus.getStatus().equalsIgnoreCase("completed"))
						.map(CallStatus::getIncidentId).collect(Collectors.joining("','", "'", "'"));

				IncidentDAOImpl incidentDAO = new IncidentDAOImpl();
				incidentDAO.updateCommProcessedStatus(completedIncidents);
			}
		} catch (Exception e) {
			logger.error("Exception in updateMultiCallAlertStatus method of CallAlertDAOImpl : " + e);
		}
	}

	private static List<CallStatus> getCallStatusBasedOnSecurityIdentifiers(List<CallStatus> sidList) {
		CommunicationAPIConfig apiConfig;
		Map<String, String> maps = new HashMap<>();
		Map<String, String> imap;
		List<CallStatus> callStatusList = new ArrayList<>();
		try {
			apiConfig = Configurations.getCommunicationAPIConfig();
			maps.put("ACCOUNT_SID", apiConfig.getCallAccountSID());
			maps.put("AUTH_TOKEN", apiConfig.getAuthToken());
			maps.put("check", "true");

			if (!sidList.isEmpty()) {
				for (CallStatus callStatus : sidList) {
					maps.put("sid", callStatus.getSid());
					imap = MakeCall.CheckCallStatus(maps);
					if (imap != null) {
						CallStatus status = new CallStatus();
						status.setStatus(imap.get("status"));
						status.setCommId(callStatus.getCommId());
						status.setIncidentId(callStatus.getIncidentId());
						callStatusList.add(status);
					}
				}
			}
		} catch (Exception e) {
			logger.error("Exception in getCallStatusBasedOnSecurityIdentifiers method of ReadSplunkBean : " + e);
		}
		return callStatusList;
	}

	public static void processTeamsChannelCommunicationForComments(List<Incident> incidents, int ruleNumber) {

		if (!incidents.isEmpty()) {
			System.out.println("Inside processTeamsChannelCommunication");
			//incidents.forEach(incident -> logger.info("New Incident " + incident.getNumber()));

			List<Incident> filteredIncidents = getIncidentsWithTeamsLink(incidents);

			if (filteredIncidents.size() > 0) {

				incidents.forEach(incident -> logger.info(
						"Filtered Incident with link in comment alerting" + incident.getNumber() + "-" + incident.getTeamsWebhookLink()));

				List<TeamsChannelMessageStatus> messageStatusList = new ArrayList<>();

				filteredIncidents.forEach(incident -> {
					String message = "Alert number "+ruleNumber+" - Comments not updated for Incident number " + incident.getNumber();
					//if (!TeamsChannelStatusDAOImpl.isExistingAlertPresent("CU", incident.getNumber(),
					////		message)) {
						if (sendMessageToChannel(message, incident)) {
							messageStatusList.add(getTeamsChannelMessageForComments(message, incident,ruleNumber));
						}
					//}
				});
				if (!messageStatusList.isEmpty()) {
					teamsChannelStatusDAO.insertChannelStatus(messageStatusList);
				}
			}
		}
	}

	@SuppressWarnings("unused")
	public static void saveIncidents(List<Incident> incidents) {
		List<FailOverFunction> failOverFunctionList = FailOverDAOImpl.getFailOverConfig();
		IncidentBizManagerImpl incidentBizManagerImpl = new IncidentBizManagerImpl();

		Map<String, String> fileMap = new HashMap<>(), outputMap = null, commInputMap = null,
				mapConfig = null, inputMap = null;

		Map<String, List<Incident>> incGroupMap = null;
		List<Incident> incGroupList = null;

		// Incident incidentBean = null;

		StringBuffer incidentBuffer = null;

		String snowHost = "", snowUsr = "", snowPwd = "", snowGetUrl = "", timeZone = "", priority = "",
				code_group = "", incidentNo = "", mkey = "", incidentsStr = "", currentTime = "", autoAssignment = "",
				assignmentGrpMLPrediction = "", assigneeMLPrediction = "", comment_count = "", comment_updated_on = "";

		boolean commTriggered = false, isReAssigned = false;

		List<Incident> newIncidents = null;

		try {
			mapConfig = new HashMap<>();
			inputMap = new HashMap<>();
			incGroupMap = new HashMap<>();
			mapConfig = Configurations.GetConfig();
			timeZone = mapConfig.get("snowTimeZone");
			autoAssignment = mapConfig.get("autoAssignment");
			assignmentGrpMLPrediction = mapConfig.get("assignmentGrpMLPrediction");
			assigneeMLPrediction = mapConfig.get("assigneeMLPrediction");

			logger.info("incidents " + incidents.size());
			incidentBuffer = new StringBuffer();

			if (timeZone != null) {

				currentTime = Utility.getCurrentDatetime(timeZone);
			} else {

				currentTime = Utility.getCurrentDatetime();
			}

			for (Incident incident : incidents) {

				incidentNo = incident.getNumber();
				priority = incident.getPriority();
				code_group = incident.getAssignedGroup();
				comment_count = incident.getCommentCount();
				comment_updated_on = incident.getmaxUpdatedDate();

				mkey = null;

				incident.setShort_description(incident.getShort_description().replaceAll("'", "''"));
				incident.setShort_description(incident.getShort_description().replaceAll("\\\\", " "));
				incident.setPriority(priority.trim());
				//incident.setLogged_at(currentTime);
				if (!Strings.isNullOrEmpty(incident.getAssigned_to())) {
					incident.setRespondedAt(currentTime);
				}

				if (priority != null && code_group != null && !incident.getIncident_state().equalsIgnoreCase(RESOLVED)
						&& !incident.getIncident_state().equalsIgnoreCase(CLOSED)) {

					mkey = code_group + "" + threexclamation + "" + priority;

					if (incGroupMap.containsKey(mkey)) {

						incGroupMap.get(mkey).add(incident);
					} else {

						incGroupList = new ArrayList<>();
						incGroupList.add(incident);
						incGroupMap.put(mkey, incGroupList);
					}
				}

				incidentBuffer.append("'" + incident.getNumber() + "',");
			}

			/* Incident Insertion/Updation Starts */
			if (incidentBuffer.length() > 0) {
				incidentsStr = incidentBuffer.toString();
				newIncidents = incidentBizManagerImpl.processIncidentData(incidents,
						incidentsStr.substring(0, incidentsStr.lastIndexOf(",")), timeZone);

			}

			Optional<String> enabledForTeamsCommunication = FailOverDAOImpl
					.getEnabledStatus("teams_channel_communication", failOverFunctionList);
			if (enabledForTeamsCommunication.isPresent() && enabledForTeamsCommunication.get().equalsIgnoreCase("Y")) {
				if (newIncidents != null) {
					processTeamsChannelCommunication(newIncidents, "New Incident");
				}
			}

			/*
			 * Optional<String> enabledForAssignmentGroupPrediction =
			 * FailOverDAOImpl.getEnabledStatus("assignment_group_prediction",
			 * failOverFunctionList); if (enabledForAssignmentGroupPrediction.isPresent() &&
			 * enabledForAssignmentGroupPrediction.get().equalsIgnoreCase(YES) &&
			 * newIncidents !=null) {
			 *
			 * Optional<String> enabledForAssignmentGroupServiceUpdatePrediction =
			 * FailOverDAOImpl.getEnabledStatus(
			 * "assignment_group_prediction_service_now_update", failOverFunctionList);
			 * String serviceNowUpdateFlag = "N"; if
			 * (enabledForAssignmentGroupServiceUpdatePrediction.isPresent()){
			 * serviceNowUpdateFlag =
			 * enabledForAssignmentGroupServiceUpdatePrediction.get(); }
			 * assignmentGrpAutoAssignBizManagerImpl.autoAssignAssignmentGrp(
			 * serviceNowUpdateFlag,newIncidents); }
			 */
		} catch (Exception e) {
			logger.info(e.toString());
		}
	}

	public static void updateLastQueryRuntime(String lastUpdateTime) {

		DBUtil dbUtil = null;
		String qry = null;
		try {

			String snowUpdatedTime = getSnowLastQueryRuntime();
			dbUtil = new DBUtil();
			if (snowUpdatedTime != null) {
				qry = "update snow_query_detail set  maxLastUpdatedOn='" + lastUpdateTime + "'";

			} else {
				qry = "Insert into snow_query_detail(maxLastUpdatedOn) values('" + lastUpdateTime + "')";
			}

			dbUtil.executeUpdate(qry);

		} catch (Exception e) {
			logger.error("Exception in UpdateLastQueryRuntime method of ServiceNow : " + e);
		} finally {
			dbUtil.closeConnection(null);
		}
	}

	public static String getSnowLastQueryRuntime() {

		DBUtil dbUtil = null;
		ResultSet rss = null;
		String lastUpdatedTime = null;
		try {

			dbUtil = new DBUtil();
			String qry = "select  maxLastUpdatedOn from snow_query_detail";

			rss = dbUtil.executePreparedStatment(qry);

			while (rss.next()) {
				lastUpdatedTime = rss.getString(1);
			}


		}catch (Exception e) {
			logger.error("Exception in UpdateLastQueryRuntime method of ServiceNow : "+ e);
		}finally{
			dbUtil.closeConnection(null);
		}
		return lastUpdatedTime;

	}

	//samiksha: comments update
	 private static String getIncidentListAsString(List<Incident> incidents) {
	        StringBuilder sb = new StringBuilder();
	        for (Incident incident : incidents) {
	            sb.append(incident.getNumber()).append(", ");
	        }
	        return sb.toString().trim();
	    }
	public static void processTeamsChannelCommunicationForCommentsAlerting(String assgnGrp, List<Incident> incidents, int ruleNumber,String priority, String currentDate) {

		if (!incidents.isEmpty()) {
			System.out.println("Inside processTeamsChannelCommunicationForCommentsAlerting");
			HashMap<String, String> map = new AssignmentGroupDAOImpl()
					.getAccentureTeamsChannelWebhookLink(assgnGrp);

			String webhookURL = map.get("teams_channel");

			String incidentString = "";
			if (incidents.size() > 0) {
				List<TeamsChannelMessageStatus> messageStatusList = new ArrayList<>();
				incidentString = getIncidentListAsString(incidents);
				logger.info("Filtered Incident with link in comment alerting for " + assgnGrp  + "-" + webhookURL);
				String message = "Hello Team, See below a list of  "+ priority +" priority incidents that have been open for over <b>" + ruleNumber + " days </b>without any comments being updated.";
//				String message = "Hi Team, Please find below list of "+ priority +" priority Incidents which are created for more than " + ruleNumber + " days and comments are not updated for the same.";
				//start loop and create table and update the table in the message

		        String html = "<!DOCTYPE html><body>";
		        html += "<p>" + message + "</p>";

		        html += "<table>";
		        html += "<tr><th>Assignment Group</th><th>Incident Id</th><th>Assignee</th><th>Priority</th><th>Status</th></tr>";

		        for (Incident incident : incidents) {
		            html += "<tr>"
		                    + "<td>" + incident.getAssignedGroup()  + "</td>"
		                    + "<td>" + incident.getNumber() + "</td>"
		                    + "<td>" + incident.getAssigned_to() + "</td>"
		                    + "<td>" + incident.getPriority() + "</td>"
		                    + "<td>" + incident.getIncident_state() + "</td>"
		                    + "</tr>";
		        }

		        html += "</table>";
		        html += "</body></html>";

		        System.out.println(html);

				if (!TeamsChannelStatusDAOImpl.isExistingAlertPresentCommentsAlerting("CU", assgnGrp ,html,ruleNumber,currentDate)) {
					if (sendMessageToChannelForCommentAlert(html, webhookURL)) {
						messageStatusList.add(getTeamsChannelMessageForCommentsAlerting(html, assgnGrp,webhookURL,ruleNumber));
					}
				}
				if (!messageStatusList.isEmpty()) {
					teamsChannelStatusDAO.insertChannelStatusCommentAlert(messageStatusList, currentDate);
				}
			}
		}
	}
	//samiksha : comments update
	private static boolean sendMessageToChannelForCommentAlert(String teamsMsg, String webHookURL) {
		try {

			int statusCode = teamsIntegrator.sendMessageToChannel(webHookURL, teamsMsg);

			if (statusCode == HttpURLConnection.HTTP_OK) {
				return Boolean.TRUE;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return Boolean.FALSE;
	}
	private static TeamsChannelMessageStatus getTeamsChannelMessageForCommentsAlerting(String message, String assignmentGrp,String webHookLink, int ruleNumber) {
		TeamsChannelMessageStatus teamsChannelMessageStatus = new TeamsChannelMessageStatus();
		teamsChannelMessageStatus.setMessage(message);
		teamsChannelMessageStatus.setLink(webHookLink);
		teamsChannelMessageStatus.setAssignmentGroup(assignmentGrp);
		teamsChannelMessageStatus.setFeature("CU");
		teamsChannelMessageStatus.setAlertId(ruleNumber);
		return teamsChannelMessageStatus;
	}

	public static List<HeighPriorityAlertMember> getStaticContactData(String domainName){
		/*
		 * Map<String, String> map = new HashMap<>(); map.put("Swapnil",
		 * "+918652529492");
		 * map.put("Prasanna", "+919823436558");
		 */
		logger.debug("Inside getStaticContactData");
		List<HeighPriorityAlertMember> values = TeamsChannelStatusDAOImpl.getHeighPriorityAlertMemberDetailsSMS(domainName);
		logger.debug("End getStaticContactData");
		return values;
	}

}
