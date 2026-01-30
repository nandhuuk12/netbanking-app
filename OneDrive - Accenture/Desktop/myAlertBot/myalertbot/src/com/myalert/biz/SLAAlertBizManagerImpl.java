package com.myalert.biz;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang3.text.StrSubstitutor;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myalert.DAOImpl.AutoAssignmentDAOImpl;
import com.myalert.DAOImpl.SLAAlertDAOImpl;
import com.myalert.model.AssignmentGroup;
import com.myalert.model.CommunicationAPIConfig;
import com.myalert.model.Incident;
import com.myalert.model.OpenIncidentsResponse;
import com.myalert.model.SLAAlertBean;
import com.myalert.model.SLAAlertCallStatusBean;
import com.myalert.model.SLAAlertStautsBean;
import com.myalert.model.SLAIncidentsRequest;
import com.myalert.model.TicketSLA;
import com.myalert.utils.Configurations;
import com.myalert.utils.IncidentComparator;
import com.myalert.utils.MakeCall;
import com.myalert.utils.MyAlertBizConstants;
import com.myalert.utils.SendSMS;
import com.myalert.utils.ServiceNow;
import com.myalert.utils.TeamsIntegrator;
import com.myalert.utils.Utility;

public class SLAAlertBizManagerImpl extends MyAlertBizConstants{

	private final static Logger logger = LoggerFactory.getLogger(SLAAlertBizManagerImpl.class);
	private final static String DELIMITER = "_", CALL = "Call";
	private final static int MAX_DIFF_MINUTES = 15;
	private final static String FAILED_STATUS="failed", COMPLETED_STATUS="completed", RINGING_STATUS="ringing", P1="P1",P2="P2",
			                    P3 = "P3",RED="R",AMBER="A",GREEN="G";

