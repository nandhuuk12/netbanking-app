package com.myalert.biz;

import java.io.StringWriter;
import java.net.URI;
import java.net.URISyntaxException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.text.StrSubstitutor;
import org.apache.log4j.Logger;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.Velocity;

import com.myalert.DAOImpl.EventNotificationDAOImpl;
import com.myalert.model.CommunicationAPIConfig;
import com.myalert.model.CriticalEventBean;
import com.myalert.model.CriticalEventCommentBean;
import com.myalert.model.CriticalEventStatusBean;
import com.myalert.model.EventDetailsBean;
import com.myalert.model.EventDetailsStatusBean;
import com.myalert.services.EventProcessorService;
import com.myalert.utils.Configurations;
import com.myalert.utils.MakeCall;
import com.myalert.utils.MyAlertBizConstants;
import com.myalert.utils.SendEmail;
import com.myalert.utils.SendSMS;
import com.myalert.utils.Utility;

import microsoft.exchange.webservices.data.core.ExchangeService;
import microsoft.exchange.webservices.data.core.enumeration.misc.ExchangeVersion;
import microsoft.exchange.webservices.data.credential.ExchangeCredentials;
import microsoft.exchange.webservices.data.credential.WebCredentials;

public class EventProcessorBizManagerImpl extends MyAlertBizConstants implements EventProcessorService{

	private final static Logger logger = Logger.getLogger(EventProcessorBizManagerImpl.class);
	EventNotificationDAOImpl eventNotificationDAOImpl;
	private static String status = "";

	@Override
	public void processEventDetails () {
		String timeZone, currentTime, currentDateStr, path,outageUpdateURL,outageMailSubject;
		Date currentDate;
		Map<String, String> mapConfig;
		DateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		try {

			mapConfig = Configurations.GetConfig();


			timeZone = mapConfig.get("snowTimeZone");
			path = mapConfig.get("eventMailTemplate");
			outageUpdateURL = mapConfig.get("outageUpdateFailoverServerUrl");
			outageMailSubject = mapConfig.get("OutageMailSubject");

			currentTime = Utility.getCurrentDatetime(timeZone);
			currentDate = dateTimeFormat.parse(currentTime);
			currentDateStr = dateFormat.format(currentDate);

			logger.info("currentDateStr" + currentDateStr);
			eventNotificationDAOImpl = new EventNotificationDAOImpl();
			List<EventDetailsBean> eventDetailList = eventNotificationDAOImpl.getEventDetails(currentDateStr);
			List<CriticalEventStatusBean> eventLogList;
			CriticalEventStatusBean criticalEventStatusBean;
			List<Long> eventIdList;

			if (!eventDetailList.isEmpty()) {
				logger.info("eventDetailList is not empty");
				eventIdList = new ArrayList<>();
				eventLogList = new ArrayList<>();

				for (EventDetailsBean bean : eventDetailList){
					criticalEventStatusBean = sendEmails(bean, path,outageUpdateURL,outageMailSubject);
					eventLogList.add(criticalEventStatusBean);
					if (YES.equals(criticalEventStatusBean.getEmailStatus())) {
						eventIdList.add(bean.getEventId());
					}
				}
				eventNotificationDAOImpl.updateEventDetails(eventIdList);
				eventNotificationDAOImpl.insertCriticalEvent(eventLogList, timeZone);
			}
			logger.info("processEventDetails ends");
		} catch (Exception e) {
			logger.error("Exception in fetchEventDetails method of EventProcessorBizManagerImpl : " + e);
		}

	}

	private ExchangeService getExchangeDetails(Map<String, String> maps) {
		ExchangeService service = null;
		try {
			service = new ExchangeService(ExchangeVersion.Exchange2010_SP2);
			ExchangeCredentials credentials = new WebCredentials(maps.get("ews_mail_event_user").trim(),
					maps.get("ews_mail_event_password").trim());
			service.setCredentials(credentials);
			service.setUrl(new URI(maps.get("ews_mail_uri").trim()));
		} catch (URISyntaxException syntax_ex) {
			logger.error("URISyntaxException In getExchangeDetails : " + syntax_ex);
		} catch (Exception e) {
			logger.error("Exception in getExchangeDetails : " + e);
		}
		return service;
	}

