package com.myalert.biz;

import java.net.URI;
import java.net.URISyntaxException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.text.StrSubstitutor;
import org.apache.log4j.Logger;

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

import microsoft.exchange.webservices.data.core.ExchangeService;
import microsoft.exchange.webservices.data.core.PropertySet;
import microsoft.exchange.webservices.data.core.enumeration.misc.ExchangeVersion;
import microsoft.exchange.webservices.data.core.enumeration.property.WellKnownFolderName;
import microsoft.exchange.webservices.data.core.service.folder.Folder;
import microsoft.exchange.webservices.data.core.service.item.EmailMessage;
import microsoft.exchange.webservices.data.core.service.item.Item;
import microsoft.exchange.webservices.data.core.service.schema.FolderSchema;
import microsoft.exchange.webservices.data.core.service.schema.ItemSchema;
import microsoft.exchange.webservices.data.credential.ExchangeCredentials;
import microsoft.exchange.webservices.data.credential.WebCredentials;
import microsoft.exchange.webservices.data.search.FindFoldersResults;
import microsoft.exchange.webservices.data.search.FindItemsResults;
import microsoft.exchange.webservices.data.search.FolderView;
import microsoft.exchange.webservices.data.search.ItemView;
import microsoft.exchange.webservices.data.search.filter.SearchFilter;

public class EWSMailAlertBizManagerImpl extends MyAlertBizConstants implements EmailProcessorService {

	private final static Logger logger = Logger.getLogger(EWSMailAlertBizManagerImpl.class);

	EmailAlertDAOImpl emailAlertDAOImpl;