	public static void processSLAAlert(Map<String,TicketSLA> slaMap){

		SLAAlertDAOImpl slaAlertDAOImpl = new SLAAlertDAOImpl();
		SLAAlertBean slaAlertBean = null, resultAlertBean = null;
		SLAAlertStautsBean alertStatusBean = null;
		CommunicationAPIConfig apiConfig = null;
		TicketSLA ticketSLA = null;

		List<Incident> incidentList = null;
		Map<Object,Object> resultMap = null;
		Map<String,List<SLAAlertBean>> configMap = null;
		Map <String, String> commConfig = new HashMap<>();
		Map<String, String> mapConfig =null;

		List<SLAAlertBean> alertList = null, alertListByKey =  null;
		List<SLAAlertStautsBean> alertStatusList = null;

		StringBuffer priorityBuf = new StringBuffer();

		String key = "", currentTime = "",timeZone = "",callMessage = "", priorities = "", currentTimeString = "",currentDateStr = "";

		Date currentDate = null, ticketCreatedDate = null,callFromTime = null,callToTime =null, currentTimepart = null;

		DateTime currentDateTime = null,endDateTime = null;

		DateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		DateFormat timeFormat = new SimpleDateFormat("HH:mm");

		int timeDifference = 0, index = 0, statusIndex = 0;

		boolean callEligible = false, smsAlreadySent = false;

		try{

			logger.info("SLA Breach Alert Job Started");

			for(Entry<String, TicketSLA> entry : slaMap.entrySet()){

				priorityBuf.append("'"+entry.getKey()+"',");
			}

			if(priorityBuf.length() < 0){

				priorityBuf.append("'"+P1+"','"+P2+"','"+P3+"'");
			}

			priorities = priorityBuf.toString().substring(0,priorityBuf.toString().lastIndexOf(","));

			incidentList  = slaAlertDAOImpl.getIncidentList(priorities);

			if(incidentList.size() > 0){

				mapConfig = Configurations.GetConfig();

				if(mapConfig!=null){

					timeZone = mapConfig.get("snowTimeZone");
					callMessage  = mapConfig.get("slacallmsg");
				}

				currentTime  = Utility.getCurrentDatetime(timeZone);
				currentDate = dateTimeFormat.parse(currentTime);
				currentDateStr  = dateFormat.format(currentDate);
				currentTimeString = timeFormat.format(currentDate);
			    currentTimepart = timeFormat.parse(currentTimeString);

			    currentDateTime = new DateTime(currentDate);

				resultMap = slaAlertDAOImpl.getSLAAlertConfig(currentDateStr);

				if(resultMap.containsKey("list")){

					alertList = (List)resultMap.get("list");
				}

				if(resultMap.containsKey("map")){

					configMap = (Map)resultMap.get("map");
				}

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

				logger.info("SLA ALert Incident List : "+incidentList.size());

				slaAlertBean = new SLAAlertBean();

				for(Incident incidentBean : incidentList){

					slaAlertBean.setAssignmentGroup(incidentBean.getAssignedGroup());
					slaAlertBean.setPriority(incidentBean.getPriority());
					slaAlertBean.setApplication(incidentBean.getApplication());
					slaAlertBean.setStartDay(currentDateTime.getDayOfWeek());

					ticketCreatedDate = dateTimeFormat.parse(incidentBean.getOpened_at());

					if(incidentBean.getPriority().equalsIgnoreCase("4")){

						timeDifference = Utility.getP3MinutesDifference(ticketCreatedDate, currentDate);
					}else{

						timeDifference = Utility.getDifferenceInMinutes(ticketCreatedDate, currentDate);
					}

					slaAlertBean.setStartMinutes(timeDifference);

					index = Collections.binarySearch(alertList, slaAlertBean);

					if(index < 0 && slaAlertBean.getApplication()!=null &&
					   !slaAlertBean.getApplication().equalsIgnoreCase(DEFAULT)){

						slaAlertBean.setApplication(DEFAULT);
						index = Collections.binarySearch(alertList, slaAlertBean);
					}

					logger.info("SLA Alert , Incident: "+incidentBean.getNumber()+" Assignment Group : "+ incidentBean.getAssignedGroup()+" Diff : "+timeDifference+
							     " Sla details index : "+ index);

					if(index >=0){

						resultAlertBean = alertList.get(index);

						 key = String.format("%s%s%s%s%s%s%d%s%d%s%d", resultAlertBean.getAssignmentGroup(), DELIMITER,resultAlertBean.getApplication(),
			                		DELIMITER,resultAlertBean.getPriority(), DELIMITER, resultAlertBean.getAlertId(), DELIMITER,
			                		resultAlertBean.getStartDay(), DELIMITER, resultAlertBean.getEndDay());

						alertListByKey  = configMap.get(key);

						for(SLAAlertBean alertBean : alertListByKey){

							/*callEligible = true;

							if(alertBean.getCallStartTime() !=null){

								callFromTime = timeFormat.parse(alertBean.getCallStartTime());
							}

							if(alertBean.getCallEndTime() !=null){

								callToTime = timeFormat.parse(alertBean.getCallEndTime());
							}

							if(callToTime!=null && callToTime.before(callFromTime)){

								endDateTime = new DateTime(callToTime);
								callToTime = endDateTime.plusDays(1).toDate();
							}

							if(callFromTime !=null && callToTime !=null &&
							  (!((currentTimepart.after(callFromTime) || currentTimepart.compareTo(callFromTime)==0) &&
								 (currentTimepart.before(callToTime) || currentTimepart.compareTo(callToTime)==0)))){

								callEligible = false;
							}*/

							logger.info("SLA Alert , Incident: "+incidentBean.getNumber()+" callFromTime : "+ callFromTime+" callToTime : "+callToTime+
								     " currentTimepart : "+ currentTimepart + "Call eligible : "+ callEligible);

							//if(callEligible){
							if(Utility.isTimeInBetween(alertBean.getCallStartTime(),alertBean.getCallEndTime(),currentTime)){

								alertStatusList = slaAlertDAOImpl.getSLAAlertStatus(incidentBean.getNumber(),alertBean.getAssignmentGroup(),
                                        alertBean.getPriority(),alertBean.getAlertId());


								if(alertStatusList.size() > 0){

									Collections.sort(alertStatusList);
									alertStatusBean = new SLAAlertStautsBean();
									alertStatusBean.setIncidentNo(incidentBean.getNumber());
									alertStatusBean.setAssignmentGroup(alertBean.getAssignmentGroup());
									alertStatusBean.setCriteriaDtl(alertBean.getPriority());
									alertStatusBean.setAlertId(alertBean.getAlertId());
									alertStatusBean.setCallNumber(alertBean.getCallNumber());
									alertStatusBean.setCallStatus(COMPLETED_STATUS);
									statusIndex = Collections.binarySearch(alertStatusList, alertStatusBean);

									/*if(statusIndex < 0){

									alertStatusBean.setCallStatus(RINGING_STATUS);
									statusIndex = Collections.binarySearch(alertStatusList, alertStatusBean);
									}*/
								}

								logger.info("SLA Alert , Incident: "+incidentBean.getNumber()+" Assignment Group: "+alertBean.getAssignmentGroup()+
									        " AlertId : "+ alertBean.getAlertId()+
									        " Call number : "+alertBean.getCallNumber()+" sla status size : "+alertStatusList.size()+
									        " sla status index : "+ statusIndex);

								if((alertBean.getEnabled().equalsIgnoreCase("Y")) &&
									(alertStatusList.size() == 0 || statusIndex < 0 )){

									ticketSLA = slaMap.get(incidentBean.getPriority());

									if(alertBean.getCommChannel()!=null &&
									   (alertBean.getCommChannel().equalsIgnoreCase("BOTH") || alertBean.getCommChannel().equalsIgnoreCase(CALL))){

										triggerCommunication(alertBean,incidentBean.getNumber(),commConfig,slaAlertDAOImpl,timeDifference,timeZone,
												             callMessage,ticketSLA,true);
									}
									if(alertBean.getCommChannel()!=null &&
											   (alertBean.getCommChannel().equalsIgnoreCase("BOTH") || alertBean.getCommChannel().equalsIgnoreCase("SMS"))){

										smsAlreadySent = slaAlertDAOImpl.getSLASMSAlertStatus(incidentBean.getNumber(), alertBean.getAlertId(), alertBean.getCallNumber(),
												                                              incidentBean.getLogged_at());
										if(!smsAlreadySent){

											triggerCommunication(alertBean,incidentBean.getNumber(),commConfig,slaAlertDAOImpl,timeDifference,timeZone,
										             			 callMessage,ticketSLA,false);
										}

										/**** Teams integration Start ****/
										// will update in future
										/**** Teams integration End ****/
									}


								}
							}
						}
					}
				}
			}
		}catch(Exception e){

			logger.error("Exception in processSLAAlert method of SLAAlertBizManagerImpl  : "+ e);
		}
	}


