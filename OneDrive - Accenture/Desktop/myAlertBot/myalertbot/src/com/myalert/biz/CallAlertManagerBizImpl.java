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

import com.google.common.base.Strings;
import com.myalert.DAOImpl.BASDAssignmentGroupReplacementDAOImpl;
import com.myalert.DAOImpl.CallAlertDAOImpl;
import com.myalert.model.CallAlertBean;
import com.myalert.model.CallAlertStatusBean;
import com.myalert.model.CommunicationAPIConfig;
import com.myalert.model.DescriptionLookup;
import com.myalert.model.Incident;
import com.myalert.utils.Configurations;
import com.myalert.utils.MakeCall;
import com.myalert.utils.SendSMS;
import com.myalert.utils.Utility;

public class CallAlertManagerBizImpl extends com.myalert.utils.MyAlertBizConstants {

	private final static Logger logger = Logger.getLogger(CallAlertManagerBizImpl.class);

	private final static String DELIMITER = "_", CALL = "Call", REASSIGNED = "ReAssigned", LIST_NAME = "list",
			MAP_NAME = "map";


	private CallAlertDAOImpl callAlertDAOImpl = new CallAlertDAOImpl();

	public void handleMultiCallNumbers() {

		CallAlertBean callAlertBean = null, resultAlertBean = null;

		CommunicationAPIConfig apiConfig = null;

		Map<Object, Object> resultMap = null, reAssignmentMap = null;
		Map<String, List<CallAlertBean>> configMap = null, reAssignConfigMap = null;
		Map<String, String> commConfig = new HashMap<>();
		Map<String, String> mapConfig = null;
		List<CallAlertBean> alertList = null, alertListByKey = null, reAssignAlertList = null;

		List<Incident> incidentList = null;

		DateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		DateFormat timeFormat = new SimpleDateFormat("HH:mm");

		Date callFromTime = null, callToTime = null, currentDate = null, currentTimepart = null,
				ticketCreatedDate = null;

		String key = "", callMessage = "", timeZone = "", currentTime, currentTimeString, currentDateStr,
				defaultAssgGroup = "DEFAULT_ASSG_GROUP";
		DateTime currentDateTime, endDateTime;

		int index = 0, timeDifference = 0, dayOfWeek = 0;

//		boolean reAssignMatch = false;
		boolean reAssignMatch = false, smsAlreadySent = false;
		List<DescriptionLookup> descriptionLookupList = null;
		DescriptionLookup descriptionLookup = null;
		boolean isAllowedToMakeCall = false, timeMatch = false, dayMatch = false;
		int descriptionIndex;

		try {

			mapConfig = Configurations.GetConfig();
			if (mapConfig != null) {

				timeZone = mapConfig.get("snowTimeZone");
				callMessage = mapConfig.get("callMsg");
				defaultAssgGroup = mapConfig.get("defaultAssGroupName");
//					defaultAssgGroup  = "DEFAULT_ASSG_GROUP";
			}
			currentTime = Utility.getCurrentDatetime(timeZone);

			currentDate = dateTimeFormat.parse(currentTime);
			currentDateStr = dateFormat.format(dateTimeFormat.parse(currentTime));
			currentTimeString = timeFormat.format(dateTimeFormat.parse(currentTime));
			currentTimepart = timeFormat.parse(currentTimeString);

			currentDateTime = new DateTime(currentDate);

			resultMap = callAlertDAOImpl.getCallAlertConfig(false, currentDateStr);
			reAssignmentMap = callAlertDAOImpl.getCallAlertConfig(true, currentDateStr);

			if (resultMap.containsKey(LIST_NAME)) {

				alertList = (List) resultMap.get(LIST_NAME);
			}

			if (resultMap.containsKey(MAP_NAME)) {

				configMap = (Map) resultMap.get(MAP_NAME);
			}

			if (reAssignmentMap.containsKey(LIST_NAME)) {

				reAssignAlertList = (List) resultMap.get(LIST_NAME);
			}

			if (reAssignmentMap.containsKey(MAP_NAME)) {

				reAssignConfigMap = (Map) resultMap.get(MAP_NAME);
			}

			assert alertList != null;
			if (alertList.size() > 0) {

				incidentList = callAlertDAOImpl.getIncidentListForMultiCall();
				Collections.sort(alertList);

				assert reAssignAlertList != null;
				Collections.sort(reAssignAlertList);

				descriptionLookupList = callAlertDAOImpl.getDescription();
				Collections.sort(descriptionLookupList);

				apiConfig = Configurations.getCommunicationAPIConfig();
				commConfig.put("callstatus", "true");
				commConfig.put("ACCOUNT_SID", apiConfig.getCallAccountSID());
				commConfig.put("AUTH_TOKEN", apiConfig.getAuthToken());
				commConfig.put("from_number", apiConfig.getCallFromNumber());
				commConfig.put("callurl", apiConfig.getCallUrl());
				commConfig.put("ACCOUNT_SID_SMS", apiConfig.getCallAccountSID());
				commConfig.put("AUTH_TOKEN_SMS", apiConfig.getAuthToken());
				commConfig.put("from_number_SMS", apiConfig.getCallFromNumber());

				callAlertBean = new CallAlertBean();

				for (Incident incidentBean : incidentList) {

					//String resultFound = callAlertDAOImpl.getCallAlertStatusForPrimary(incidentBean.getNumber());
					// if assigned to is empty then dont trigger call

					String assignedTo = incidentBean.getAssigned_to();
					if(assignedTo!=null && !assignedTo.isEmpty()) {
						if (incidentBean.getAssignedGroup().equalsIgnoreCase(REPLACEMENT_ASSIGNMENT_GROUP)) {
							BASDAssignmentGroupReplacementDAOImpl basdAssignmentGroupReplacementDAO = new BASDAssignmentGroupReplacementDAOImpl();
							String newAssignmentGroup = basdAssignmentGroupReplacementDAO.getReplacementAssignmentGroup(
									incidentBean.getApplication(), incidentBean.getAssignedGroup());
							if (!Strings.isNullOrEmpty(newAssignmentGroup)) {
								incidentBean.setAssignedGroup(newAssignmentGroup);
							}
						}

						reAssignMatch = false;
						timeMatch = false;
						alertListByKey = null;

						ticketCreatedDate = dateTimeFormat.parse(incidentBean.getLogged_at());
						timeDifference = Utility.getDifferenceInMinutes(ticketCreatedDate, currentDate);

						callAlertBean.setAssignmentGroup(incidentBean.getAssignedGroup());
						callAlertBean.setPriority(incidentBean.getPriority());
						callAlertBean.setStartMinutes(timeDifference);
						callAlertBean.setApplication(incidentBean.getApplication());

						logger.info("Time in minutes: " + timeDifference + " for incident number : "
								+ incidentBean.getNumber());

						if (incidentBean.getOldIncidentState() != null
								&& incidentBean.getOldIncidentState().equalsIgnoreCase(REASSIGNED)
								&& reAssignAlertList.size() > 0) {

							index = Collections.binarySearch(reAssignAlertList, callAlertBean);
							if (index < 0 && callAlertBean.getApplication() != null
									&& !callAlertBean.getApplication().equalsIgnoreCase(DEFAULT)) {

								callAlertBean.setApplication(DEFAULT);
								index = Collections.binarySearch(reAssignAlertList, callAlertBean);
							}

							if (index >= 0) {

								logger.info("Reassignment scanario msg 2: Reassignment configuration found : "
										+ incidentBean.getNumber());

								resultAlertBean = reAssignAlertList.get(index);
								reAssignMatch = true;

								key = String.format("%s%s%s%s%s%s%d", resultAlertBean.getAssignmentGroup(), DELIMITER,
										resultAlertBean.getApplication(), DELIMITER, resultAlertBean.getPriority(),
										DELIMITER, resultAlertBean.getAlertId());

								alertListByKey = reAssignConfigMap.get(key);
							}
						}

						if (!reAssignMatch) {

							logger.info("Fresh incidents scenario:");
							index = Collections.binarySearch(alertList, callAlertBean);
							if (index < 0) {

								callAlertBean.setApplication(DEFAULT);
								index = Collections.binarySearch(alertList, callAlertBean);
							}

							if (index >= 0) {

								logger.info(
										"Fresh incidents scenario: Call configuration found : " + incidentBean.getNumber());

								resultAlertBean = alertList.get(index);

								key = String.format("%s%s%s%s%s%s%d", resultAlertBean.getAssignmentGroup(), DELIMITER,
										resultAlertBean.getApplication(), DELIMITER, resultAlertBean.getPriority(),
										DELIMITER, resultAlertBean.getAlertId());

								alertListByKey = configMap.get(key);
							}
						}

//						if(alertListByKey !=null){
	//
//							logger.info("LOOP>>: alertListByKey is not NULL");
//							for (CallAlertBean alertBean : alertListByKey) {
	//
//								isAllowedToMakeCall = true;
//								timeMatch = false;
//								dayMatch = false;
//								descriptionLookup = new DescriptionLookup();
	//
//								if (alertBean.getDescriptionLookupFlag()!=null && alertBean.getDescriptionLookupFlag().equalsIgnoreCase("Y")) {
//									descriptionLookup.setDescription(incidentBean.getShort_description());
//									descriptionIndex = Collections.binarySearch(descriptionLookupList, descriptionLookup);
	//
//									if (descriptionIndex == -1) {
//										isAllowedToMakeCall = false;
//									}
//								}
	//
//								if (isAllowedToMakeCall){
//
//									dayMatch = Utility.isDayInBetween(alertBean.getStartDay(), alertBean.getEndDay(), currentDateTime.getDayOfWeek());
//									timeMatch = Utility.isTimeInBetween(alertBean.getCallStartTime(),alertBean.getCallEndTime(),currentTime);
//									if (dayMatch && timeMatch){
	//
//										logger.info("LOOP>>: Triggering call for incident number : " + incidentBean.getNumber());
	//
//										makeCall(alertBean, incidentBean, commConfig, timeZone, callMessage);
//									}
	//
//								}
//							}
//						} //end of if

						if (alertListByKey != null) {
							//System.out.println("Inside calling " + alertListByKey.size());
							logger.info("Fresh incidents scenario: Call configuration found : " + incidentBean.getNumber() + ", Size of Call config " + alertListByKey.size());
							if(alertListByKey.size()>0) {
								//CallAlertBean alertBean = alertListByKey.get(0);
								for (CallAlertBean alertBean : alertListByKey) {

									/*
									 * if(alertBean.getCallStartTime() !=null){
									 *
									 * callFromTime = timeFormat.parse(alertBean.getCallStartTime()); }
									 *
									 * if(alertBean.getCallEndTime() !=null){
									 *
									 * callToTime = timeFormat.parse(alertBean.getCallEndTime()); }
									 *
									 * logger.info("currentTimepart : "+currentTimepart);
									 *
									 * if(callToTime!=null && callToTime.before(callFromTime)){
									 *
									 * endDateTime = new DateTime(callToTime); callToTime =
									 * endDateTime.plusDays(1).toDate(); }
									 */

									/*
									 * if(callFromTime !=null && callToTime !=null &&
									 * ((currentTimepart.after(callFromTime) ||
									 * currentTimepart.compareTo(callFromTime)==0) &&
									 * (currentTimepart.before(callToTime) ||
									 * currentTimepart.compareTo(callToTime)==0))){
									 */

									if(alertBean.getAlertId()==1) {
										logger.info("Get Primary resource Phone number for incident number : " + incidentBean.getNumber() + ", " + alertBean.getAlertId());
										String resourceId = callAlertDAOImpl.getResourceIdByNumber(incidentBean.getNumber());
										logger.info("Get resourceId for incident number : " + incidentBean.getNumber() + ", " + alertBean.getAlertId() + ", resourceId " + resourceId);
										String phoneNumber = "";
										if(resourceId!=null && !resourceId.equals("")) {
											phoneNumber = callAlertDAOImpl.getResourcePhoneNumber(resourceId);
										} else {
											phoneNumber = callAlertDAOImpl.getResourcePhoneNumber(incidentBean.getAssigned_to());
										}
										alertBean.setCallNumber(phoneNumber);
										logger.info("Get Primary resource Phone number for incident number : " + incidentBean.getNumber() + ", " + alertBean.getAlertId() + ", phoneNumber="+phoneNumber);
									}

									if (Utility.isTimeInBetween(alertBean.getCallStartTime(), alertBean.getCallEndTime(),
											currentTime)) {

										logger.info("Triggering call for incident number : " + incidentBean.getNumber());

										if ((alertBean.getCommChannel() != null
												&& alertBean.getCommChannel().equalsIgnoreCase(BOTH))
												|| (alertBean.getCommChannel() != null
														&& alertBean.getCommChannel().equalsIgnoreCase(CALL))) {

											triggerCommunication(alertBean, incidentBean, commConfig, timeZone, callMessage,
													true);
										}

										if ((alertBean.getCommChannel() != null
												&& alertBean.getCommChannel().equalsIgnoreCase(BOTH))
												|| (alertBean.getCommChannel() != null
														&& alertBean.getCommChannel().equalsIgnoreCase(SMS))) {

											smsAlreadySent = callAlertDAOImpl.isSMSSentAlready(incidentBean,
													alertBean.getAlertId(), alertBean.getCallNumber());

											if (!smsAlreadySent) {

												triggerCommunication(alertBean, incidentBean, commConfig, timeZone, callMessage,
														false);
											}
										}

									}
								}
							}
						} // if end

					}
				}
			}
		} catch (Exception e) {
			logger.error("Exception in handleMultiCallNumbers() method of CallAlertManagerBizImpl : "
					+ e.getLocalizedMessage(), e);
		}
	}

