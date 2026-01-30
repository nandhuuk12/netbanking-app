package com.Alert.Scheduler;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myalert.DAOImpl.FailOverDAOImpl;
import com.myalert.DAOImpl.MyAlertAuditDAOImpl;
import com.myalert.biz.IncidentAutoAssignmentBizManagerImpl;
import com.myalert.biz.LoadBalancedAssignmentBizManagerImpl;
import com.myalert.biz.ResponseSLABizManagerImpl;
import com.myalert.model.FailOverFunction;
import com.myalert.model.TicketSLA;
import com.myalert.utils.Configurations;

public class Scheduler implements Job, Serializable {

	private static final long serialVersionUID = -3536374372142315855L;
	private static Map<String, String> map = new HashMap<>();
	private static final Logger logger = LoggerFactory.getLogger(Scheduler.class);

	private static String snowFilterQuery = "",ASSIGNMENTGROUP_FILTER_QUERY="assignment_group_filter_query",
			              SLA_MAP = "slaMap", FUNCTIONALITY = "myAlertPrimaryComm";

	@Override
	public void execute(final JobExecutionContext ctx) throws JobExecutionException {

		Map<String,TicketSLA> slaMap= null;

		String schedulerCheck = "", timeZone = "",logId = "" , autoAssignmentMode = "";

		MyAlertAuditDAOImpl myAlertAuditDAOImpl = null;

		try {

			map = Configurations.GetConfig();
			schedulerCheck = map.get("scheduler");
			autoAssignmentMode = map.get("autoAssignmentMode");

			try{

				timeZone = map.get("snowTimeZone");
				myAlertAuditDAOImpl = new MyAlertAuditDAOImpl();

				logId = UUID.randomUUID().toString();

				myAlertAuditDAOImpl.insertAuditDetails(logId, timeZone, FUNCTIONALITY);

			}catch(Exception e){

				logger.error("Exception while inserting audit details in Scheduler : "+ e);
			}


			if ("true".equals(schedulerCheck)) {
			    JobDataMap jobData = ctx.getJobDetail().getJobDataMap();

			    if(jobData!=null){

			    	if(jobData.containsKey(ASSIGNMENTGROUP_FILTER_QUERY)){

			    		snowFilterQuery = (String) jobData.get(ASSIGNMENTGROUP_FILTER_QUERY);
			    	}
			    	if(jobData.containsKey(SLA_MAP)){

			    		slaMap = (Map)jobData.get(SLA_MAP);
					}
			    }

				try {

					if(StringUtils.equalsIgnoreCase(autoAssignmentMode, "workLoad")){

						LoadBalancedAssignmentBizManagerImpl.populateShiftRoasterData();
					}

				} catch (Exception e) {
					logger.error("Exception in loadbalancedAuto Assignment : " + e);

				}

			    ReadSplunkBean.updateMultiCallAlertStatus();
				List<FailOverFunction> failOverFunctionList = FailOverDAOImpl.getFailOverConfig();
				ReadSplunkBean.getEmailData(snowFilterQuery,failOverFunctionList);
				if (map.get("isAutoAssignmentAllowed").equalsIgnoreCase(String.valueOf(Boolean.TRUE))) {
					IncidentAutoAssignmentBizManagerImpl.updateCallStatus();
				}
				ReadSplunkBean.updateSIDStatus();
				//SLAAlertBizManagerImpl.processReAssignments();

				Optional<String> enabled = FailOverDAOImpl.getEnabledStatus("Response SLA",failOverFunctionList);
				if (enabled.isPresent() && enabled.get().equalsIgnoreCase("Y")) {
					ResponseSLABizManagerImpl.updateResponseSLAAlertStatus();
					ResponseSLABizManagerImpl.processSLACallForNewIncidents(slaMap);
					ResponseSLABizManagerImpl.updateResponseSLAAlertStatus();
				}

			}

			myAlertAuditDAOImpl.updateAuditLog(logId, timeZone);

		} catch (Exception e) {
			logger.error("Exception in Scheduler : "+ e);
			throw new JobExecutionException(e);
		}
	}
}
