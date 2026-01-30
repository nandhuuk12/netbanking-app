package com.myalert.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myalert.DAOImpl.CallAlertDAOImpl;
import com.myalert.model.CallAlertStatusBean;
import com.twilio.sdk.TwilioRestClient;
import com.twilio.sdk.TwilioRestException;
import com.twilio.sdk.resource.factory.MessageFactory;
import com.twilio.sdk.resource.instance.Message;

public class SendSMS {
	private static Map<String, String> localmap = new HashMap<>();

	private final static Logger logger = LoggerFactory.getLogger(SendSMS.class);

	public static Map<String, String> SendSMSMsg(Map<String, String> maps) {
		System.out.println("Inside SendSMS");
		logger.debug("Inside SendSMSMsg " + maps.get("text"));
		TwilioRestClient client = new TwilioRestClient(maps.get("ACCOUNT_SID_SMS"), maps.get("AUTH_TOKEN_SMS"));

		List<NameValuePair> params = new ArrayList<>();
		params.add(new BasicNameValuePair("To", maps.get("to_number_SMS")));
		params.add(new BasicNameValuePair("From", maps.get("from_number_SMS")));
		params.add(new BasicNameValuePair("Body", maps.get("text")));
		MessageFactory messageFactory = client.getAccount().getMessageFactory();
		Message message;
		try {
			message = messageFactory.create(params);
			System.out.println(message.getSid());
			HashMap<String, String> smsMap = new HashMap<>();
			smsMap.put("sid", message.getSid());
			return smsMap;
		} catch (TwilioRestException e) {
			e.printStackTrace();
		}

		return null;
	}
	public static Map<String, String> SendSMSMsgStaticGroup(Map<String, String> maps) {
		System.out.println("Inside SendSMS");

		//String smsMsg = "Hello "+maps.get("memberName")+" ! A new priority "+maps.get("severity")+" incident "+maps.get("IncidentNumber")+
			//	" is assigned to "+ "domain:- "+maps.get("domain");
		logger.debug("Inside SendSMSMsgStaticGroup " + maps.get("IncidentNumber"));
		String smsMsg = "Hello! A new priority "+maps.get("severity")+" incident "+maps.get("IncidentNumber")+
					" is assigned to "+ "domain:- "+maps.get("domain") + ". Thank you! / MyAlertBOT / Dingle Transformation /";
		logger.debug("Inside SendSMSMsgStaticGroup " + smsMsg);
		TwilioRestClient client = new TwilioRestClient(maps.get("ACCOUNT_SID_SMS"), maps.get("AUTH_TOKEN_SMS"));

		List<NameValuePair> params = new ArrayList<>();
		params.add(new BasicNameValuePair("To", maps.get("to_number_SMS")));
		params.add(new BasicNameValuePair("From", maps.get("from_number_SMS")));
		params.add(new BasicNameValuePair("Body", smsMsg));
		MessageFactory messageFactory = client.getAccount().getMessageFactory();
		Message message;
		try {
			message = messageFactory.create(params);
			System.out.println(message.getSid());
			HashMap<String, String> smsMap = new HashMap<>();
			smsMap.put("sid", message.getSid());

			CallAlertStatusBean alertStatusBean = new CallAlertStatusBean();
			alertStatusBean.setIncidentNo(maps.get("IncidentNumber"));
			alertStatusBean.setAlertId(1);
			alertStatusBean.setCallNumber(maps.get("to_number_SMS"));
			alertStatusBean.setAssignmentGroup(maps.get("assignedGroup"));
			alertStatusBean.setCallTime(Utility.getCurrentDatetime("CET"));
			alertStatusBean.setCommChannel("sms");
			alertStatusBean.setCriteriaDtl(maps.get("severity"));
			alertStatusBean.setCallSID(message.getSid());
			new CallAlertDAOImpl().insertStaticGroupSMSCommStatus(alertStatusBean);
			return smsMap;
		} catch (TwilioRestException e) {
			e.printStackTrace();
			logger.error(e.getMessage());
		}
		logger.debug("End SendSMSMsgStaticGroup " + maps.get("IncidentNumber"));
		return null;
	}

	public static Map<String, String> sendInitailSMSMsg(Map<String, String> maps, int alertId) {
		System.out.println("Inside SendSMS");

		logger.debug("Inside SendSMSMsgStaticGroup " + maps.get("IncidentNumber"));
		String smsMsg = "Hello! A new priority "+maps.get("severity")+" incident "+maps.get("IncidentNumber")+
					" is assigned to "+ "domain:- "+maps.get("domain") + ". Thank you! / MyAlertBOT / Dingle Transformation /";
		logger.debug("Inside SendSMSMsgStaticGroup " + smsMsg);
		TwilioRestClient client = new TwilioRestClient(maps.get("ACCOUNT_SID_SMS"), maps.get("AUTH_TOKEN_SMS"));

		List<NameValuePair> params = new ArrayList<>();
		params.add(new BasicNameValuePair("To", maps.get("to_number_SMS")));
		params.add(new BasicNameValuePair("From", maps.get("from_number_SMS")));
		params.add(new BasicNameValuePair("Body", smsMsg));
		MessageFactory messageFactory = client.getAccount().getMessageFactory();
		Message message;
		try {
			message = messageFactory.create(params);
			System.out.println(message.getSid());
			HashMap<String, String> smsMap = new HashMap<>();
			smsMap.put("sid", message.getSid());

			CallAlertStatusBean alertStatusBean = new CallAlertStatusBean();
			alertStatusBean.setIncidentNo(maps.get("IncidentNumber"));
			alertStatusBean.setAlertId(alertId);
			alertStatusBean.setCallNumber(maps.get("to_number_SMS"));
			alertStatusBean.setAssignmentGroup(maps.get("assignedGroup"));
			alertStatusBean.setCallTime(Utility.getCurrentDatetime("CET"));
			alertStatusBean.setCommChannel("sms");
			alertStatusBean.setCriteriaDtl(maps.get("severity"));
			alertStatusBean.setCallSID(message.getSid());
			new CallAlertDAOImpl().insertSMSCommStatus(alertStatusBean);
			return smsMap;
		} catch (TwilioRestException e) {
			e.printStackTrace();
			logger.error(e.getMessage());
		}
		logger.debug("End SendSMSMsgStaticGroup " + maps.get("IncidentNumber"));
		return null;
	}
}
