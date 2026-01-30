package com.Alert.Scheduler;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.apache.log4j.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.myalert.DAOImpl.FailOverDAOImpl;
import com.myalert.DAOImpl.MyAlertAuditDAOImpl;
import com.myalert.biz.GmailAlertBizManagerImpl;
import com.myalert.model.FailOverFunction;
import com.myalert.utils.Configurations;

public class GmailAlertScheduler implements Job, Serializable {

    /**
     *
     */
    private static final long serialVersionUID = 1L;
    private static Map<String, String> map = new HashMap<>();
    private final static Logger logger = Logger.getLogger(GmailAlertScheduler.class);


    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        MyAlertAuditDAOImpl myAlertAuditDAOImpl = null;
        String timeZone = null,logId = null;
         Map<String, String> config  = Configurations.GetConfig();

        try{
            timeZone = config.get("snowTimeZone");
            myAlertAuditDAOImpl = new MyAlertAuditDAOImpl();

            logId = UUID.randomUUID().toString();

            String FUNCTIONALITY = "myAlertGmailMonitoring";
            myAlertAuditDAOImpl.insertAuditDetails(logId, timeZone, FUNCTIONALITY);

        }catch(Exception e){

            logger.error("Exception while inserting audit details in GmailScheduler : "+ e);
        }

        String emailSchedulerCheck;
        try {

            map = Configurations.GetConfig();
            emailSchedulerCheck = map.get("gmailscheduler");
            if ("true".equals(emailSchedulerCheck)) {
                List<FailOverFunction> failOverFunctionList = FailOverDAOImpl.getFailOverConfig();
                Optional<String> enabled = FailOverDAOImpl.getEnabledStatus("Gmail Monitoring",failOverFunctionList);
                if (enabled.isPresent() && enabled.get().equalsIgnoreCase("Y")) {
                    GmailAlertBizManagerImpl gmailAlertBizManager = new GmailAlertBizManagerImpl();
                    gmailAlertBizManager.processGmailAlertData();
                }
            }

            assert myAlertAuditDAOImpl != null;
            myAlertAuditDAOImpl.updateAuditLog(logId, timeZone);

        } catch (Exception e) {

            logger.error("Exception in GmailAlertScheduler : " + e);
            throw new JobExecutionException(e);
        }
    }
}
