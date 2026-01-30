package com.Alert.Scheduler;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myalert.biz.EmailProcessorService;

public class MailProcessorFactory {
	private final static Logger LOG = LoggerFactory.getLogger(MailProcessorFactory.class);

	public static EmailProcessorService getEmailProcessorInstance(String emailTypeClass) {

		EmailProcessorService mailProcessType = null;

		try {
			mailProcessType = (EmailProcessorService) Class.forName(emailTypeClass).newInstance();
		} catch (InstantiationException e) {
			LOG.error("Error In Instantiation " + e.getMessage());
		} catch (IllegalAccessException e) {
			LOG.error("Error getIncidentTypeInstance " + e.getMessage());

		} catch (ClassNotFoundException e) {
			LOG.error("Error getIncidentTypeInstance " + e.getMessage());

		}
		return mailProcessType;
	}
}
