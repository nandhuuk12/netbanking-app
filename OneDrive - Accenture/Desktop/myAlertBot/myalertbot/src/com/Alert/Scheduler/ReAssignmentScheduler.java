package com.Alert.Scheduler;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

public class ReAssignmentScheduler implements Job, Serializable{

	private static final long serialVersionUID = 1L;
	private static Map<String, String> map = new HashMap<>();
	final static String ASSIGNMENTGROUP_FILTER_QUERY ="ASSIGNMENTGROUP_FILTER_QUERY";
	private static String snowFilterQuery = "";

	@Override
	public void execute(JobExecutionContext context) throws JobExecutionException {

		try {
			/*map = Configurations.GetConfig();
			String schedulerCheck = map.get("scheduler");
			if (schedulerCheck != null && "true".equals(schedulerCheck)) {
			    JobDataMap jobData = context.getJobDetail().getJobDataMap();

				if (jobData.containsKey(ASSIGNMENTGROUP_FILTER_QUERY)) {
					snowFilterQuery = (String) jobData.get(ASSIGNMENTGROUP_FILTER_QUERY);
				}

				SLAAlertBizManagerImpl.processReAssignments(snowFilterQuery);
			}*/

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
