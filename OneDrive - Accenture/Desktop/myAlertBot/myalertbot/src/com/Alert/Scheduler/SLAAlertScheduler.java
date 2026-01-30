package com.Alert.Scheduler;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myalert.DAOImpl.FailOverDAOImpl;
import com.myalert.DAOImpl.MyAlertAuditDAOImpl;
import com.myalert.biz.SLAAlertBizManagerImpl;
import com.myalert.model.FailOverFunction;
import com.myalert.model.TicketSLA;
import com.myalert.utils.Configurations;

public class SLAAlertScheduler implements Job, Serializable{

	private static final long serialVersionUID = -3536374372142315855L;
	private static Map<String, String> map = new HashMap<>();
	private static final Logger logger = LoggerFactory.getLogger(SLAAlertScheduler.class);
	private static final String SLA_MAP = "slaMap", FUNCTIONALITY = "SLABreachControlComm";
	@Override
	public void execute(JobExecutionContext context) throws JobExecutionException {

		Map<String,TicketSLA> slaMap= null;

		String schedulerCheck = "", timeZone = "",logId = "";

		MyAlertAuditDAOImpl myAlertAuditDAOImpl = null;
		try {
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

				JobDataMap jobData = context.getJobDetail().getJobDataMap();

				if(jobData.containsKey(SLA_MAP)){

					slaMap = (Map<String,TicketSLA>)jobData.get(SLA_MAP);
				}
				List<FailOverFunction> failOverFunctionList = FailOverDAOImpl.getFailOverConfig();
				Optional<String> enabled = FailOverDAOImpl.getEnabledStatus("Resolution SLA",failOverFunctionList);

				if (enabled.isPresent() && enabled.get().equalsIgnoreCase("Y")) {
					SLAAlertBizManagerImpl.processSLAAlert(slaMap);
					ReadSplunkBean.updateSLAAlertStatus();
				}
			}

			myAlertAuditDAOImpl.updateAuditLog(logId, timeZone);

		} catch (Exception e) {
			logger.error("Exception in execute method of SLAAlertScheduler : "+ e);
			throw new JobExecutionException(e);
		}

	}

}
