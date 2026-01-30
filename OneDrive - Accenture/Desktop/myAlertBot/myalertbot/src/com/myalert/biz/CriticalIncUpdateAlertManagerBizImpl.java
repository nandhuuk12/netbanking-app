package com.myalert.biz;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang3.text.StrSubstitutor;
import org.apache.log4j.Logger;

import com.myalert.DAOImpl.CriticalAlertDAOImpl;
import com.myalert.model.CallAlertStatusBean;
import com.myalert.model.CommunicationAPIConfig;
import com.myalert.model.CriticalUpdateCommentsBean;
import com.myalert.model.CriticalUpdateConfigBean;
import com.myalert.utils.Configurations;
import com.myalert.utils.MakeCall;
import com.myalert.utils.MyAlertBizConstants;
import com.myalert.utils.SendMail;
import com.myalert.utils.SendSMS;
import com.myalert.utils.ServiceNowIntegrator;
import com.myalert.utils.TeamsIntegrator;
import com.myalert.utils.Utility;

public class CriticalIncUpdateAlertManagerBizImpl extends MyAlertBizConstants{

	private final static Logger logger = Logger.getLogger(CriticalIncUpdateAlertManagerBizImpl.class);

	private final static String DELIMITER = "_", CALL = "Call", LIST_NAME="list", MAP_NAME="map";

	private final CriticalAlertDAOImpl criticalAlertDAOImpl = new CriticalAlertDAOImpl();