	private CriticalEventStatusBean sendEmails(EventDetailsBean eventDetailsBean, String fileName,String outageUpdateURL,String mailSubject) {
		boolean isSent;
		CriticalEventStatusBean criticalEventStatusBean = null;
		try {

			VelocityContext context = new VelocityContext();
			context.put("Name", "");
			context.put("url", outageUpdateURL+eventDetailsBean.getEventId());
			context.put("EventName", eventDetailsBean.getEventName());
			context.put("EventDescription", eventDetailsBean.getEventDescription());
			context.put("EventStartTime", eventDetailsBean.getEventStartTime());
			context.put("EventEndTime", eventDetailsBean.getEvetEndTime());
			StringWriter writer = new StringWriter();
			Velocity.evaluate(context, writer, "MessageName", fileName);

			criticalEventStatusBean = new CriticalEventStatusBean();

			List<String> recipientsLst = new ArrayList<>();
			recipientsLst.add(eventDetailsBean.getEmailId());
			SendEmail.sendMail(recipientsLst,mailSubject,writer.toString());
			isSent = true;
		} catch (Exception e) {
			logger.error("Exception in sendEmails : " + e);
			assert criticalEventStatusBean != null;
			criticalEventStatusBean.setComment(e.getMessage());
			isSent = false;
		}
		criticalEventStatusBean.setEventId(eventDetailsBean.getEventId());
		criticalEventStatusBean.setEmailStatus(isSent ? MyAlertBizConstants.YES : MyAlertBizConstants.NO);
		logger.info("Mail sent is " + isSent);
		return criticalEventStatusBean;
	}

	public void processEventComments() {

		logger.info("Inside processEventComments to make call or SMS");

		eventNotificationDAOImpl = new EventNotificationDAOImpl();
		Map<String, String> commConfig = new HashMap<>();
		CommunicationAPIConfig apiConfig;
		List<CriticalEventBean> eventDetailList = eventNotificationDAOImpl.getCriticalEventCommentDetails();
		String eventMessage;
		if (null != eventDetailList && !eventDetailList.isEmpty()) {
			logger.info("---eventDetailList is not emptys-----");
			apiConfig = Configurations.getCommunicationAPIConfig();
			commConfig.put("callstatus", "true");
			commConfig.put("ACCOUNT_SID", apiConfig.getCallAccountSID());
			commConfig.put("AUTH_TOKEN", apiConfig.getAuthToken());
			commConfig.put("from_number", apiConfig.getCallFromNumber());
			commConfig.put("callurl", apiConfig.getCallUrl());
			commConfig.put("ACCOUNT_SID_SMS", apiConfig.getCallAccountSID());
			commConfig.put("AUTH_TOKEN_SMS", apiConfig.getAuthToken());
			commConfig.put("from_number_SMS", apiConfig.getCallFromNumber());
			Map<String, String> mapConfig = Configurations.GetConfig();

			eventMessage = mapConfig.get("eventAlertMsg");
			CriticalEventCommentBean criticalEventComment;
			List<CriticalEventCommentBean> criticalEventCommentList = new ArrayList<>();
			for (CriticalEventBean eventDetails : eventDetailList) {
				criticalEventComment = triggerCommunication(eventDetails, commConfig, eventMessage);
				if (criticalEventComment.isFlagUpdated() && (criticalEventComment.getEmailProcessed() == 'Y'
						|| criticalEventComment.getSmsProcessed() == 'Y'
						|| criticalEventComment.getCallProcessed() == 'Y')) {
					criticalEventCommentList.add(criticalEventComment);
				}
			}
			eventNotificationDAOImpl.updateCriticalEventComments(criticalEventCommentList);
		}

		logger.info("----End processEventComments-----");
	}