	private void makeCall(CallAlertBean alertBean, Incident incident, Map<String, String> commConfig, String timeZone,
			String callMessage) {

		CallAlertStatusBean alertStatusBean = null;

		Map<String, String> callMap = null, valuesMap = null;

		StrSubstitutor sub = null;

		try {

			logger.info("Multi Call Alert , Incident: " + incident.getNumber() + " Assignment Group: "
					+ alertBean.getAssignmentGroup() + " AlertId : " + alertBean.getAlertId() + " Call number : "
					+ alertBean.getCallNumber());
			alertStatusBean = new CallAlertStatusBean();
			valuesMap = new HashMap<>();

			valuesMap.put("severity", incident.getPriority());
			valuesMap.put("IncidentNumber", incident.getNumber());
			valuesMap.put("AssignmentGroup", incident.getAssignedGroup().replace("&", "&amp;"));

			sub = new StrSubstitutor(valuesMap);

			commConfig.put("callmsg", sub.replace(callMessage));

			commConfig.put("to_number", alertBean.getCallNumber());

			alertStatusBean.setIncidentNo(incident.getNumber());
			alertStatusBean.setAlertId(alertBean.getAlertId());
			alertStatusBean.setCallNumber(alertBean.getCallNumber());
			alertStatusBean.setAssignmentGroup(alertBean.getAssignmentGroup());
			alertStatusBean.setCallTime(Utility.getCurrentDatetime(timeZone));
			alertStatusBean.setCommChannel(CALL);
			alertStatusBean.setCriteriaDtl(alertBean.getPriority());
			alertStatusBean.setResourceId(alertBean.getResourceId());
			callMap = MakeCall.Makecall(commConfig);
			if (callMap != null) {
				alertStatusBean.setCallSID(callMap.get("sid"));
				callAlertDAOImpl.insertCallCommStatus(alertStatusBean);
			}

		} catch (Exception e) {

			logger.error("Exception in makeCall method of CallAlertManagerBizImpl  : " + e.getMessage(), e);
		}
	}

