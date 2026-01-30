package com.myalert.biz;


import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.DateFormat;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.text.StrSubstitutor;
import org.apache.log4j.Logger;

import com.google.common.io.Files;
import com.myalert.DAOImpl.EmailAlertDAOImpl;
import com.myalert.model.AlertCallStatusLog;
import com.myalert.model.AlertConfiguration;
import com.myalert.model.AlertHistoryLog;
import com.myalert.model.AlertLog;
import com.myalert.model.AlertLookup;
import com.myalert.model.CommunicationAPIConfig;
import com.myalert.utils.Configurations;
import com.myalert.utils.MakeCall;
import com.myalert.utils.MyAlertBizConstants;
import com.myalert.utils.SendSMS;
import com.myalert.utils.Utility;

public class OutlookPluginMailAlertBizManagerImpl extends MyAlertBizConstants implements EmailProcessorService {

	private final static Logger logger = Logger.getLogger(OutlookPluginMailAlertBizManagerImpl.class);

	EmailAlertDAOImpl emailAlertDAOImpl;


	@Override
	public void processEmailAlerts() {
		List<AlertLog> alertLogList = null;

		List<AlertConfiguration> configList = null, configListByKey = null;

		Map resultMap = null;
		Map<String, String> mapConfig = null, commConfig = null;
		Map<Integer, List<AlertConfiguration>> alertConfigMap = null;

		CommunicationAPIConfig apiConfig = null;
		AlertConfiguration alertConfig = null, alertConfiguration = null;

		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		DateFormat timeFormat = new SimpleDateFormat("HH:mm");

		Date commFromTime = null, commToTime = null, currentDate = null, currentTimepart = null, alertLoggedTime = null;
		String timeZone = "", callMessage = "", currentTime = "", currentTimeString = "";

		int searchIndex = 0, timeDifference = 0;

		boolean smsTriggeredAlready = false;

		try {

			emailAlertDAOImpl = new EmailAlertDAOImpl();
			commConfig = new HashMap<>();

			mapConfig = Configurations.GetConfig();

			if (mapConfig != null) {

				timeZone = mapConfig.get("snowTimeZone");
				callMessage = mapConfig.get("alertCallMsg");
			}

			processAlertData(timeZone);

			alertLogList = emailAlertDAOImpl.getUnAttendedAlerts();

			if (!alertLogList.isEmpty()) {

				resultMap = emailAlertDAOImpl.getAlertConfigurations();

				configList = (List) resultMap.get("list");
				alertConfigMap = (Map) resultMap.get("map");

				Collections.sort(configList);

				if (!configList.isEmpty()) {

					apiConfig = Configurations.getCommunicationAPIConfig();
					commConfig.put("callstatus", "true");
					commConfig.put("ACCOUNT_SID", apiConfig.getCallAccountSID());
					commConfig.put("AUTH_TOKEN", apiConfig.getAuthToken());
					commConfig.put("from_number", apiConfig.getCallFromNumber());
					commConfig.put("callurl", apiConfig.getCallUrl());
					commConfig.put("ACCOUNT_SID_SMS", apiConfig.getCallAccountSID());
					commConfig.put("AUTH_TOKEN_SMS", apiConfig.getAuthToken());
					commConfig.put("from_number_SMS", apiConfig.getCallFromNumber());

					currentTime = Utility.getCurrentDatetime(timeZone);
					currentDate = dateFormat.parse(currentTime);
					currentTimeString = timeFormat.format(dateFormat.parse(currentTime));
					currentTimepart = timeFormat.parse(currentTimeString);

					alertConfig = new AlertConfiguration();

					for (AlertLog alertLog : alertLogList) {

						alertLoggedTime = dateFormat.parse(alertLog.getLoggedAt());
						timeDifference = Utility.getDifferenceInMinutes(alertLoggedTime, currentDate);

						alertConfig.setAlertTypeID(alertLog.getAlertTypeID());
						alertConfig.setStartMinutes(timeDifference);

						searchIndex = Collections.binarySearch(configList, alertConfig);

						if (searchIndex >= 0) {

							alertConfiguration = configList.get(searchIndex);

							configListByKey = alertConfigMap.get(alertConfiguration.getAlertTypeID());

							if (configListByKey != null) {

								for (AlertConfiguration config : configListByKey) {

									if (config.getCommStartTime() != null) {

										commFromTime = timeFormat.parse(config.getCommStartTime());
									}

									if (config.getCommEndTime() != null) {

										commToTime = timeFormat.parse(config.getCommEndTime());
									}

									if (commFromTime != null && commToTime != null
											&& ((currentTimepart.after(commFromTime)
													|| currentTimepart.compareTo(commFromTime) == 0)
													&& (currentTimepart.before(commToTime)
															|| currentTimepart.compareTo(commToTime) == 0))) {

										if (config.getCommChannel().equalsIgnoreCase(BOTH)
												|| config.getCommChannel().equalsIgnoreCase(CALL)) {

											triggerCommunication(config, alertLog, commConfig, timeZone, callMessage,
													true);
										}

										if (config.getCommChannel().equalsIgnoreCase(BOTH)
												|| config.getCommChannel().equalsIgnoreCase(SMS)) {

											smsTriggeredAlready = emailAlertDAOImpl
													.getSMSStatusDetails(alertLog.getAlertID(), config.getLevelID());

											if (!smsTriggeredAlready) {

												triggerCommunication(config, alertLog, commConfig, timeZone,
														callMessage, false);
											}
										}
									}
								}
							}
						}
					}
				}
			}

		} catch (Exception e) {

			logger.error("Exception in processEmailAlerts method of EmailAlertBizManagerImpl : " + e);
		}

	}