	private CriticalEventCommentBean triggerCommunication(CriticalEventBean eventDetails,
														  Map<String, String> commConfig, String eventMessage) {
		StrSubstitutor sub;
		Map<String, String> commMap;
		CriticalEventCommentBean criticalEventComment = null;
		try {

			logger.info("Trigger Communication for comment ID" + eventDetails.getCommentid() + " EventID: "
					+ eventDetails.getEventid() + " EventName:" + eventDetails.getEventName());

			HashMap<String, String> valuesMap = new HashMap<>();
			valuesMap.put("eventName", eventDetails.getEventName());
			valuesMap.put("comment", eventDetails.getComments());
			sub = new StrSubstitutor(valuesMap);
			criticalEventComment = new CriticalEventCommentBean();
			criticalEventComment.setCommentid(eventDetails.getCommentid());
			criticalEventComment.setSmsProcessed(eventDetails.getSmsProcessed());
			criticalEventComment.setCallProcessed(eventDetails.getCallProcessed());
			criticalEventComment.setEmailProcessed(eventDetails.getEmailProcessed());
			criticalEventComment.setFlagUpdated(false);

			if (eventDetails.isCallFlag() && eventDetails.getCallProcessed() != 'Y') {
				commConfig.put("callmsg", sub.replace(eventMessage));
				commConfig.put("to_number", eventDetails.getCallnumber());
				commMap = MakeCall.Makecall(commConfig);
				if (commMap != null) {

					if (null != commMap.get("sid")) {
						criticalEventComment.setCallProcessed('Y');
						criticalEventComment.setFlagUpdated(true);
					}
				}
			}
			if (eventDetails.isSmsFlag() && eventDetails.getSmsProcessed() != 'Y') {

				commConfig.put("text", sub.replace(eventMessage));
				commConfig.put("to_number_SMS", eventDetails.getCallnumber());

				commMap = SendSMS.SendSMSMsg(commConfig);

				if (commMap != null) {

					if (null != commMap.get("sid")) {
						criticalEventComment.setSmsProcessed('Y');
						criticalEventComment.setFlagUpdated(true);
					}
				}
			}

			if (eventDetails.isEmailFlag() && eventDetails.getEmailProcessed() != 'Y') {
				List<String> receiversList = new java.util.ArrayList<>();
				receiversList.add(eventDetails.getEmail());
				SendEmail.sendMail(receiversList,"New comment has been added to existing outage event", eventMessage);
				criticalEventComment.setEmailProcessed('Y');
				criticalEventComment.setFlagUpdated(true);
			}

		} catch (Exception e) {
			logger.error("Exception in triggerCommunication for CriticalEventComment : " + e);
		}
		return criticalEventComment;
	}

	public void processDefaulterAlert() {

		logger.info("Inside processDefaulterAlert to make call or SMS");


		Map<String, String> mapConfig;
		try {

			mapConfig = Configurations.GetConfig();
			eventNotificationDAOImpl = new EventNotificationDAOImpl();
			List<EventDetailsBean> eventDetailList = eventNotificationDAOImpl.getEventDetails();

			Map<String, String> commConfig = new HashMap<>();
			CommunicationAPIConfig apiConfig;
			String eventMessage,eventMessageSms;
			if (null != eventDetailList && !eventDetailList.isEmpty()) {
				logger.info("---eventDetailList is not emptys-----");
				apiConfig = Configurations.getCommunicationAPIConfig();
				commConfig.put("callstatus", "true");
				commConfig.put("ACCOUNT_SID", apiConfig.getCallAccountSID());
				commConfig.put("AUTH_TOKEN", apiConfig.getAuthToken());
				commConfig.put("from_number", apiConfig.getCallFromNumber());
				//commConfig.put("callurl", apiConfig.getCallUrl());
				commConfig.put("ACCOUNT_SID_SMS", apiConfig.getCallAccountSID());
				commConfig.put("AUTH_TOKEN_SMS", apiConfig.getAuthToken());
				commConfig.put("from_number_SMS", apiConfig.getCallFromNumber());

				EventDetailsBean eventDetail;
				List<EventDetailsBean> eventDetailsBeanList = new ArrayList<>();
				String phoneCode=mapConfig.get("phoneCode");
				String twilioSpanishUrl=mapConfig.get("twilioSpanishUrl");
				eventMessage = mapConfig.get("eventAlertMsg");
				for (EventDetailsBean eventDetails : eventDetailList) {
					if (eventDetails.getCallNumber().startsWith(phoneCode)) {
						commConfig.put("callurl", twilioSpanishUrl);
						eventMessageSms = mapConfig.get("eventAlertMsgSpanish");
					}
					else {
						commConfig.put("callurl", apiConfig.getCallUrl());
						eventMessageSms = mapConfig.get("eventAlertMsg");
					}
					eventDetail = triggerCommunicationForDefaulter(eventDetails, commConfig, eventMessage,eventMessageSms);
					eventDetailsBeanList.add(eventDetail);
				}
				//eventNotificationDAOImpl.updateDefaulterAlertStatus(eventDetailsBeanList);
			}

			logger.info("----End processEventComments-----");
		} catch (Exception e) {
			logger.error("Exception in triggerCommunicationForDefaulter : " + e);
		}
	}