	private void triggerCommunication(CallAlertBean alertBean, Incident incident, Map<String, String> commConfig,
			String timeZone, String callMessage, boolean isCall) {

		CallAlertStatusBean alertStatusBean = null;

		Map<String, String> commMap = null, valuesMap = null;

		StrSubstitutor sub = null;

		try {

			logger.info("Multi Call Alert , Incident: " + incident.getNumber() + " Assignment Group: "
					+ alertBean.getAssignmentGroup() + " AlertId : " + alertBean.getAlertId() + " Call number : "
					+ alertBean.getCallNumber());
			alertStatusBean = new CallAlertStatusBean();
			valuesMap = new HashMap<>();

//			valuesMap.put("serverity", incident.getPriority());
//			// valuesMap.put("level", outputMap.get("serverityLevel"));
//
//			valuesMap.put("IncidentNumber", incident.getNumber());

			valuesMap.put("severity", incident.getPriority());
			valuesMap.put("IncidentNumber", incident.getNumber());
			valuesMap.put("AssignmentGroup", incident.getAssignedGroup().replace("&", "&amp;"));
			sub = new StrSubstitutor(valuesMap);

			alertStatusBean.setIncidentNo(incident.getNumber());
			alertStatusBean.setAlertId(alertBean.getAlertId());
			alertStatusBean.setCallNumber(alertBean.getCallNumber());
			alertStatusBean.setAssignmentGroup(alertBean.getAssignmentGroup());
			alertStatusBean.setCallTime(Utility.getCurrentDatetime(timeZone));
			alertStatusBean.setCommChannel(CALL);
			alertStatusBean.setCriteriaDtl(alertBean.getPriority());
			alertStatusBean.setResourceId(alertBean.getResourceId());

			if (isCall) {

				commConfig.put("callmsg", sub.replace(callMessage));

				commConfig.put("to_number", alertBean.getCallNumber());

				commMap = MakeCall.Makecall(commConfig);
				if (commMap != null) {

					alertStatusBean.setCallSID(commMap.get("sid"));
					callAlertDAOImpl.insertCallCommStatus(alertStatusBean);
				}
			} else {

				commConfig.put("text", sub.replace(callMessage));
				commConfig.put("to_number_SMS", alertBean.getCallNumber());

				commConfig.put("severity", incident.getPriority());
				commConfig.put("IncidentNumber", incident.getNumber());
				commConfig.put("AssignmentGroup", incident.getAssignedGroup().replace("&", "&amp;"));

				commMap = SendSMS.SendSMSMsg(commConfig);

				if (commMap != null) {

					alertStatusBean.setCallSID(commMap.get("sid"));
					callAlertDAOImpl.insertSMSCommStatus(alertStatusBean);
				}
			}

		} catch (Exception e) {

			logger.error("Exception in makeCall method of CallAlertManagerBizImpl  : " + e);
		}
	}