	public  OpenIncidentsResponse getOpenIncidentList(SLAIncidentsRequest request){

		SLAAlertDAOImpl slaAlertDAOImpl = new SLAAlertDAOImpl();
		TicketSLA ticketSLA = null;
		AssignmentGroup group = null;

		List<Incident> incidentList = null;
		List<Incident> incidentLstOrg = new ArrayList<>();
		List<AssignmentGroup> groupList = null;
		Map<String, String> mapConfig =null;
		Map<String,TicketSLA> slaMap = null;
		List<Incident> callStatusSearchList = null;
		List<SLAAlertCallStatusBean> slaAlertCallSearchList = null;
		SLAAlertCallStatusBean slaAlertCallBean = null;
		OpenIncidentsResponse incidentRes = new OpenIncidentsResponse();
		StringBuffer priorityBuf = new StringBuffer();
		StringBuffer incidentBuffer = new StringBuffer();

		String currentTime = "",timeZone = "",priorities = "";

		Date currentDate = null, ticketCreatedDate = null;

		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		float redPercent,soundAlertPercent, amberPercent = 0;
		boolean triggerSoundAlert = false;

		int timeDifference = 0, hours = 0 , minutes = 0, remainingMinutes = 0, index = 0;
		int searchIndex = 0;


		try{
			slaMap=Configurations.getTicketSLA();

			for(Entry<String, TicketSLA> entry : slaMap.entrySet()){

				priorityBuf.append("'"+entry.getKey()+"',");
			}

			if(priorityBuf.length() < 0){

				priorityBuf.append("'"+P1+"','"+P2+"',");
			}

			priorities = priorityBuf.toString().substring(0,priorityBuf.toString().lastIndexOf(","));

			incidentList = slaAlertDAOImpl.getOpenIncidentListForView(request, priorities);

			groupList = Configurations.getAssignmentGroups();

			Collections.sort(groupList);
			group = new AssignmentGroup();

			for (Incident incident : incidentList) {
				incidentBuffer.append("'" + incident.getNumber() + "',");
			}
			if (incidentBuffer.length() > 0) {
				callStatusSearchList = slaAlertDAOImpl.getCallLevelDetails(
						incidentBuffer.toString().substring(0, incidentBuffer.toString().lastIndexOf(",")));
				Collections.sort(callStatusSearchList);
				slaAlertCallSearchList = slaAlertDAOImpl.getSLAAlertLevelDetails(
						incidentBuffer.toString().substring(0, incidentBuffer.toString().lastIndexOf(",")));
				Collections.sort(slaAlertCallSearchList);

			}

			if(incidentList.size() > 0){

				mapConfig = Configurations.GetConfig();
				timeZone = mapConfig.get("snowTimeZone");
				currentTime  = Utility.getCurrentDatetime(timeZone);
				currentDate = dateFormat.parse(currentTime);

				for(Incident incidentBean : incidentList){
					ticketSLA  = slaMap.get(incidentBean.getPriority());
					ticketCreatedDate = dateFormat.parse(incidentBean.getOpened_at());

					if(incidentBean.getPriority().equalsIgnoreCase(P3)){

						timeDifference = Utility.getP3MinutesDifference(ticketCreatedDate, currentDate);
					}else{

						timeDifference = Utility.getDifferenceInMinutes(ticketCreatedDate, currentDate);
					}

					hours = timeDifference/60;
					minutes = timeDifference%60;

					remainingMinutes = ticketSLA.getSlaMinutes() - timeDifference;

					incidentBean.setAgeingMinutes(timeDifference);
					incidentBean.setRemainingMinutes(remainingMinutes);
					incidentBean.setAgeing(hours +" hrs "+minutes+" mins");
					incidentBean.setRemainingTime((remainingMinutes/60)+" hrs "+(remainingMinutes%60)+" mins");

					redPercent = (float)ticketSLA.getRedPercent()/100;
					amberPercent = (float) ticketSLA.getAmberPercent()/100;
					if (remainingMinutes < 0  || (incidentBean.getPriority().equalsIgnoreCase(P3)
							&& timeDifference < amberPercent * ticketSLA.getSlaMinutes())) {

						continue;

					}
					if(timeDifference >= (amberPercent*ticketSLA.getSlaMinutes()) &&
					   timeDifference < (redPercent * ticketSLA.getSlaMinutes())){

						incidentBean.setRAGStatus(AMBER);
					}else if(timeDifference >= (redPercent *ticketSLA.getSlaMinutes())){

						incidentBean.setRAGStatus(RED);
					}else{

						incidentBean.setRAGStatus(GREEN);
					}

					group.setGroupName(incidentBean.getAssignedGroup());

					index = Collections.binarySearch(groupList, group);

					if(index >=0){

						incidentBean.setApplicationGroup(groupList.get(index).getApplicationGroup());
					}

					soundAlertPercent = (float) ticketSLA.getAlertThresholdPercent()/100;

					if(ticketSLA.getAlertThresholdPercent() > 0 &&
					   timeDifference >= (soundAlertPercent *ticketSLA.getSlaMinutes())){

						triggerSoundAlert = true;
					}

					//new changes done on 27-6-2018

					searchIndex = Collections.binarySearch(callStatusSearchList, incidentBean);
					if (searchIndex >= 0) {
						incidentBean.setNumberLevel(callStatusSearchList.get(searchIndex).getNumberLevel());
					}
					slaAlertCallBean = new SLAAlertCallStatusBean();
					slaAlertCallBean.setIncidentNo(incidentBean.getNumber());
					searchIndex = Collections.binarySearch(slaAlertCallSearchList, slaAlertCallBean);
					if (searchIndex >= 0) {
						incidentBean.setAlertId(slaAlertCallSearchList.get(searchIndex).getAlertId());
					} else{
						incidentBean.setAlertId("0");
					}

					//end
					incidentLstOrg.add(incidentBean);

				}

				Collections.sort(incidentLstOrg, new IncidentComparator());
				incidentRes.setIncidentList(incidentLstOrg);
				incidentRes.setAlertSound(triggerSoundAlert);
			}

		}catch(Exception e){

			logger.error("Exception in getOpenIncidentList method of SLAAlertBizManagerImpl  : "+ e);
		}
		return incidentRes;
	}