	public void handleCriticalIncUpdateAlert() {

		CriticalUpdateConfigBean criticalUpdateConfigBean, resultAlertBean;

		CommunicationAPIConfig apiConfig;

		logger.info("Inside handleCriticalIncUpdateAlert");
		System.out.println("Inside handleCriticalIncUpdateAlert");

		Map<Object, Object> resultMap;
		Map<String, List<CriticalUpdateConfigBean>> configMap = null;
		Map<String, String> commConfig = new HashMap<>();
		Map<String, String> mapConfig;
		List<CriticalUpdateConfigBean> alertList = null, alertListByKey;

		List<CriticalUpdateCommentsBean> crCommentsList;

		String key, callMessage, timeZone;

		int index;

		try{
			logger.info("Inside handleCriticalIncUpdateAlert try");
			mapConfig = Configurations.GetConfig();

			timeZone = mapConfig.get("snowTimeZone");

			resultMap = criticalAlertDAOImpl.getCriticalAlertConfig();

			logger.info("After call getCriticalAlertConfig in handleCriticalIncUpdateAlert" + resultMap.size());
			if (resultMap.containsKey(LIST_NAME)) {

				alertList = (List) resultMap.get(LIST_NAME);
			}

			if (resultMap.containsKey(MAP_NAME)) {

				configMap = (Map) resultMap.get(MAP_NAME);
			}

			assert alertList != null;
			if(alertList.size() > 0){

				crCommentsList = criticalAlertDAOImpl.getCriticalIncidentList();
				logger.info("After call  getCriticalIncidentList in handleCriticalIncUpdateAlert");

				callMessage = mapConfig.get("criticalAlertMsg");

				Collections.sort(alertList);

				apiConfig = Configurations.getCommunicationAPIConfig();
				commConfig.put("callstatus", "true");
				commConfig.put("ACCOUNT_SID", apiConfig.getCallAccountSID());
				commConfig.put("AUTH_TOKEN", apiConfig.getAuthToken());
				commConfig.put("from_number", apiConfig.getCallFromNumber());
				commConfig.put("callurl", apiConfig.getCallUrl());
				commConfig.put("ACCOUNT_SID_SMS", apiConfig.getCallAccountSID());
				commConfig.put("AUTH_TOKEN_SMS", apiConfig.getAuthToken());
				commConfig.put("from_number_SMS", apiConfig.getCallFromNumber());

				criticalUpdateConfigBean = new CriticalUpdateConfigBean();
				logger.info("After call  getCriticalIncidentList in handleCriticalIncUpdateAlert " + alertList.size());
				for(CriticalUpdateCommentsBean crCommentsBean:crCommentsList) {
					logger.info("Inside FOR loop");
					alertListByKey = null;

					criticalUpdateConfigBean.setAssignmentGroup(crCommentsBean.getAssignmentGroup());
					criticalUpdateConfigBean.setPriority(crCommentsBean.getPriority());
					criticalUpdateConfigBean.setApplication(crCommentsBean.getApplication());

					index = Collections.binarySearch(alertList, criticalUpdateConfigBean);

					if(index < 0){

						criticalUpdateConfigBean.setApplication(DEFAULT);
						index = Collections.binarySearch(alertList, criticalUpdateConfigBean);
					}

					if(index >=0){
						logger.info("Call configuration found : "+crCommentsBean.getIncidentId());
						resultAlertBean = alertList.get(index);

						key = String.format("%s%s%s%s%s", resultAlertBean.getAssignmentGroup(), DELIMITER,resultAlertBean.getApplication(),
			                		DELIMITER,resultAlertBean.getPriority());
						System.out.println("KEY in Bean " + key);
						Set<String> set = configMap.keySet();
						Iterator<String> iterator = set.iterator();
						while(iterator.hasNext()) {
							System.out.println(iterator.next());
						}
						assert configMap != null;
						alertListByKey = configMap.get(key);
						System.out.println("alertListByKey " + alertListByKey);
					}

					if(alertListByKey !=null) {

						List<String> recipientsList = new ArrayList<>();
						String teamsChannel = null;
						for (CriticalUpdateConfigBean alertBean : alertListByKey) {
							if(crCommentsBean.getCallProcessed()!=null && !crCommentsBean.getCallProcessed().equals(YES)
									&& alertBean.getCallFlag()!=null && alertBean.getCallFlag().equalsIgnoreCase(TRUE)) {
								System.out.println("CALLLLLLLLLLLLLL");
								triggerCommunication(alertBean, crCommentsBean, commConfig, timeZone, callMessage, true);
							}
							if(crCommentsBean.getSmsProcessed()!=null && !crCommentsBean.getSmsProcessed().equals(YES)
									&& alertBean.getSmsFlag()!=null && alertBean.getSmsFlag().equalsIgnoreCase(TRUE)) {
								System.out.println("SMSSSSSSSSSSSSSS");
								triggerCommunication(alertBean, crCommentsBean, commConfig, timeZone, callMessage, false);
							}
							if(crCommentsBean.getEmailProcessed()!=null && !crCommentsBean.getEmailProcessed().equals(YES)
									&& alertBean.getEmailFlag()!=null && alertBean.getEmailFlag().equalsIgnoreCase(TRUE)) {
								recipientsList.add(alertBean.getEmail());
							}
							if(crCommentsBean.getTeamsProcessed()!=null && !crCommentsBean.getTeamsProcessed().equals(YES)
									&& alertBean.getTeamsFlag()!=null && alertBean.getTeamsFlag().equalsIgnoreCase(TRUE)) {
								teamsChannel = alertBean.getTeamsChannel();
							}
						}
						if(recipientsList.size()>0) {
							boolean status = SendMail.sendMail(crCommentsBean, mapConfig, recipientsList);
							if(status) {
								criticalAlertDAOImpl.updateCriticalIncidentComments(EMAIL_PROCESSED, crCommentsBean.getCommentId());
							}
						}
						System.out.println("teamsChannel " + teamsChannel);
						if(teamsChannel!=null && !teamsChannel.equals("")) {
							TeamsIntegrator teamsIntegrator = new TeamsIntegrator();
							String teamsMsg;
							Map<String, String> valuesMap = new HashMap<>();
							valuesMap.put("IncidentNumber", crCommentsBean.getIncidentId());
							StrSubstitutor sub = new StrSubstitutor(valuesMap);
							teamsMsg = sub.replace(callMessage);
							teamsMsg = teamsMsg + crCommentsBean.getComments();
							int responseCode = teamsIntegrator.sendMessageToChannel(teamsChannel, teamsMsg);
							System.out.println("responseCode from Teams" + responseCode);
							if(responseCode == SUCCESS_CODE){
								criticalAlertDAOImpl.updateCriticalIncidentComments(TEAMS_PROCESSED, crCommentsBean.getCommentId());
							}
						}
						if(crCommentsBean.getServiceNowProcessed()!=null && !crCommentsBean.getServiceNowProcessed().equals(YES)
								&& crCommentsBean.getServiceNowFlag()!=null && crCommentsBean.getServiceNowFlag().equalsIgnoreCase(TRUE)) {
							ServiceNowIntegrator serviceNowIntegrator = new ServiceNowIntegrator();
							String snowHost = mapConfig.get("snow_mulesoft_incident_host");
							String snowUsr = mapConfig.get("snowUser");
							String snowPwd = mapConfig.get("snowPwd");
							String snowUrl = mapConfig.get("snow_mulesoft_incident_update");

							int statusCode = serviceNowIntegrator.updateIncComments(snowHost, snowUsr, snowPwd, snowUrl, crCommentsBean.getIncidentId(), crCommentsBean.getComments());
							if(statusCode == SUCCESS_CODE){
								criticalAlertDAOImpl.updateCriticalIncidentComments(SNOW_PROCESSED, crCommentsBean.getCommentId());
							}
						}
					}
				}
			}

		}catch(Exception e){

			logger.error("Exception in getCriticalIncidentList in handleCriticalIncUpdateAlert : " + e);
		}
	}

