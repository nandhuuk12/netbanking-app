package com.Alert.Scheduler;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myalert.DAOImpl.AutoAssignmentDAOImpl;
import com.myalert.DAOImpl.FailOverDAOImpl;
import com.myalert.DAOImpl.MyAlertAuditDAOImpl;
import com.myalert.biz.IncidentAutoAssignmentBizManagerImpl;
import com.myalert.model.CommentsAlertRules;
import com.myalert.model.FailOverFunction;
import com.myalert.orchestration.AutoAssignmentOrchestration;
import com.myalert.utils.MyAlertBizConstants;

public class AutoAssignmentScheduler implements org.quartz.Job, java.io.Serializable {

    private static final long serialVersionUID = -3536374372142315855L;
    private static final Logger logger = LoggerFactory.getLogger(AutoAssignmentScheduler.class);
    private static final String FUNCTIONALITY = "AutoAssignment";

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
    	AutoAssignmentDAOImpl autoAssignmentDAO = new AutoAssignmentDAOImpl();
        String timeZone = "",logId = "";

        MyAlertAuditDAOImpl myAlertAuditDAOImpl = null;

        try {
            java.util.Map<String, String> map = com.myalert.utils.Configurations.GetConfig();
            try{
                timeZone = map.get("snowTimeZone");
                myAlertAuditDAOImpl = new MyAlertAuditDAOImpl();

                logId = UUID.randomUUID().toString();

                myAlertAuditDAOImpl.insertAuditDetails(logId, timeZone, FUNCTIONALITY);

            }catch(Exception e){

                logger.error("Exception while inserting audit details in AutoAssignmentScheduler : "+ e);
            }

//            if (map.get("isAutoAssignmentAllowed").equalsIgnoreCase(String.valueOf(Boolean.TRUE))) {
        	List<FailOverFunction> failOverFunctionList = FailOverDAOImpl.getFailOverConfig();
            Optional<String> enabledForTeamsCommunication = FailOverDAOImpl.getEnabledStatus("comments_update_alert", failOverFunctionList);
			if (enabledForTeamsCommunication.isPresent() && enabledForTeamsCommunication.get().equalsIgnoreCase("Y")) {
				IncidentAutoAssignmentBizManagerImpl.updateCallStatusForCommentsAlerting();
            	//samiksha : added for comments update rules
            	List<CommentsAlertRules> commentsAlertRules = autoAssignmentDAO.getCommentsAlertRules();
            	// directly pass the values
            	Optional<String> enabledCallHighPriority = autoAssignmentDAO.getEnabledStatus("call_high_priority", commentsAlertRules);
    			if (enabledCallHighPriority.isPresent() && enabledCallHighPriority.get().equalsIgnoreCase("Y")) {
    				Optional<Integer> ruleDays = AutoAssignmentDAOImpl.getRuleDays("call_high_priority", commentsAlertRules);
    				AutoAssignmentOrchestration.triggerRulesForCommentAlerting(MyAlertBizConstants.CALL_ALERT_FOR_HIGH_PRIORITY,ruleDays.get() );
    			}
    			Optional<String> enabledCallAllPriority = autoAssignmentDAO.getEnabledStatus("call_all_priority", commentsAlertRules);
    			if (enabledCallAllPriority.isPresent() && enabledCallAllPriority.get().equalsIgnoreCase("Y")) {
    				Optional<Integer> ruleDays = AutoAssignmentDAOImpl.getRuleDays("call_all_priority", commentsAlertRules);
    				AutoAssignmentOrchestration.triggerRulesForCommentAlerting(MyAlertBizConstants.CALL_ALERT_FOR_ALL_PRIORITY,ruleDays.get() );
    			}
    			Optional<String> enabledSMSHighPriority = autoAssignmentDAO.getEnabledStatus("sms_high_priority", commentsAlertRules);
    			if (enabledSMSHighPriority.isPresent() && enabledSMSHighPriority.get().equalsIgnoreCase("Y")) {
    				Optional<Integer> ruleDays = AutoAssignmentDAOImpl.getRuleDays("sms_high_priority", commentsAlertRules);
    				AutoAssignmentOrchestration.triggerRulesForCommentAlerting(MyAlertBizConstants.SMS_ALERT_FOR_HIGH_PRIORITY,ruleDays.get() );
    			}
    			Optional<String> enabledSMSAllPriority = autoAssignmentDAO.getEnabledStatus("sms_all_priority", commentsAlertRules);
    			if (enabledSMSAllPriority.isPresent() && enabledSMSAllPriority.get().equalsIgnoreCase("Y")) {
    				Optional<Integer> ruleDays = AutoAssignmentDAOImpl.getRuleDays("sms_all_priority", commentsAlertRules);
    				AutoAssignmentOrchestration.triggerRulesForCommentAlerting(MyAlertBizConstants.SMS_ALERT_FOR_ALL_PRIORITY,ruleDays.get() );
    			}
    			Optional<String> enabledTeamsNotificationHighPriority = autoAssignmentDAO.getEnabledStatus("teams_high_priority", commentsAlertRules);
    			if (enabledTeamsNotificationHighPriority.isPresent() && enabledTeamsNotificationHighPriority.get().equalsIgnoreCase("Y")) {
    				Optional<Integer> ruleDays = AutoAssignmentDAOImpl.getRuleDays("teams_high_priority", commentsAlertRules);
    				AutoAssignmentOrchestration.triggerRulesForCommentAlerting(MyAlertBizConstants.TEAMS_NOTIFICATION_FOR_HIGH_PRIORITY,ruleDays.get() );
    			}
    			Optional<String> enabledTeamsNotificationLowPriority = autoAssignmentDAO.getEnabledStatus("teams_low_priority", commentsAlertRules);
    			if (enabledTeamsNotificationLowPriority.isPresent() && enabledTeamsNotificationLowPriority.get().equalsIgnoreCase("Y")) {
    				Optional<Integer> ruleDays = AutoAssignmentDAOImpl.getRuleDays("teams_low_priority", commentsAlertRules);
    				AutoAssignmentOrchestration.triggerRulesForCommentAlerting(MyAlertBizConstants.TEAMS_NOTIFICATION_FOR_LOW_PRIORITY,ruleDays.get() );
    			}
    			IncidentAutoAssignmentBizManagerImpl.updateCallStatusForCommentsAlerting();


            	//AutoAssignmentOrchestration.triggerRule(MyAlertBizConstants.CHECK_INCIDENT_UPDATE_AND_ALERT_IF_NO_UPDATE);
                //AutoAssignmentOrchestration.triggerRule(MyAlertBizConstants.PROCESS_ESCALATION_MATRIX_IF_CALL_NOT_ANSWERED);
                //AutoAssignmentOrchestration.triggerRule(MyAlertBizConstants.CHECK_INCIDENT_UPDATE_AND_REASSIGN_TO_NEXT_RESOURCE_AND_ALERT);
                //AutoAssignmentOrchestration.triggerRule(MyAlertBizConstants.PROCESS_ESCALATION_MATRIX_IF_CALL_NOT_ANSWERED_BY_NEXT_RESOURCE);
                //AutoAssignmentOrchestration.triggerRule(MyAlertBizConstants.CHECK_INCIDENT_UPDATE_AND_REASSIGN_TO_ESCALATION_AND_ALERT);
//            	IncidentAutoAssignmentBizManagerImpl.updateCallStatus();
//            	AutoAssignmentOrchestration.triggerRuleForComments(MyAlertBizConstants.CHECK_INCIDENT_UPDATE_AND_ALERT_IF_NO_UPDATE);
//            	IncidentAutoAssignmentBizManagerImpl.updateCallStatus();
//            	AutoAssignmentOrchestration.triggerRuleForComments(MyAlertBizConstants.PROCESS_ESCALATION_MATRIX_IF_CALL_NOT_ANSWERED);
//            	IncidentAutoAssignmentBizManagerImpl.updateCallStatus();
            	//AutoAssignmentOrchestration.triggerRuleForComments(MyAlertBizConstants.PROCESS_ESCALATION_MATRIX_IF_CALL_NOT_ANSWERED_BY_NEXT_RESOURCE);
            	//IncidentAutoAssignmentBizManagerImpl.updateCallStatus();


            }

            assert myAlertAuditDAOImpl != null;
            myAlertAuditDAOImpl.updateAuditLog(logId, timeZone);

        } catch (Exception e) {
            logger.error("Exception in execute method of AutoAssignmentScheduler : "+ e);
            throw new JobExecutionException(e);
        }

    }
}
