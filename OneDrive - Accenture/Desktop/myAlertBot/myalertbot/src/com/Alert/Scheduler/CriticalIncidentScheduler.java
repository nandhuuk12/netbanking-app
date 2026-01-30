package com.Alert.Scheduler;

import java.io.Serializable;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myalert.DAOImpl.IncidentDAOImpl;
import com.myalert.DAOImpl.MyAlertAuditDAOImpl;
import com.myalert.biz.CriticalIncUpdateAlertManagerBizImpl;
import com.myalert.model.CommunicationAPIConfig;
import com.myalert.utils.Configurations;
import com.myalert.utils.DBUtil;
import com.myalert.utils.MakeCall;

public class CriticalIncidentScheduler implements Job, Serializable {

    private static final long serialVersionUID = 1L;
    private static Map<String, String> map = new HashMap<>();
    private static final Logger logger = LoggerFactory.getLogger(CriticalIncidentScheduler.class);
    private static String FUNCTIONALITY = "CriticalIncidentUpdate";
    private static String COMPLETED = "completed";

    @Override
    public void execute(JobExecutionContext ctx) throws JobExecutionException {

        String schedulerCheck = "", timeZone = "",logId = "";

        MyAlertAuditDAOImpl myAlertAuditDAOImpl = null;
        try {
            logger.info("\n---Inside CriticalIncidentScheduler----");

            map = Configurations.GetConfig();
            schedulerCheck = map.get("criticalIncUpdateScheduler");

            try{

                myAlertAuditDAOImpl = new MyAlertAuditDAOImpl();

                logId = UUID.randomUUID().toString();

                myAlertAuditDAOImpl.insertAuditDetails(logId, timeZone, FUNCTIONALITY);

            }catch(Exception e){

                logger.error("Exception while inserting audit details in ResolutionSLAScheduler : "+ e);
            }

            if ("true".equals(schedulerCheck)) {
            	logger.info("schedulerCheck" + schedulerCheck);
            	//updateMultiCallAlertStatus();
                new CriticalIncUpdateAlertManagerBizImpl().handleCriticalIncUpdateAlert();
                logger.info("End schedulerCheck" + schedulerCheck);
            }

            assert myAlertAuditDAOImpl != null;
            myAlertAuditDAOImpl.updateAuditLog(logId, timeZone);

        } catch (Exception e) {
            logger.error("Exception in execute method of ResolutionSLAScheduler : " + e);
            throw new JobExecutionException(e);
        }
    }

	public static void updateMultiCallAlertStatus() {

		CommunicationAPIConfig apiConfig = null;
		Map<String, String> lmap = null, maps = new HashMap<>();

		IncidentDAOImpl incidentDAOImpl = null;

		final StringBuffer queryBuffer = new StringBuffer();

		queryBuffer.append("select ssd.comm_id as comm_id ,ssd.incident_id as incident_id, ssd.CALL_SID as SID  ");
		queryBuffer.append("from critical_inc_update_alert_status_dtls ssd, critical_incident_config sad ");
		queryBuffer.append("where sad.ASSGN_GRP_DTL = ssd.ASSGN_GRP_DTL ");
		queryBuffer.append("and sad.CRITERIA_DTL = ssd.CRITERIA_DTL ");
		queryBuffer.append("and sad.alert_id = ssd.alert_id ");
		queryBuffer.append("and sad.call_number = ssd.CALL_NUMBER ");
		queryBuffer.append("and upper(ssd.COMM_CHANNEL) = 'CALL' ");
		queryBuffer.append("and ((ssd.CALL_STATUS is null) OR ");
		queryBuffer.append(" (upper(ssd.call_status) != 'COMPLETED' AND UPPER(ssd.call_status) != 'FAILED' ");
		queryBuffer.append("  AND UPPER(ssd.call_status) != 'NO-ANSWER' AND UPPER(ssd.call_status) != 'BUSY')) ");

		StringBuffer updateBuffer = null, incidentBuffer = null;

		DBUtil dbUtil = null;
		ResultSet rss = null;

		String duration = "", status = "";

		try {

			dbUtil = new DBUtil();
			incidentBuffer = new StringBuffer();

			apiConfig = Configurations.getCommunicationAPIConfig();
			maps.put("ACCOUNT_SID", apiConfig.getCallAccountSID());
			maps.put("AUTH_TOKEN", apiConfig.getAuthToken());
			maps.put("check", "true");

			rss = dbUtil.executePreparedStatment(queryBuffer.toString());

			while (rss.next()) {

				maps.put("sid", rss.getString("SID"));
				lmap = MakeCall.CheckCallStatus(maps);

				if (lmap != null) {

					duration = lmap.get("duration");
					status = lmap.get("status");

					updateBuffer = new StringBuffer();
					updateBuffer.append("update critical_inc_update_alert_status_dtls ");
					updateBuffer.append("set CALL_STATUS = '" + status + "', CALL_PROCESS_STATUS = 'true' ");
					updateBuffer.append("where comm_id =  " + rss.getString("comm_id"));
					dbUtil.executeUpdate(updateBuffer.toString());

					if(status!=null && status.equalsIgnoreCase(COMPLETED)){

						if(incidentBuffer.length() > 0){

							incidentBuffer.append(",");
						}
						incidentBuffer.append("'"+rss.getString("incident_id")+"'");
					}
				}
			}

			/*if(incidentBuffer.length() > 0){

				incidentDAOImpl = new IncidentDAOImpl();
				incidentDAOImpl.updateCommProcessedStatus(incidentBuffer.toString());
			}*/

		} catch (Exception e) {

			logger.error("Exception in updateMultiCallAlertStatus method of ReadSplunkBean : " + e);
		} finally {

			dbUtil.closeConnection(rss);
		}
	}

}