	private void triggerCommunication(CriticalUpdateConfigBean alertBean, CriticalUpdateCommentsBean crCommentsBean, Map<String, String> commConfig,
			String timeZone, String callMessage, boolean isCall) {

		CallAlertStatusBean alertStatusBean = null;

		Map<String, String> commMap = null, valuesMap = null;

		StrSubstitutor sub = null;

		try {

			logger.info("Multi Call Alert , Incident: "+crCommentsBean.getIncidentId()+" Assignment Group: "+alertBean.getAssignmentGroup()+
			        " AlertId : "+ alertBean.getAlertId()+
			        " Call number : "+alertBean.getCallNumber());
			logger.info("Multi Call Alert , Incident: "+ callMessage );
			alertStatusBean = new CallAlertStatusBean();
			valuesMap = new HashMap<>();

			valuesMap.put("IncidentNumber", crCommentsBean.getIncidentId());
			sub = new StrSubstitutor(valuesMap);

			alertStatusBean.setIncidentNo(crCommentsBean.getIncidentId());
			alertStatusBean.setAlertId(alertBean.getAlertId());
			alertStatusBean.setCallNumber(alertBean.getCallNumber());
			alertStatusBean.setAssignmentGroup(alertBean.getAssignmentGroup());
			alertStatusBean.setCallTime(Utility.getCurrentDatetime(timeZone));
			alertStatusBean.setCommChannel(CALL);
			alertStatusBean.setCriteriaDtl(alertBean.getPriority());
			alertStatusBean.setResourceId(alertBean.getResourceId());

			if(isCall){

				commConfig.put("callmsg", sub.replace(callMessage));

				commConfig.put("to_number", alertBean.getCallNumber());

				commMap = MakeCall.Makecall(commConfig);
				if (commMap != null) {

					alertStatusBean.setCallSID(commMap.get("sid"));
					criticalAlertDAOImpl.insertCallCommStatus(alertStatusBean, crCommentsBean.getIncidentId());
					criticalAlertDAOImpl.updateCriticalIncidentComments(CALL_PROCESSED, crCommentsBean.getCommentId());
				}
			}else {

				commConfig.put("text", sub.replace(callMessage));
				commConfig.put("to_number_SMS", alertBean.getCallNumber());

				commMap = SendSMS.SendSMSMsg(commConfig);

				if (commMap != null) {

					alertStatusBean.setCallSID(commMap.get("sid"));
				}
				criticalAlertDAOImpl.updateCriticalIncidentComments(SMS_PROCESSED, crCommentsBean.getCommentId());
			}


		} catch (Exception e) {

			logger.error("Exception in makeCall method of CallAlertManagerBizImpl  : " + e);
		}
	}
}
