package com.Alert.Scheduler;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myalert.DAOImpl.MyAlertAuditDAOImpl;
import com.myalert.biz.SRSLAAlertBizManagerImpl;
import com.myalert.utils.Configurations;

public class SRSLAAlertScheduler implements Job, Serializable {

	private static final long serialVersionUID = 1L;
	private static Map<String, String> map = new HashMap<>();
	private static final Logger logger = LoggerFactory.getLogger(SLAAlertScheduler.class);
	private static String snowFilterQuery = "", FUNCTIONALITY = "SRSLABreachControlComm";

	@Override
	public void execute(JobExecutionContext ctx) throws JobExecutionException {

		String schedulerCheck = "", timeZone = "",logId = "";

		MyAlertAuditDAOImpl myAlertAuditDAOImpl = null;
		try {
			logger.info("\n---Inside SRSLAAlertScheduler----");

			map = Configurations.GetConfig();
			schedulerCheck = map.get("scheduler");

			try{

				timeZone = map.get("snowTimeZone");
				myAlertAuditDAOImpl = new MyAlertAuditDAOImpl();

				logId = UUID.randomUUID().toString();

				myAlertAuditDAOImpl.insertAuditDetails(logId, timeZone, FUNCTIONALITY);

			}catch(Exception e){

				logger.error("Exception while inserting audit details in EscalationScheduler : "+ e);
			}

			if (schedulerCheck != null && "true".equals(schedulerCheck)) {
				JobDataMap jobData = ctx.getJobDetail().getJobDataMap();

				if (null != jobData.get("ASSIGNMENTGROUP_FILTER_QUERY")) {
					snowFilterQuery = (String) jobData.get("ASSIGNMENTGROUP_FILTER_QUERY");
				}
				SRSLAAlertBizManagerImpl.updateSRSLAAlertStatus();
				SRSLAAlertBizManagerImpl.processSRSLAAlert(snowFilterQuery);
				SRSLAAlertBizManagerImpl.updateSRSLAAlertStatus();
			}

			myAlertAuditDAOImpl.updateAuditLog(logId, timeZone);

		} catch (Exception e) {
			logger.error("Exception in execute method of SRSLAAlertScheduler : " + e);
			throw new JobExecutionException(e);
		}
	}

}
