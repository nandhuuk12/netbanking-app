package com.Alert.Scheduler;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import org.apache.log4j.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.myalert.biz.EmailProcessorService;
import com.myalert.utils.Configurations;

public class EmailAlertScheduler implements Job, Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;
	private static Map<String, String> map = new HashMap<>();
	private final static Logger logger = Logger.getLogger(EmailAlertScheduler.class);

	private static final String OUTLOOK_PLUGIN_CALL = "outlook_plugin_call";
	private static final String EWS_CALL = "ews_call";

	@Override
	public void execute(JobExecutionContext context) throws JobExecutionException {

		String emailSchedulerCheck = "", email_call_type = "";
		EmailProcessorService emailProcessType = null;

		try {

			map = Configurations.GetConfig();
			emailSchedulerCheck = map.get("emailscheduler");
			email_call_type = map.get("email_call_type");

			if (emailSchedulerCheck != null && "true".equals(emailSchedulerCheck)) {
				if (email_call_type.trim().equalsIgnoreCase(OUTLOOK_PLUGIN_CALL)) {
					emailProcessType = MailProcessorFactory.getEmailProcessorInstance(map.get("outlook_mail_class"));
					emailProcessType.updateCallStatus();
					emailProcessType.processEmailAlerts();
				} else if (email_call_type.trim().equalsIgnoreCase(EWS_CALL)) {
					emailProcessType = MailProcessorFactory.getEmailProcessorInstance(map.get("ews_mail_class"));
					emailProcessType.updateCallStatus();
					emailProcessType.processEmailAlerts();
				}
			}

		} catch (Exception e) {

			logger.error("Exception in EmailAlertScheduler : " + e);
		}
	}

}