	private static void triggerTeamsMsg(SLAAlertBean alertBean, String incidentNumber,
			Map<String, String> commConfig, SLAAlertDAOImpl slaAlertDAOImpl, int timeDifference, String timeZone,
			String callMessage, TicketSLA ticketSLA, String teamsChannel) {


		Map<String, String> valuesMap = null;
		StrSubstitutor sub = null;
		int remainingMinutes = 0;

		try {

			remainingMinutes = ticketSLA.getSlaMinutes() - timeDifference;

			if (remainingMinutes < 0) {

				remainingMinutes = 0;
			}

			valuesMap = new HashMap<>();
			valuesMap.put("AlertNumber", String.valueOf(alertBean.getAlertId()));
			valuesMap.put("Serverity", alertBean.getPriority());
			valuesMap.put("IncidentNumber", incidentNumber);
			valuesMap.put("AssignmentGroup", alertBean.getAssignmentGroup());
			valuesMap.put("Hour", String.valueOf(timeDifference / 60));
			valuesMap.put("Minutes", String.valueOf(timeDifference % 60));
			valuesMap.put("RemHour", String.valueOf(remainingMinutes / 60));
			valuesMap.put("RemMinutes", String.valueOf(remainingMinutes % 60));

			sub = new StrSubstitutor(valuesMap);

			TeamsIntegrator teamsIntegrator = new TeamsIntegrator();
			int responseCode = teamsIntegrator.sendMessageToChannel(teamsChannel, sub.replace(callMessage));

		} catch (Exception e) {

			logger.error("Exception in triggerTeamsMsg method of SLAAlertBizManagerImpl  : " + e);
		}
	}

