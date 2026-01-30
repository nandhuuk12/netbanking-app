package com.Alert.Scheduler;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.myalert.biz.EventProcessorBizManagerImpl;
import com.myalert.utils.Configurations;

public class EventNotificationScheduler implements Job, Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;
	private static Map<String, String> map = new HashMap<>();
	private final static Logger logger = Logger.getLogger(EventNotificationScheduler.class);

	@Override
	public void execute(JobExecutionContext context) throws JobExecutionException {

		String emailSchedulerCheck = "";
		EventProcessorBizManagerImpl eventProcesser = null;
		try {

			map = Configurations.GetConfig();
 			emailSchedulerCheck = map.get("eventnotifyscheduler");


			if (StringUtils.isNotBlank(emailSchedulerCheck) && "true".equalsIgnoreCase(emailSchedulerCheck)) {
				eventProcesser= new EventProcessorBizManagerImpl();
				//eventProcesser.processEventDetails();
				eventProcesser.updateCallStatus();
				eventProcesser.processDefaulterAlert();
			}

		} catch (Exception e) {

			logger.error("Exception in EventNotificationScheduler : " + e);
		}
	}

}
