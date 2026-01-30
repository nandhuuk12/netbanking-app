package com.myalert.biz;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.text.StrSubstitutor;
import org.apache.log4j.Logger;
import org.joda.time.DateTime;

import com.myalert.DAOImpl.IncidentDAOImpl;
import com.myalert.DAOImpl.SLAAlertDAOImpl;
import com.myalert.model.CommunicationAPIConfig;
import com.myalert.model.Incident;
import com.myalert.model.SLAAlertBean;
import com.myalert.model.SLAAlertStautsBean;
import com.myalert.model.TicketSLA;
import com.myalert.utils.Configurations;
import com.myalert.utils.MakeCall;
import com.myalert.utils.MyAlertBizConstants;
import com.myalert.utils.SendSMS;
import com.myalert.utils.Utility;

public class ResponseSLABizManagerImpl extends MyAlertBizConstants{

	private static Logger logger= Logger.getLogger(ResponseSLABizManagerImpl.class);

	private final static String P1="P1",P2="P2",P3 = "P3",COMPLETED_STATUS="completed",DELIMITER = "_",CALL = "Call",BOTH="BOTH";

	public static void processSLACallForNewIncidents(Map<String,TicketSLA> slaMap){

		IncidentDAOImpl incidentDAOImpl = null;
		SLAAlertDAOImpl slaAlertDAOImpl = null;

		SLAAlertBean slaAlertBean = null, resultAlertBean = null;
		SLAAlertStautsBean alertStatusBean = null;
		CommunicationAPIConfig apiConfig = null;

		List<Incident> incidentList = null;
		Map<Object,Object> resultMap = null;
		Map<String,List<SLAAlertBean>> configMap = null;
		Map <String, String> commConfig = new HashMap<>();
		Map<String, String> mapConfig =null;

		List<SLAAlertBean> alertList = null, alertListByKey =  null;
		List<SLAAlertStautsBean> alertStatusList = null;

		StringBuffer priorityBuf = new StringBuffer();

		String key = "", currentTime = "",timeZone = "",callMessage = "", priorities = "", currentTimeString = "", currentDateStr = "";

		Date currentDate = null, ticketCreatedDate = null,callFromTime = null,callToTime =null, currentTimepart = null;

		DateTime currentDateTime = null,endDateTime = null;

		DateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		DateFormat timeFormat = new SimpleDateFormat("HH:mm");

		int timeDifference = 0, index = 0, statusIndex = 0;

		boolean callEligible = false,smsAlreadySent = false;

		try{

			slaAlertDAOImpl = new SLAAlertDAOImpl();
			incidentDAOImpl = new IncidentDAOImpl();
			slaAlertBean = new SLAAlertBean();
			alertStatusBean = new SLAAlertStautsBean();

			/*for(Entry<String, TicketSLA> entry : slaMap.entrySet()){

				priorityBuf.append("'"+entry.getKey()+"',");
			}

			if(priorityBuf.length() < 0){

				priorityBuf.append("'"+P1+"','"+P2+"',");
			}

			priorities = priorityBuf.toString().substring(0,priorityBuf.toString().lastIndexOf(","));*/

			incidentList = incidentDAOImpl.getUnAssignedIncidents();

			if(incidentList.size() > 0){

				mapConfig = Configurations.GetConfig();

				if(mapConfig!=null){

					timeZone = mapConfig.get("snowTimeZone");
					callMessage  = mapConfig.get("res_slacallmsg");
				}

				currentTime  = Utility.getCurrentDatetime(timeZone);
				currentDate = dateTimeFormat.parse(currentTime);
				currentDateStr = dateFormat.format(currentDate);
				currentTimeString = timeFormat.format(currentDate);
			    currentTimepart = timeFormat.parse(currentTimeString);

			    currentDateTime = new DateTime(currentDate);

				resultMap = slaAlertDAOImpl.getResponseSLAAlertConfig(currentDateStr);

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

				for(Incident incidentBean : incidentList){

					slaAlertBean.setAssignmentGroup(incidentBean.getAssignedGroup());
					slaAlertBean.setPriority(incidentBean.getPriority());
					slaAlertBean.setApplication(incidentBean.getApplication());
					slaAlertBean.setStartDay(currentDateTime.getDayOfWeek());

					ticketCreatedDate = dateTimeFormat.parse(incidentBean.getLogged_at());

					timeDifference = Utility.getDifferenceInMinutes(ticketCreatedDate, currentDate);

	                slaAlertBean.setStartMinutes(timeDifference);

					index = Collections.binarySearch(alertList, slaAlertBean);

					if(index < 0 && slaAlertBean.getApplication()!=null &&
					   !slaAlertBean.getApplication().equalsIgnoreCase(DEFAULT)){

						slaAlertBean.setApplication(DEFAULT);
						index = Collections.binarySearch(alertList, slaAlertBean);
					}

					logger.info("SLA Response Alert , Incident: "+incidentBean.getNumber()+" Assignment Group : "+ incidentBean.getAssignedGroup()+" Diff : "+timeDifference+
							     " Sla details index : "+ index);

					if(index >=0){

						resultAlertBean = alertList.get(index);

						key = String.format("%s%s%s%s%s%s%d%s%d%s%d", resultAlertBean.getAssignmentGroup(), DELIMITER,resultAlertBean.getApplication(),
		                		DELIMITER,resultAlertBean.getPriority(), DELIMITER, resultAlertBean.getAlertId(), DELIMITER,
		                		resultAlertBean.getStartDay(), DELIMITER, resultAlertBean.getEndDay());

						alertListByKey  = configMap.get(key);

						for(SLAAlertBean alertBean : alertListByKey){

							callEligible = true;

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
							  (!(currentTimepart.after(callFromTime) || currentTimepart.compareTo(callFromTime)==0) &&
							    (currentTimepart.before(callToTime) || currentTimepart.compareTo(callToTime)==0))){

								callEligible = false;
							}

							logger.info("SLA Response Alert , Incident: "+incidentBean.getNumber()+" callFromTime : "+ callFromTime+" callToTime : "+callToTime+
								     " currentTimepart : "+ currentTimepart + "Call eligible : "+ callEligible);

							if(callEligible){

								alertStatusList = slaAlertDAOImpl.getResponseSLAAlertStatus(incidentBean.getNumber(),alertBean.getAssignmentGroup(),
                                        alertBean.getPriority(),alertBean.getAlertId());


								if(alertStatusList.size() > 0){

									Collections.sort(alertStatusList);

									alertStatusBean.setIncidentNo(incidentBean.getNumber());
									alertStatusBean.setAssignmentGroup(alertBean.getAssignmentGroup());
									alertStatusBean.setCriteriaDtl(alertBean.getPriority());
									alertStatusBean.setAlertId(alertBean.getAlertId());
									alertStatusBean.setCallNumber(alertBean.getCallNumber());
									alertStatusBean.setCallStatus(COMPLETED_STATUS);
									statusIndex = Collections.binarySearch(alertStatusList, alertStatusBean);
								}

								logger.info("SLA Response Alert , Incident: "+incidentBean.getNumber()+" Assignment Group: "+alertBean.getAssignmentGroup()+
									        " AlertId : "+ alertBean.getAlertId()+
									        " Call number : "+alertBean.getCallNumber()+" sla status size : "+alertStatusList.size()+
									        " sla status index : "+ statusIndex);

								if((alertBean.getEnabled().equalsIgnoreCase("Y")) &&
									(alertStatusList.size() == 0 || statusIndex < 0 )){

									if(alertBean.getCommChannel()!=null &&
									   (alertBean.getCommChannel().equalsIgnoreCase(BOTH)|| alertBean.getCommChannel().equalsIgnoreCase(CALL))){

										triggerCommunication(alertBean,incidentBean.getNumber(),commConfig,slaAlertDAOImpl,timeDifference,timeZone,callMessage,true);
									}

									if(alertBean.getCommChannel()!=null &&
									   (alertBean.getCommChannel().equalsIgnoreCase(BOTH)|| alertBean.getCommChannel().equalsIgnoreCase("SMS"))){

										smsAlreadySent = slaAlertDAOImpl.getResponseSLASMSAlertStatus(incidentBean.getNumber(), alertBean.getAlertId(), alertBean.getCallNumber(),
												                                                      incidentBean.getLogged_at());

										if(!smsAlreadySent){

											triggerCommunication(alertBean,incidentBean.getNumber(),commConfig,slaAlertDAOImpl,timeDifference,timeZone,callMessage,false);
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

			logger.error("Exception in processSLACallForNewIncidents method of ResponseSLABizManagerImpl : "+ e);
		}
	}

	private static void triggerCommunication(SLAAlertBean alertBean, String incidentNumber,Map<String,String> commConfig,
            					 SLAAlertDAOImpl slaAlertDAOImpl,int timeDifference, String timeZone,String callMessage, boolean isCall){

		SLAAlertStautsBean alertStatusBean = null;

		Map<String, String> commMap = null,valuesMap=null;

		StrSubstitutor sub = null;

		try{

			alertStatusBean = new SLAAlertStautsBean();

			valuesMap = new HashMap<>();
			valuesMap.put("AlertNumber", String.valueOf(alertBean.getAlertId()));
			valuesMap.put("Severity", alertBean.getPriority());
			valuesMap.put("IncidentNumber", incidentNumber);
			valuesMap.put("AssignmentGroup", alertBean.getAssignmentGroup());
			valuesMap.put("Hour", String.valueOf(timeDifference/60));
			valuesMap.put("Minutes", String.valueOf(timeDifference%60));

			sub = new StrSubstitutor(valuesMap);

			alertStatusBean.setIncidentNo(incidentNumber);
			alertStatusBean.setAlertId(alertBean.getAlertId());
			alertStatusBean.setCallNumber(alertBean.getCallNumber());
			alertStatusBean.setAssignmentGroup(alertBean.getAssignmentGroup());
			alertStatusBean.setCallTime(Utility.getCurrentDatetime(timeZone));
			alertStatusBean.setCommChannel(CALL);
			alertStatusBean.setCriteriaDtl(alertBean.getPriority());

			if(isCall){

				if(callMessage!=null){

					commConfig.put("callmsg", sub.replace(callMessage));
				}

				commConfig.put("to_number", alertBean.getCallNumber());

				commMap = MakeCall.Makecall(commConfig);

				if(commMap!=null){

					alertStatusBean.setCallSID(commMap.get("sid"));
					slaAlertDAOImpl.insertResponseSLACommStatus(alertStatusBean);
				}
			}else{

				commConfig.put("text", sub.replace(callMessage));
				commConfig.put("to_number_SMS", alertBean.getCallNumber());

				commMap = SendSMS.SendSMSMsg(commConfig);

				if (commMap != null) {

					alertStatusBean.setCallSID(commMap.get("sid"));
					alertStatusBean.setSmsNumber(alertBean.getCallNumber());
					slaAlertDAOImpl.insertResponseSLASMSCommStatus(alertStatusBean);
				}
			}

		}catch(Exception e){

			logger.error("Exception in makeCall method of ResponseSLABizManagerImpl : "+ e);
		}
	}

	public static void updateResponseSLAAlertStatus(){

		SLAAlertDAOImpl slaAlertDAOImpl = null;

		try{

			slaAlertDAOImpl = new SLAAlertDAOImpl();
			slaAlertDAOImpl.updateResponseSLAAlertStatus();

		}catch(Exception e){

			logger.error("Exception in updateResponseSLAAlertStatus method of ResponseSLABizManagerImpl : "+ e);
		}
	}
}