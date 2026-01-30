package com.myalert.utils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.text.StrSubstitutor;
import org.apache.log4j.Logger;

import com.myalert.model.CriticalUpdateCommentsBean;

public class SendMail {

	private final static Logger logger = Logger.getLogger(SendMail.class);

	public static boolean sendMail(CriticalUpdateCommentsBean crCommentsBean, Map<String, String> mapConfig, List<String> recipientsList) {
		Map<String, String> valuesMap;
		StrSubstitutor sub;
		boolean status;
		try {
			System.out.println("Inside sendMail");
			String alertMsg = mapConfig.get("criticalAlertMsg");
			valuesMap = new HashMap<>();
			valuesMap.put("IncidentNumber", crCommentsBean.getIncidentId());
			sub = new StrSubstitutor(valuesMap);
			String msg = sub.replace(alertMsg);
			String subject = "New Comment has been added for critical Incident " + crCommentsBean.getIncidentId();
			SendEmail.sendMail(recipientsList,subject,msg);
            status = true;
		} catch (Exception e) {
			logger.error("Exception in sending emails : " + e);
			status = false;
		}
		return status;

	}
}
