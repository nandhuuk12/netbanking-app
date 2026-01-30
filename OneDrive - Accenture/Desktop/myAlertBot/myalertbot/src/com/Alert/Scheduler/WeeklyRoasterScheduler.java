package com.Alert.Scheduler;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myalert.DAOImpl.MyAlertAuditDAOImpl;
import com.myalert.biz.WeeklyRoasterManagerBizImpl;
import com.myalert.utils.Configurations;

public class WeeklyRoasterScheduler implements Job, Serializable {

	private static final long serialVersionUID = -3536374372142315855L;
	private static Map<String, String> map = new HashMap<>();
	private static final Logger logger = LoggerFactory.getLogger(WeeklyRoasterScheduler.class);

	private static String FUNCTIONALITY = "WeeklyRoasterBatch";
	private WeeklyRoasterManagerBizImpl weeklyRoasterManagerBizImpl = new WeeklyRoasterManagerBizImpl();

	@Override
	public void execute(final JobExecutionContext ctx) throws JobExecutionException {

		String schedulerCheck = "", timeZone = "",logId = "";

		MyAlertAuditDAOImpl myAlertAuditDAOImpl = null;
		try{

			map = Configurations.GetConfig();
			schedulerCheck = map.get("scheduler");

			try{

				timeZone = map.get("snowTimeZone");
				myAlertAuditDAOImpl = new MyAlertAuditDAOImpl();

				logId = UUID.randomUUID().toString();

				myAlertAuditDAOImpl.insertAuditDetails(logId, timeZone, FUNCTIONALITY);

			}catch(Exception e){

				logger.error("Exception while inserting audit details in WeeklyRoasterScheduler : "+ e);
			}

			if ("true".equals(schedulerCheck)) {

				weeklyRoasterManagerBizImpl.updateCallAlertConfig();
				weeklyRoasterManagerBizImpl.updateSlaAlertConfig();
				weeklyRoasterManagerBizImpl.updateSlaResponseAlertConfig();
				weeklyRoasterManagerBizImpl.updateAutoAssignmentMapping();
				weeklyRoasterManagerBizImpl.updateShiftRoasterData();
			}

			assert myAlertAuditDAOImpl != null;
			myAlertAuditDAOImpl.updateAuditLog(logId, timeZone);

		}catch(Exception e){
			logger.error("Exception in WeeklyRoasterScheduler : "+ e);
			throw new JobExecutionException(e);
		}

	}
}