	public void processAlertData(String timeZone) {

		AlertLookup alertLookup = null, lookup = null;
		AlertLog alertLog = null;
		AlertHistoryLog alertHistoryLog = null;

		Map<String, String> mapConfig = new HashMap<>();

		List<AlertLookup> lookupList = null;

		List<AlertLog> alertLogList = null;
		List<AlertHistoryLog> alertHistoryLogList = null;

		String emailFolder = "", archiveFolder = "", mailsubjectregex = "", fileLine = "", alertDescription = "",
				currentTime = "";

		File sourceFolder = null, destinationFolder = null, sourceFile = null, targetFile = null;

		File[] files = null;

		InputStream inputStream = null;

		InputStreamReader inputStreamReader = null;

		BufferedReader bufferedReader = null;

		Pattern regexPattern = null;

		Matcher matcher = null;

		int noOfRegexGroups = 0, index = 0;

		try {

			alertLookup = new AlertLookup();
			lookupList = emailAlertDAOImpl.getAlertLookupList();
			Collections.sort(lookupList);

			mapConfig = Configurations.GetConfig();
			emailFolder = MessageFormat.format(mapConfig.get("emailfolder"), System.getProperty("user.home"));
			archiveFolder = MessageFormat.format(mapConfig.get("archivefolder"),
					System.getProperty("user.home"));
			sourceFolder = new File(emailFolder);
			destinationFolder = new File(archiveFolder);
			logger.info("getEmailData->Datetime - " + new Date());
			mailsubjectregex = mapConfig.get("mailsubjectregex");

			regexPattern = Pattern.compile(mailsubjectregex, Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

			if (sourceFolder.exists()) {

				files = sourceFolder.listFiles();

				alertLogList = new ArrayList<>();
				alertHistoryLogList = new ArrayList<>();

				if (timeZone != null) {

					currentTime = Utility.getCurrentDatetime(timeZone);
				} else {

					currentTime = Utility.getCurrentDatetime();
				}

				for (File fileEntry : files) {

					try {

						sourceFile = new File(fileEntry.getPath());
						targetFile = new File(
								destinationFolder + "\\" + mapConfig.get("archivedfile") + fileEntry.getName());

						inputStream = new FileInputStream(sourceFile);

						inputStreamReader = new InputStreamReader(inputStream, UTF_8);

						bufferedReader = new BufferedReader(inputStreamReader);

						while ((fileLine = bufferedReader.readLine()) != null) {

							matcher = regexPattern.matcher(fileLine);

							if (matcher.matches()) {

								if (matcher.group(descriptionKey) != null) {

									alertDescription = matcher.group(descriptionKey);

									alertLookup.setAlertDescription(alertDescription.trim());
									index = Collections.binarySearch(lookupList, alertLookup);

									alertDescription = StringUtils.replace(alertDescription, "'", "''");

									String alertId = "ALT-"+System.currentTimeMillis() +"";

									if (index >= 0) {

										lookup = lookupList.get(index);
										alertLog = new AlertLog();
										alertLog.setAlertID(alertId);
										alertLog.setAlertDescription(alertDescription);
										alertLog.setAlertTypeID(lookup.getAlertTypeID());
										alertLog.setLoggedAt(currentTime);

										alertLogList.add(alertLog);
									}

									alertHistoryLog = new AlertHistoryLog();
									alertHistoryLog.setAlertID(alertId);
									alertHistoryLog.setProcessType("OUTLOOK_PLUGIN");
									alertHistoryLog.setAlertDescription(alertDescription);
									alertHistoryLog.setLoggedAt(currentTime);

									alertHistoryLogList.add(alertHistoryLog);
								}

								break;
							}
							// noOfRegexGroups = matcher.groupCount();
							// for (int i = 0; i < noOfRegexGroups; i++) {

							// }
						}

						if (destinationFolder.exists()) {
							Files.copy(sourceFile, targetFile);
						}

						if (inputStreamReader != null) {

							inputStreamReader.close();
						}

						if (inputStream != null) {

							inputStream.close();
						}

						sourceFile.delete();

						emailAlertDAOImpl.insertAlertLogs(alertLogList);
						emailAlertDAOImpl.insertAlertHistoryLog(alertHistoryLogList);

					} catch (Exception ie) {

						logger.error("Exception while reading the text file : " + ie);
					} finally {

						if (bufferedReader != null) {

							bufferedReader.close();

						}

						if (inputStreamReader != null) {

							inputStreamReader.close();
						}

						if (inputStream != null) {

							inputStream.close();
						}
					}
				}
			}

		} catch (Exception e) {

			logger.error("Exception in processAlertData method of EmailAlertBizManagerImpl : " + e);
		}
	}

	@Override
	public void updateCallStatus() {

		CommunicationAPIConfig apiConfig = null;
		Map<String, String> maps = null, responseMap = null;

		EmailAlertDAOImpl emailAlertDAOImpl = null;

		List<AlertCallStatusLog> callStatusLogs = null;

		StringBuffer alertBuffer = null;
		String status = "", duration = "";

		try {

			emailAlertDAOImpl = new EmailAlertDAOImpl();
			maps = new HashMap<>();

			alertBuffer = new StringBuffer();

			apiConfig = Configurations.getCommunicationAPIConfig();

			maps.put("ACCOUNT_SID", apiConfig.getCallAccountSID());
			maps.put("AUTH_TOKEN", apiConfig.getAuthToken());
			maps.put("check", "true");

			callStatusLogs = emailAlertDAOImpl.getWaitingCalls();

			for (AlertCallStatusLog alertCallStatusLog : callStatusLogs) {

				maps.put("sid", alertCallStatusLog.getCallSID());

				responseMap = MakeCall.CheckCallStatus(maps);

				if (responseMap != null) {

					duration = responseMap.get(DURATION);
					status = responseMap.get(STATUS);

					if (status != null) {

						alertCallStatusLog.setCallStatus(status);

						if (status.equalsIgnoreCase(COMPLETED)) {

							if (alertBuffer.length() > 0) {

								alertBuffer.append(",");
							}
							alertBuffer.append("'" + alertCallStatusLog.getAlertID() + "'");
						}
					}
				}
			}

			if (!callStatusLogs.isEmpty()) {

				emailAlertDAOImpl.updateCallStatus(callStatusLogs);
			}

			if (alertBuffer.length() > 0) {

				emailAlertDAOImpl.updateCommProcessedStatus(alertBuffer.toString());
			}

		} catch (Exception e) {

			logger.error("Exception in updateCallStatus method of EmailAlertBizManagerImpl : " + e);
		}
	}

	private void triggerCommunication(AlertConfiguration alertConfiguration, AlertLog alertBean,
			Map<String, String> commConfig, String timeZone, String callMessage, boolean isCall) {

		AlertCallStatusLog alertStatusBean = null;

		Map<String, String> commMap = null, valuesMap = null;

		StrSubstitutor sub = null;

		try {

			logger.info("Multi Call Alert , Alert: " + alertBean.getAlertID() + " Alert Type ID: "
					+ alertConfiguration.getAlertTypeID() + " Level ID : " + alertConfiguration.getLevelID()
					+ " Call number : " + alertConfiguration.getCallNumber());

			alertStatusBean = new AlertCallStatusLog();
			valuesMap = new HashMap<>();

			valuesMap.put("AlertNumber", String.valueOf(alertConfiguration.getLevelID()));
			valuesMap.put("subject", alertBean.getAlertDescription());

			sub = new StrSubstitutor(valuesMap);

			alertStatusBean.setAlertID(alertBean.getAlertID());
			alertStatusBean.setAlertTypeID(alertBean.getAlertTypeID());
			alertStatusBean.setLevelID(alertConfiguration.getLevelID());
			alertStatusBean.setCallNumber(alertConfiguration.getCallNumber());
			// alertStatusBean.setAssignmentGroup(alertconfiguration.ge);
			alertStatusBean.setCallTime(Utility.getCurrentDatetime(timeZone));
			// alertStatusBean.setCriteriaDtl(alertBean.getPriority());
			alertStatusBean.setResourceId(alertBean.getResourceId());

			if (isCall) {

				commConfig.put("callmsg", sub.replace(callMessage));
				commConfig.put("to_number", alertConfiguration.getCallNumber());

				commMap = MakeCall.Makecall(commConfig);
				if (commMap != null) {
					alertStatusBean.setCallSID(commMap.get("sid"));
					emailAlertDAOImpl.insertCallStatusDetails(alertStatusBean);
				}
			} else {

				commConfig.put("text", sub.replace(callMessage));
				commConfig.put("to_number_SMS", alertConfiguration.getCallNumber());

				commMap = SendSMS.SendSMSMsg(commConfig);

				if (commMap != null) {
					alertStatusBean.setCallSID(commMap.get("sid"));
					if (alertConfiguration.getCommChannel().trim().equalsIgnoreCase(SMS)) {
						emailAlertDAOImpl.insertSMSStatusDetails(alertStatusBean, true);
					} else {
						emailAlertDAOImpl.insertSMSStatusDetails(alertStatusBean, false);
					}
				}
			}

		} catch (Exception e) {

			logger.error("Exception in makeCall method of CallAlertManagerBizImpl  : " + e);
		}
	}
}
