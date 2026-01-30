package com.Alert.Scheduler;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myalert.DAOImpl.FailOverDAOImpl;
import com.myalert.DAOImpl.MyAlertAuditDAOImpl;
import com.myalert.biz.SRTaskBizManagerImpl;
import com.myalert.model.FailOverFunction;
import com.myalert.utils.Configurations;

public class SRTaskScheduler implements Job, Serializable {

    private static final long serialVersionUID = 1L;
    private static Map<String, String> map = new HashMap<>();
    private static final Logger logger = LoggerFactory.getLogger(SRTaskScheduler.class);
    private static String snowFilterQuery = "", FUNCTIONALITY = "SRTaskControlComm";

    @Override
    public void execute(JobExecutionContext ctx) throws JobExecutionException {

        String schedulerCheck = "", timeZone = "",logId = "";

        MyAlertAuditDAOImpl myAlertAuditDAOImpl = null;
        try {
            logger.info("\n---Inside SRTaskScheduler----");

            map = Configurations.GetConfig();
            schedulerCheck = map.get("scheduler");

            try{

                timeZone = map.get("snowTimeZone");
                myAlertAuditDAOImpl = new MyAlertAuditDAOImpl();

                logId = UUID.randomUUID().toString();

                myAlertAuditDAOImpl.insertAuditDetails(logId, timeZone, FUNCTIONALITY);

            }catch(Exception e){

                logger.error("Exception while inserting audit details in SRTaskScheduler : "+ e);
            }

            if ("true".equals(schedulerCheck)) {
                SRTaskBizManagerImpl.processServiceRequestReAssignments();
                SRTaskBizManagerImpl.processSRTask();
                List<FailOverFunction> failOverFunctionList = FailOverDAOImpl.getFailOverConfig();
                Optional<String> enabled = FailOverDAOImpl.getEnabledStatus("Service Request AutoAssignment",failOverFunctionList);
                if (enabled.isPresent() && enabled.get().equalsIgnoreCase("Y")) {
                    SRTaskBizManagerImpl.autoAssignServiceRequest();
                }
            }

            assert myAlertAuditDAOImpl != null;
            myAlertAuditDAOImpl.updateAuditLog(logId, timeZone);

        } catch (Exception e) {
            logger.error("Exception in execute method of SRTaskScheduler : " + e);
            throw new JobExecutionException(e);
        }
    }

}