	private EventDetailsBean triggerCommunicationForDefaulter(EventDetailsBean eventDetails,
														  Map<String, String> commConfig, String eventMessage, String eventMessageSms) {
		StrSubstitutor sub;
		Map<String, String> commMap,mapConfig =null;
		EventDetailsBean eventDetailsBean = null;
		EventDetailsStatusBean eventDetailsStatusBean=null;
		String currentTime="",timeZone="";

		try {
			mapConfig = new HashMap<>();
			mapConfig = Configurations.GetConfig();
			timeZone  = mapConfig.get("snowTimeZone");
			if(timeZone!=null){

				currentTime = Utility.getCurrentDatetime(timeZone);
			}else{

				currentTime = Utility.getCurrentDatetime();
			}
			logger.info("currentTime" + currentTime);

			HashMap<String, String> valuesMap = new HashMap<>();
			sub = new StrSubstitutor(valuesMap);
			eventDetailsBean = new EventDetailsBean();
			eventDetailsBean.setEventId(eventDetails.getEventId());
			if ((eventDetails.getCommChannel().equalsIgnoreCase("BOTH")
					|| eventDetails.getCommChannel().equalsIgnoreCase("CALL"))) {
				eventDetailsStatusBean= new EventDetailsStatusBean();
				commConfig.put("callmsg", sub.replace(eventMessage));
				commConfig.put("to_number", eventDetails.getCallNumber());
				commMap = MakeCall.Makecall(commConfig);
				if (commMap != null) {

					if (null != commMap.get("sid")) {
						eventDetailsStatusBean.setEventId(eventDetails.getEventId());
						eventDetailsStatusBean.setCallNumber(eventDetails.getCallNumber());
						eventDetailsStatusBean.setCommChannel("CALL");
						eventDetailsStatusBean.setLoggedat(currentTime);
						eventDetailsStatusBean.setCallSid(commMap.get("sid"));
						//int count = eventDetails.getCallCount()+1;
						//eventDetailsBean.setCallCount(count);
						eventDetailsBean.setProcessed("Y");
						eventNotificationDAOImpl.updateEventStatus(eventDetailsStatusBean);
					}
				}
			}
			if ((eventDetails.getCommChannel().equalsIgnoreCase("BOTH")
					|| eventDetails.getCommChannel().equalsIgnoreCase("SMS"))
					&& eventDetails.getCallCount()<1) {
				eventDetailsStatusBean= new EventDetailsStatusBean();
				commConfig.put("text", sub.replace(eventMessageSms));
				commConfig.put("to_number_SMS", eventDetails.getCallNumber());

				commMap = SendSMS.SendSMSMsg(commConfig);

				if (commMap != null) {

					if (null != commMap.get("sid")) {
						eventDetailsStatusBean.setEventId(eventDetails.getEventId());
						eventDetailsStatusBean.setCallNumber(eventDetails.getCallNumber());
						eventDetailsStatusBean.setCommChannel("SMS");
						eventDetailsStatusBean.setLoggedat(currentTime);
						eventDetailsStatusBean.setSmsStatus("Completed");
						eventDetailsStatusBean.setSmsSid(commMap.get("sid"));
						eventNotificationDAOImpl.updateEventStatus(eventDetailsStatusBean);
					}
				}
			}

		} catch (Exception e) {
			logger.error("Exception in triggerCommunicationForDefaulter : " + e);
		}
		return eventDetailsBean;
	}

	public void updateCallStatus() {
		eventNotificationDAOImpl = new EventNotificationDAOImpl();
		eventNotificationDAOImpl.updateCallStatus();
	}


}