	@Override
	public void processEmailAlerts() {
		List<AlertLog> alertLogList = null;

		List<AlertConfiguration> configList = null, configListByKey = null;

		Map resultMap = null;
		Map<String, String> mapConfig = null, commConfig = null;
		Map<String, List<AlertConfiguration>> alertConfigMap = null;

		CommunicationAPIConfig apiConfig = null;
		AlertConfiguration alertConfig = null, alertConfiguration = null;

		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		DateFormat timeFormat = new SimpleDateFormat("HH:mm");

		Date commFromTime = null, commToTime = null, currentDate = null, currentTimepart = null, alertLoggedTime = null;
		String timeZone = "", callMessage = "", currentTime = "", currentTimeString = "", key = "";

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

			processEWSAlertData(timeZone);

			alertLogList = emailAlertDAOImpl.getUnAttendedAlerts();

			//System.out.println("AlertLogList Size -->"+alertLogList.size());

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

						//System.out.println("alertLog alert Id -->"+alertLog.getAlertID());

						alertLoggedTime = dateFormat.parse(alertLog.getLoggedAt());
						timeDifference = Utility.getDifferenceInMinutes(alertLoggedTime, currentDate);

						alertConfig.setAlertTypeID(alertLog.getAlertTypeID());
						alertConfig.setStartMinutes(timeDifference);

						searchIndex = Collections.binarySearch(configList, alertConfig);

						if (searchIndex >= 0) {

							alertConfiguration = configList.get(searchIndex);

							key = alertConfiguration.getAlertTypeID()+"_"+alertConfiguration.getLevelID();

							configListByKey = alertConfigMap.get(key);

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

	public void processEWSAlertData(String timeZone) {

		AlertLookup alertLookup = null, lookup = null;
		AlertHistoryLog alertHistoryLog = null;
		AlertLog alertLog = null;

		Map<String, String> mapConfig = new HashMap<>();

		List<AlertLookup> lookupList = null;

		List<AlertLog> alertLogList = null;
		List<AlertHistoryLog> alertHistoryLogList = null;

		String mailsubjectregex = "", alertDescription = "", currentTime = "", lastProcessedTime = "";

		SimpleDateFormat df = null;

		Date lastReceivedTime = null;
		Pattern regexPattern = null;
		Matcher matcher = null;
		int index = 0;

		boolean firstExec = false;

		try {

			mapConfig = Configurations.GetConfig();
			alertLogList = new ArrayList<>();
			alertHistoryLogList = new ArrayList<>();
			df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			df.setTimeZone(TimeZone.getTimeZone(timeZone));

			lastProcessedTime = emailAlertDAOImpl.getAlertLastProcessedTime("EWS");

			if (lastProcessedTime == null || lastProcessedTime.equalsIgnoreCase("")) {

				firstExec = true;
				lastProcessedTime = Utility.getCurrentDatetime(timeZone);
			}

			if(!firstExec){

				currentTime = Utility.getCurrentDatetime(timeZone);
			}else{

				currentTime = lastProcessedTime;
			}

			lastReceivedTime = df.parse(lastProcessedTime);

			ExchangeService email_ews = getExchangeDetails(mapConfig);

			logger.info("getEmailData->lastReceivedTime - " + lastReceivedTime);

			alertLookup = new AlertLookup();
			lookupList = emailAlertDAOImpl.getAlertLookupList();
			Collections.sort(lookupList);

			// logger.info("getEmailData->Datetime - " + new Date());

			mailsubjectregex = mapConfig.get("mailsubjectregex");

			regexPattern = Pattern.compile(mailsubjectregex, Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

			// System.out.println("regexPattern :" + regexPattern);

			FolderView fview = new FolderView(1);
			fview.setPropertySet(new PropertySet(FolderSchema.DisplayName, FolderSchema.Id));
			Folder msgF = Folder.bind(email_ews, WellKnownFolderName.MsgFolderRoot);
			FindFoldersResults res = msgF
					.findFolders(new SearchFilter.ContainsSubstring(FolderSchema.DisplayName, "alert_emails"), fview);

			logger.info("Results : " + res.getFolders().get(0));

			Folder alertFolder = res.getFolders().get(0);

			ItemView itemView = new ItemView(20);

			// Folder inbox = Folder.bind(service, WellKnownFolderName.Inbox);
			SearchFilter searchFilter = new SearchFilter.IsGreaterThan(ItemSchema.DateTimeReceived,
					lastReceivedTime);

			FindItemsResults<Item> results = email_ews.findItems(alertFolder.getId(), searchFilter, itemView);

			for (Item item : results) {
				Item itm = Item.bind(email_ews, item.getId(), PropertySet.FirstClassProperties);
				EmailMessage emailMessage = EmailMessage.bind(email_ews, itm.getId());

				if (timeZone != null) {
					currentTime = Utility.getCurrentDatetime(timeZone);
				} else {

					currentTime = Utility.getCurrentDatetime();
				}

				// System.out.println("Email Subject :" + emailMessage.getSubject().toString());
				matcher = regexPattern.matcher(emailMessage.getSubject().toString());

				System.out.println("Testing");

				if (matcher.matches()) {

					if (matcher.group(descriptionKey) != null) {

						alertDescription = matcher.group(descriptionKey);

						alertLookup.setAlertDescription(alertDescription.trim());
						index = Collections.binarySearch(lookupList, alertLookup);

						alertDescription = StringUtils.replace(alertDescription, "'", "''");

						String alertId = "ALT-" + System.currentTimeMillis() + "";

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
						alertHistoryLog.setProcessType("EWS");
						alertHistoryLog.setAlertDescription(alertDescription);
						alertHistoryLog.setLoggedAt(currentTime);

						alertHistoryLogList.add(alertHistoryLog);
					}
				}
			}

			emailAlertDAOImpl.insertAlertLogs(alertLogList);
			emailAlertDAOImpl.updateAlertLastProcessedTime("EWS", currentTime,firstExec);
			emailAlertDAOImpl.insertAlertHistoryLog(alertHistoryLogList);

		} catch (Exception ie) {
			ie.printStackTrace();
			logger.error("Exception while reading the text file : " + ie);
		} finally {

		}
	}

	private void triggerCommunication(AlertConfiguration alertConfiguration, AlertLog alertBean,
			Map<String, String> commConfig, String timeZone, String callMessage, boolean isCall) {

		AlertCallStatusLog alertStatusBean = null;

		Map<String, String> commMap = null, valuesMap = null;

		StrSubstitutor sub = null;

		boolean isSMS = false;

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

				if (alertConfiguration.getCommChannel().trim().equalsIgnoreCase(SMS)) {
					isSMS = true;
				}

				commConfig.put("text", sub.replace(callMessage));
				commConfig.put("to_number_SMS", alertConfiguration.getCallNumber());

				commMap = SendSMS.SendSMSMsg(commConfig);

				if (commMap != null) {
					alertStatusBean.setCallSID(commMap.get("sid"));
					emailAlertDAOImpl.insertSMSStatusDetails(alertStatusBean, isSMS);

				}
			}

		} catch (Exception e) {

			logger.error("Exception in makeCall method of CallAlertManagerBizImpl  : " + e);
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

	private ExchangeService getExchangeDetails(Map<String, String> maps) {
		ExchangeService service = null;
		try {
			service = new ExchangeService(ExchangeVersion.Exchange2010_SP2);
			ExchangeCredentials credentials = new WebCredentials(maps.get("ews_mail_user").trim(),
					maps.get("ews_mail_password").trim());
			service.setCredentials(credentials);
			service.setUrl(new URI(maps.get("ews_mail_uri").trim()));
		} catch (URISyntaxException syntax_ex) {
			logger.error("URISyntaxException In getExchangeDetails : " + syntax_ex);
		} catch (Exception e) {
			logger.error("Exception in getExchangeDetails : " + e);
		}
		return service;
	}
}
