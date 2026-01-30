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
import com.myalert.biz.IncidentBizManagerImpl;
import com.myalert.utils.Configurations;

public class ResolutionSLAScheduler implements Job, Serializable {

    private static final long serialVersionUID = 1L;
    private static Map<String, String> map = new HashMap<>();
    private static final Logger logger = LoggerFactory.getLogger(SRTaskScheduler.class);
    private static String snowFilterQuery = "", FUNCTIONALITY = "ResolutionSLAControlComm";

    @Override
    public void execute(JobExecutionContext ctx) throws JobExecutionException {

        String schedulerCheck = "", timeZone = "",logId = "";

        MyAlertAuditDAOImpl myAlertAuditDAOImpl = null;
        try {
            logger.info("\n---Inside ResolutionSLAScheduler----");

            map = Configurations.GetConfig();
            schedulerCheck = map.get("scheduler");

            try{

                myAlertAuditDAOImpl = new MyAlertAuditDAOImpl();

                logId = UUID.randomUUID().toString();

                myAlertAuditDAOImpl.insertAuditDetails(logId, timeZone, FUNCTIONALITY);

            }catch(Exception e){

                logger.error("Exception while inserting audit details in ResolutionSLAScheduler : "+ e);
            }

            if ("true".equals(schedulerCheck)) {
                IncidentBizManagerImpl.processResolutionSLA();
            }

            assert myAlertAuditDAOImpl != null;
            myAlertAuditDAOImpl.updateAuditLog(logId, timeZone);

        } catch (Exception e) {
            logger.error("Exception in execute method of ResolutionSLAScheduler : " + e);
            throw new JobExecutionException(e);
        }
    }

}