	private static void triggerCommunication(SLAAlertBean alertBean, String incidentNumber,Map<String,String> commConfig,
			                     SLAAlertDAOImpl slaAlertDAOImpl,int timeDifference, String timeZone,String callMessage,
			                     TicketSLA ticketSLA, boolean isCall){

		SLAAlertStautsBean alertStatusBean = null;

		Map<String, String> commMap = null,valuesMap=null;

		StrSubstitutor sub = null;

		int remainingMinutes = 0;

		boolean isSMS = false;

		try{

			alertStatusBean = new SLAAlertStautsBean();

			remainingMinutes = ticketSLA.getSlaMinutes() - timeDifference;

			if(remainingMinutes < 0){

				remainingMinutes = 0;
			}

			valuesMap = new HashMap<>();
			valuesMap.put("AlertNumber", String.valueOf(alertBean.getAlertId()));
			valuesMap.put("Severity", alertBean.getPriority());
			valuesMap.put("IncidentNumber", incidentNumber);
			valuesMap.put("AssignmentGroup", alertBean.getAssignmentGroup());
			valuesMap.put("Hour", String.valueOf(timeDifference/60));
			valuesMap.put("Minutes", String.valueOf(timeDifference%60));
			valuesMap.put("RemHour", String.valueOf(remainingMinutes/60));
			valuesMap.put("RemMinutes", String.valueOf(remainingMinutes%60));

			sub = new StrSubstitutor(valuesMap);

			alertStatusBean.setIncidentNo(incidentNumber);
			alertStatusBean.setAlertId(alertBean.getAlertId());
			alertStatusBean.setCallNumber(alertBean.getCallNumber());
			alertStatusBean.setAssignmentGroup(alertBean.getAssignmentGroup());
			alertStatusBean.setCallTime(Utility.getCurrentDatetime(timeZone));
			alertStatusBean.setCommChannel(CALL);
			alertStatusBean.setCriteriaDtl(alertBean.getPriority());
			alertStatusBean.setResourceId(alertBean.getResourceId());

			if(isCall){

				if(callMessage!=null){

					commConfig.put("callmsg", sub.replace(callMessage));
				}

				commConfig.put("to_number", alertBean.getCallNumber());

				commMap = MakeCall.Makecall(commConfig);

				if(commMap!=null){

					alertStatusBean.setCallSID(commMap.get("sid"));
					slaAlertDAOImpl.insertSLACommStatus(alertStatusBean);
				}
			}else{

				commConfig.put("text", sub.replace(callMessage));
				commConfig.put("to_number_SMS", alertBean.getCallNumber());

				commMap = SendSMS.SendSMSMsg(commConfig);

				if (commMap != null) {

					alertStatusBean.setCallSID(commMap.get("sid"));
					alertStatusBean.setSmsNumber(alertBean.getCallNumber());
					slaAlertDAOImpl.insertSLASMSCommStatus(alertStatusBean);
				}
			}

		}catch(Exception e){

			logger.error("Exception in makeCall method of SLAAlertBizManagerImpl  : "+ e);
		}
	}