	public void callForCommentsNotification(List<Incident> incidentList) {
		CallAlertBean callAlertBean = null, resultAlertBean = null;

		CommunicationAPIConfig apiConfig = null;

		Map<Object, Object> resultMap = null, reAssignmentMap = null;
		Map<String, List<CallAlertBean>> configMap = null, reAssignConfigMap = null;
		Map<String, String> commConfig = new HashMap<>();
		Map<String, String> mapConfig = null;
		List<CallAlertBean> alertList = null, alertListByKey = null, reAssignAlertList = null;

		DateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		DateFormat timeFormat = new SimpleDateFormat("HH:mm");

		Date callFromTime = null, callToTime = null, currentDate = null, currentTimepart = null,
				ticketCreatedDate = null;

		String key = "", callMessage = "", timeZone = "", currentTime, currentTimeString, currentDateStr,
				defaultAssgGroup = "DEFAULT_ASSG_GROUP";
		DateTime currentDateTime, endDateTime;

		int index = 0, timeDifference = 0, dayOfWeek = 0;

		boolean reAssignMatch = false, smsAlreadySent = false;
		List<DescriptionLookup> descriptionLookupList = null;
		try {

			mapConfig = Configurations.GetConfig();
			if (mapConfig != null) {

				timeZone = mapConfig.get("snowTimeZone");
				callMessage = mapConfig.get("callMsg");
				defaultAssgGroup = mapConfig.get("defaultAssGroupName");
			}
			currentTime = Utility.getCurrentDatetime(timeZone);

			currentDate = dateTimeFormat.parse(currentTime);
			currentDateStr = dateFormat.format(dateTimeFormat.parse(currentTime));
			currentTimeString = timeFormat.format(dateTimeFormat.parse(currentTime));
			currentTimepart = timeFormat.parse(currentTimeString);

			currentDateTime = new DateTime(currentDate);

			resultMap = callAlertDAOImpl.getCallAlertConfig(false, currentDateStr);

			if (resultMap.containsKey(LIST_NAME)) {

				alertList = (List) resultMap.get(LIST_NAME);
			}

			if (resultMap.containsKey(MAP_NAME)) {

				configMap = (Map) resultMap.get(MAP_NAME);
			}

			assert alertList != null;
			if (alertList.size() > 0) {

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

				callAlertBean = new CallAlertBean();

				for (Incident incidentBean : incidentList) {
					alertListByKey = null;

					ticketCreatedDate = dateTimeFormat.parse(incidentBean.getLogged_at());
					timeDifference = Utility.getDifferenceInMinutes(ticketCreatedDate, currentDate);

					callAlertBean.setAssignmentGroup(incidentBean.getAssignedGroup());
					callAlertBean.setPriority(incidentBean.getPriority());
					callAlertBean.setStartMinutes(timeDifference);
					callAlertBean.setApplication(incidentBean.getApplication());

					logger.info("Time in minutes: " + timeDifference + " for incident number : "
							+ incidentBean.getNumber());

					logger.info("Fresh incidents scenario:");
					index = Collections.binarySearch(alertList, callAlertBean);
					if (index < 0) {

						callAlertBean.setApplication(DEFAULT);
						index = Collections.binarySearch(alertList, callAlertBean);
					}

					if (index >= 0) {

						logger.info("Fresh incidents scenario: Call configuration found : " + incidentBean.getNumber());

						resultAlertBean = alertList.get(index);

						key = String.format("%s%s%s%s%s%s%d", resultAlertBean.getAssignmentGroup(), DELIMITER,
								resultAlertBean.getApplication(), DELIMITER, resultAlertBean.getPriority(), DELIMITER,
								resultAlertBean.getAlertId());

						alertListByKey = configMap.get(key);
					}

					if (alertListByKey != null) {

						for (CallAlertBean alertBean : alertListByKey) {

							if (Utility.isTimeInBetween(alertBean.getCallStartTime(), alertBean.getCallEndTime(),
									currentTime)) {

								logger.info("Triggering call for incident number : " + incidentBean.getNumber());

								if ((alertBean.getCommChannel() != null
										&& alertBean.getCommChannel().equalsIgnoreCase(BOTH))
										|| (alertBean.getCommChannel() != null
												&& alertBean.getCommChannel().equalsIgnoreCase(CALL))) {

									triggerCommunication(alertBean, incidentBean, commConfig, timeZone, callMessage,
											true);
								}

								if ((alertBean.getCommChannel() != null
										&& alertBean.getCommChannel().equalsIgnoreCase(BOTH))
										|| (alertBean.getCommChannel() != null
												&& alertBean.getCommChannel().equalsIgnoreCase(SMS))) {

									smsAlreadySent = callAlertDAOImpl.isSMSSentAlready(incidentBean,
											alertBean.getAlertId(), alertBean.getCallNumber());

									if (!smsAlreadySent) {

										triggerCommunication(alertBean, incidentBean, commConfig, timeZone, callMessage,
												false);
									}
								}

							}
						}

					} // if end
				}
			}
		} catch (Exception e) {
			logger.error("Exception in handleMultiCallNumbers() method of CallAlertManagerBizImpl : "
					+ e.getLocalizedMessage(), e);
		}


	}



}
