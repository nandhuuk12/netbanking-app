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

public class EventCommentProcessorScheduler implements Job, Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;
	private static Map<String, String> map = new HashMap<>();
	private final static Logger logger = Logger.getLogger(EventCommentProcessorScheduler.class);

	@Override
	public void execute(JobExecutionContext context) throws JobExecutionException {

		String eventSchedulerCheck;
		EventProcessorBizManagerImpl eventProcesser;
		try {

			map = Configurations.GetConfig();
			eventSchedulerCheck = map.get("eventcommentscheduler");
			if (StringUtils.isNotBlank(eventSchedulerCheck) && "true".equalsIgnoreCase(eventSchedulerCheck)) {
				eventProcesser= new EventProcessorBizManagerImpl();
				eventProcesser.processEventComments();
			}

		} catch (Exception e) {

			logger.error("Exception in EventCommentProcessorScheduler : " + e);
		}
	}

}