	public static void processReAssignments(String snowFilterQuery){

		SLAAlertDAOImpl slaAlertDAOImpl = null;
		ServiceNow serviceNow = new ServiceNow();
		AutoAssignmentDAOImpl autoAssignmentDAOImpl = null;

		List<Incident> openIncidents = null, snowIncidents = null, reAssignedList = null;

		StringBuffer incidentBuffer = new StringBuffer();

		Map<String, String> mapConfig = new HashMap<>();

		int searchIndex = 0;

		String snowHost="",snowUsr="",snowPwd="",snowGetUrl="", timeZone="";

		try{

			autoAssignmentDAOImpl = new AutoAssignmentDAOImpl();
			reAssignedList = new ArrayList<>();

			mapConfig = Configurations.GetConfig();

			snowHost = mapConfig.get("snowHost");
			snowUsr = mapConfig.get("snowUser");
			snowPwd = mapConfig.get("snowPwd");
			snowGetUrl = mapConfig.get("snowUrlGet");

			//snowIncidents = serviceNow.getOpenSnowIncidents(snowHost, snowUsr, snowPwd,
				//	        snowGetUrl
					//		+ "?sysparm_display_value=true&sysparm_fields=number,sys_updated_on,incident_state,caller_id,assignment_group,"
						//	+ "cmdb_ci,priority,severity,description,opened_at,short_description,description,company,location,sys_id,correlation_id",
							// snowFilterQuery);


			slaAlertDAOImpl = new SLAAlertDAOImpl();

			openIncidents = slaAlertDAOImpl.getOpenIncidentList();

			Collections.sort(snowIncidents);

			for(Incident incident : openIncidents){

				searchIndex  = Collections.binarySearch(snowIncidents, incident);

				if(searchIndex < 0){

					incidentBuffer.append("'"+incident.getNumber()+"',");
					reAssignedList.add(incident);
				}
			}

			if(incidentBuffer.length() > 0){

				slaAlertDAOImpl.updateReAssignmentList(incidentBuffer.toString().substring(0,incidentBuffer.toString().lastIndexOf(",")));
			}

			if(reAssignedList.size() > 0){

				autoAssignmentDAOImpl.updateShiftTicketCount(reAssignedList,false);
			}
		}catch(Exception e){

			logger.error("Exception in updateReAssignmentList method of ReadSplunkBean : "+ e);
		}
	}

	public static void main(String args[]){

		try{

			SLAAlertBizManagerImpl slaAlertBizManagerImpl = new SLAAlertBizManagerImpl();
			//slaAlertBizManagerImpl.processSLAAlert();
		}catch(Exception e){

			logger.error("Exception is : "+ e);
		}
	}

	public static void processReAssignments(List<String> openSnowIncidents){

		SLAAlertDAOImpl slaAlertDAOImpl;
		AutoAssignmentDAOImpl autoAssignmentDAOImpl = null;

		List<Incident> openIncidents;
		final List<Incident> reAssignedList = new ArrayList<>();

		StringBuffer incidentBuffer = new StringBuffer();

		try{

			autoAssignmentDAOImpl = new AutoAssignmentDAOImpl();

			slaAlertDAOImpl = new SLAAlertDAOImpl();

			openIncidents = slaAlertDAOImpl.getOpenIncidentList();

			if (!openIncidents.isEmpty()) {

				openIncidents.forEach(inc -> {
					if (isNumberPresent(inc.getNumber(),openSnowIncidents)){
						incidentBuffer.append("'").append(inc.getNumber()).append("',");
						reAssignedList.add(inc);
					}
				});

			}
			if(incidentBuffer.length() > 0){
				slaAlertDAOImpl.updateReAssignmentList(incidentBuffer.toString().substring(0,incidentBuffer.toString().lastIndexOf(",")));
			}
			if(reAssignedList.size() > 0){

				autoAssignmentDAOImpl.updateShiftTicketCount(reAssignedList,false);
			}
		}catch(Exception e){
			logger.error("Exception in updateReAssignmentList method of ReadSplunkBean : "+ e);
		}
	}

	private static boolean isNumberPresent(String incident,List<String> openSnowIncidents){
		return openSnowIncidents.stream()
				.anyMatch(openIncident -> openIncident.equalsIgnoreCase(incident));
	}

}