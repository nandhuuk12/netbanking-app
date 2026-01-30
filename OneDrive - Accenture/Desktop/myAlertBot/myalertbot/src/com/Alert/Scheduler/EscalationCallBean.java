package com.Alert.Scheduler;

import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myalert.model.CommStatusBean;
import com.myalert.utils.DBUtil;
import com.myalert.utils.MakeCall;
import com.myalert.utils.SendSMS;
import com.myalert.utils.Utility;

public class EscalationCallBean implements Serializable {

	private static final long serialVersionUID = -108278221279393388L;
	private static final Logger logger = LoggerFactory.getLogger(EscalationCallBean.class);

	public static void makeEscalationCall(Map<String,String> mapConfig) {

		ResultSet rss = null;
		DBUtil dbUtil = null;
		String timeZone  = null;

		final StringBuffer queryBuf = new StringBuffer();

		queryBuf.append("SELECT  ");
		queryBuf.append("    c.call_escalation_number, ");
		queryBuf.append("    c.call_account_sid, ");
		queryBuf.append("    c.call_auth_token, ");
		queryBuf.append("    c.criteria_dtl, ");
		queryBuf.append("    b.incident_id, ");
		queryBuf.append("    c.call_from_number, ");
		queryBuf.append("    c.call_url, ");
		queryBuf.append("    c.enabled, ");
		queryBuf.append("    c.assgn_grp_dtl, ");
		queryBuf.append("    a.ticket_count, ");
		queryBuf.append("    CASE ");
		queryBuf.append("        WHEN c.work_end_time > c.work_start_time THEN (CONCAT(DATE(NOW()), ' ', c.work_start_time)) ");
		queryBuf.append("        ELSE (CONCAT(NOW(), ' ', c.work_start_time)) ");
		queryBuf.append("    END AS `c.starttime1`, ");
		queryBuf.append("    CASE ");
		queryBuf.append("        WHEN ");
		queryBuf.append("            c.work_end_time < c.work_start_time ");
		queryBuf.append("        THEN ");
		queryBuf.append("            (CONCAT(DATE_ADD(NOW(), INTERVAL + 1 DAY), ");
		queryBuf.append("                    ' ', ");
		queryBuf.append("                    c.work_end_time)) ");
		queryBuf.append("        ELSE (CONCAT(DATE(NOW()), ' ', c.work_end_time)) ");
		queryBuf.append("    END AS `c.endtime1`, ");
		queryBuf.append("    CASE ");
		queryBuf.append("        WHEN c.work_end_time > c.work_start_time THEN (CONCAT(DATE(NOW()), ' ', c.work_start_time)) ");
		queryBuf.append("        ELSE (CONCAT(DATE_ADD(NOW(), INTERVAL - 1 DAY), ");
		queryBuf.append("                ' ', ");
		queryBuf.append("                c.work_start_time)) ");
		queryBuf.append("    END AS `c.starttime`, ");
		queryBuf.append("    CASE ");
		queryBuf.append("        WHEN c.work_end_time < c.work_start_time THEN (CONCAT(DATE(NOW()), ' ', c.work_end_time)) ");
		queryBuf.append("        ELSE (CONCAT(DATE(NOW()), ' ', c.work_end_time)) ");
		queryBuf.append("    END AS `c.endtime` ");
		queryBuf.append("FROM ");
		queryBuf.append("    comm_status_dtls a, ");
		queryBuf.append("    call_status_dtls b, ");
		queryBuf.append("    call_config c ");
		queryBuf.append("WHERE ");
		queryBuf.append("    UPPER(c.assgn_grp_dtl) = UPPER(a.assgn_grp_dtl) ");
		//Added For priority change enhancement
		queryBuf.append(" 		 AND UPPER(c.criteria_dtl) = UPPER(a.criteria_dtl) ");
		queryBuf.append("        AND b.incident_id = a.incident_id ");
		/*Priority change enhancement starts*/
		queryBuf.append("        AND UPPER(b.criteria_dtl) = UPPER(c.criteria_dtl) ");
		queryBuf.append("        AND UPPER(b.assgn_grp_dtl) = UPPER(c.assgn_grp_dtl) ");
		queryBuf.append("        AND b.call_sid = a.call_sid " );
		/*Priority change enhancement ends*/
		queryBuf.append("        AND call_process_status != 'true' ");
		queryBuf.append("        AND a.call_status IS NOT NULL ");
		queryBuf.append("        AND a.call_status != '' ");
		queryBuf.append("        AND UPPER(call_status) != 'COMPLETED' ");
		queryBuf.append("        AND UPPER(a.call_status) != 'RINGING' ");
		queryBuf.append("        AND UPPER(a.call_status) != 'QUEUED' ");
		queryBuf.append("        AND UPPER(a.call_status) != 'NULL' ");
		queryBuf.append("        AND b.number_level = 'S' ");
		queryBuf.append("        AND b.number_level = a.number_level ");
		queryBuf.append("        AND b.status = 'true' ");
		queryBuf.append("        AND c.enabled = 'true' ");
		queryBuf.append("        AND UPPER(a.comm_channel) = 'CALL' ");
		queryBuf.append("        AND a.call_sid IS NOT NULL ");
		queryBuf.append("HAVING ((NOW() > `c.starttime1` ");
		queryBuf.append("    AND NOW() < `c.endtime1`) ");
		queryBuf.append("OR (NOW() > `c.starttime` ");
		queryBuf.append("AND NOW() < `c.endtime`)) ");

		try {

			System.out.println("MakeEscalationCall->Datetime - " + new Date());
			//String qrys = "SELECT c.call_escalation_number, c.call_account_sid, c.call_auth_token, c.criteria_dtl, b.incident_id, c.call_from_number, c.call_url, c.enabled, c.assgn_grp_dtl, a.ticket_count, CASE WHEN work_end_time > work_start_time THEN (date('now') || ' ' || work_start_time) ELSE (date('now') || ' ' || work_start_time) END AS starttime1, CASE WHEN work_end_time < work_start_time THEN (date(date('now'), '+1 day') || ' ' || work_end_time) ELSE (date('now') || ' ' || work_end_time) END AS endtime1, CASE WHEN work_end_time > work_start_time THEN (date('now') || ' ' || work_start_time) ELSE (date(date('now'),'-1 day') || ' ' || work_start_time) END AS starttime, CASE WHEN work_end_time < work_start_time THEN (date('now') || ' ' || work_end_time) ELSE (date('now') || ' ' || work_end_time) END AS endtime FROM comm_status_dtls a, call_status_dtls b, call_config c WHERE upper(c.assgn_grp_dtl) = upper(a.assgn_grp_dtl) AND b.incident_id = a.incident_id AND call_process_status != 'true' AND a.call_status IS NOT NULL and a.call_status !='' AND upper(call_status) != 'COMPLETED' AND upper(a.call_status) != 'RINGING' AND upper(a.call_status) != 'QUEUED' AND upper(a.call_status) != 'NULL' AND b.number_level = 'S' AND b.number_level = a.number_level AND b.status = 'true' AND c.enabled = 'true' AND upper(c.criteria_dtl) = upper(b.criteria_dtl) and upper(a.comm_channel)='CALL' AND a.call_sid IS NOT NULL and ((datetime('now') > starttime1 and datetime('now') < endtime1) or  (datetime('now') > starttime and datetime('now') < endtime))";

			timeZone  = mapConfig.get("snowTimeZone");

			dbUtil = new DBUtil();
			rss = dbUtil.executePreparedStatment(queryBuf.toString());
			while (rss.next()) {
				Map<String, String> maps = new HashMap<>();
				maps.put("to_number", rss.getString(1));
				maps.put("ACCOUNT_SID", rss.getString(2));
				maps.put("AUTH_TOKEN", rss.getString(3));
				maps.put("priority", rss.getString(4));
				maps.put("INC", rss.getString(5));
				maps.put("from_number", rss.getString(6));
				maps.put("callurl", rss.getString(7));
				maps.put("callstatus", rss.getString(8));
				maps.put("assignment_group", rss.getString(9));

				if (rss.getString(10) != null && Integer.parseInt(rss.getString(10)) > 1) {
					maps.put("callmsg", "This is an auto generated call. Multiple emails are received and assigned to "
							+ rss.getString(9));
				} else {
					maps.put("callmsg",
							"This is an auto generated call. " + rss.getString(4) + " email is received with number "
									+ rss.getString(5) + " and assigned to " + rss.getString(9));
				}

				Map<String, String> callMap = MakeCall.Makecall(maps);
				if (callMap.get("sid") != null) {
					CommStatusBean stat = new CommStatusBean();
					stat.setIncidentNo(maps.get("INC"));
					stat.setAssignmentGroup(maps.get("assignment_group"));
					stat.setResourceName("");
					stat.setCommNumber(maps.get("to_number"));
					stat.setCallSID(callMap.get("sid"));
					stat.setCommChannel("Call");
					stat.setNumberLevel("E");
					stat.setLevelStatus("true");
					stat.setTicketCount(rss.getString(10));
					stat.setCriteriaDtl(maps.get("priority"));
					stat.setCommTime(Utility.getCurrentDatetime(timeZone));

					ReadSplunkBean.insertCommData(stat);
					ReadSplunkBean.updateCallData(stat);
				}
			}

		} catch (SQLException ex) {
			logger.error("SQL Exception in makeEscalationCall method of EscalationCallBean : "+ ex);
		} catch (Exception e) {
			logger.error("Exception in makeEscalationCall method of EscalationCallBean : "+ e);
		}finally{

			dbUtil.closeConnection(rss);
		}
	}

	public static void sendEscalationMsg(Map<String,String> mapConfig) {
		Connection connect = null;
		PreparedStatement pstmts = null;
		ResultSet rss = null;
		String timeZone  = null;

		DBUtil dbUtil = null;
		final StringBuffer queryBuf = new StringBuffer();

		queryBuf.append("SELECT  ");
		queryBuf.append("    b.escalation_number_sms, ");
		queryBuf.append("    b.account_sms_sid, ");
		queryBuf.append("    b.auth_sms_token, ");
		queryBuf.append("    b.criteria_dtl, ");
		queryBuf.append("    a.incident_id, ");
		queryBuf.append("    b.from_number_sms, ");
		queryBuf.append("    b.enabled, ");
		queryBuf.append("    b.assgn_grp_dtl, ");
		queryBuf.append("    a.ticket_count, ");
		queryBuf.append("    ");
		queryBuf.append("    CASE ");
		queryBuf.append("        WHEN b.work_end_time > b.work_start_time THEN (CONCAT(DATE(NOW()), ' ', b.work_start_time)) ");
		queryBuf.append("        ELSE (CONCAT(NOW(), ' ', b.work_start_time)) ");
		queryBuf.append("    END AS `b.starttime1`, ");
		queryBuf.append("    CASE ");
		queryBuf.append("        WHEN ");
		queryBuf.append("            b.work_end_time < b.work_start_time ");
		queryBuf.append("        THEN ");
		queryBuf.append("            (CONCAT(DATE_ADD(NOW(), INTERVAL + 1 DAY), ");
		queryBuf.append("                    ' ', ");
		queryBuf.append("                    b.work_end_time)) ");
		queryBuf.append("        ELSE (CONCAT(DATE(NOW()), ' ', b.work_end_time)) ");
		queryBuf.append("    END AS `b.endtime1`, ");
		queryBuf.append("    CASE ");
		queryBuf.append("        WHEN b.work_end_time > b.work_start_time THEN (CONCAT(DATE(NOW()), ' ', b.work_start_time)) ");
		queryBuf.append("        ELSE (CONCAT(DATE_ADD(NOW(), INTERVAL - 1 DAY), ");
		queryBuf.append("                ' ', ");
		queryBuf.append("                b.work_start_time)) ");
		queryBuf.append("    END AS `b.starttime`, ");
		queryBuf.append("    CASE ");
		queryBuf.append("        WHEN b.work_end_time < b.work_start_time THEN (CONCAT(DATE(NOW()), ' ', b.work_end_time)) ");
		queryBuf.append("        ELSE (CONCAT(DATE(NOW()), ' ', b.work_end_time)) ");
		queryBuf.append("    END AS `b.endtime`, ");
		queryBuf.append("    c.number_level ");
		queryBuf.append("FROM ");
		queryBuf.append("    comm_status_dtls a, ");
		queryBuf.append("    sms_config b, ");
		queryBuf.append("    sms_status_dtls c ");
		queryBuf.append("WHERE ");
		queryBuf.append("    UPPER(b.assgn_grp_dtl) = UPPER(a.assgn_grp_dtl) ");
		queryBuf.append("      AND b.enabled = 'true' ");
		queryBuf.append("        AND a.sms_status = 'true' ");
		queryBuf.append("        AND c.number_level = 'S' ");
		queryBuf.append("        AND c.number_level = a.number_level ");
		queryBuf.append("        AND a.call_process_status != 'true' ");
		queryBuf.append("        AND UPPER(b.criteria_dtl) = UPPER(a.criteria_dtl) ");
		queryBuf.append("        AND UPPER(a.comm_channel) = 'SMS' ");
		queryBuf.append("HAVING ((NOW() > `b.starttime1` ");
		queryBuf.append("    AND NOW() < `b.endtime1`) ");
		queryBuf.append("    OR (NOW() > `b.starttime` ");
		queryBuf.append("    AND NOW() < `b.endtime`)) ");

		String qrys = "";

		try {
			System.out.println("SendEscalationMsg->Datetime - " + new Date());
			//String qrys = "select b.escalation_number_sms, b.account_sms_sid, b.auth_sms_token, b.criteria_dtl, a.incident_id, b.from_number_sms, b.enabled, b.assgn_grp_dtl, a.ticket_count, CASE WHEN work_end_time > work_start_time THEN (date('now') || ' ' || work_start_time) ELSE (date('now') || ' ' || work_start_time) END AS starttime1, CASE WHEN work_end_time < work_start_time THEN (date(date('now'), '+1 day') || ' ' || work_end_time) ELSE (date('now') || ' ' || work_end_time) END AS endtime1, CASE WHEN work_end_time > work_start_time THEN (date('now') || ' ' || work_start_time) ELSE (date(date('now'),'-1 day') || ' ' || work_start_time) END AS starttime, CASE WHEN work_end_time < work_start_time THEN (date('now') || ' ' || work_end_time) ELSE (date('now') || ' ' || work_end_time) END AS endtime from comm_status_dtls a, sms_config b, sms_status_dtls c where upper(b.assgn_grp_dtl) = upper(a.assgn_grp_dtl) and b.enabled = 'true' and a.sms_status='true' and c.number_level ='S' and c.number_level = a.number_level and a.call_process_status !='true' and  upper(b.criteria_dtl) = upper(a.criteria_dtl) and upper(a.comm_channel)='SMS' and ((datetime('now') > starttime1 and datetime('now') < endtime1) or  (datetime('now') > starttime and datetime('now') < endtime))";

			timeZone  = mapConfig.get("snowTimeZone");
			dbUtil = new DBUtil();
			rss = dbUtil.executePreparedStatment(queryBuf.toString());

			while (rss.next()) {
				Map<String, String> maps = new HashMap<>();
				maps.put("to_number_SMS", rss.getString(1));
				maps.put("ACCOUNT_SID_SMS", rss.getString(2));
				maps.put("AUTH_TOKEN_SMS", rss.getString(3));
				maps.put("priority", rss.getString(4));
				maps.put("INC", rss.getString(5));
				maps.put("from_number_SMS", rss.getString(6));
				maps.put("smsstatus", rss.getString(7));
				maps.put("assigngrpSMS", rss.getString(8));
				maps.put("count", rss.getString(9));

				if ("true".equals(maps.get("smsstatus"))) {

					if (rss.getString(9) != null && Integer.parseInt(rss.getString(9)) > 1) {
						maps.put("text",
								"This is a system generated Message. Multiple emails are received and assigned to "
										+ rss.getString(8));
					} else {
						maps.put("text",
								"This is a system generated Message. We have received an email with " + rss.getString(4)
										+ " . Incident number is " + rss.getString(5) + " and assigned to "
										+ rss.getString(8));
					}
					if (rss != null) {
						rss.close();
					}
					if (pstmts != null) {
						pstmts.close();
					}
					if (connect != null) {
						connect.close();
					}
					Map<String, String> smsMap = SendSMS.SendSMSMsg(maps);
					if (smsMap.get("sid") != null) {
						CommStatusBean stat = new CommStatusBean();
						stat.setIncidentNo(maps.get("INC").toString());
						stat.setAssignmentGroup(maps.get("assigngrpSMS"));
						stat.setResourceName("");
						stat.setCommChannel("SMS");
						stat.setSmsNumber(maps.get("to_number_SMS").toString());
						stat.setCallSID(smsMap.get("sid"));
						stat.setSmsStatus("true");
						stat.setCallProcessStatus("true");
						stat.setNumberLevel("E");
						stat.setLevelStatus("true");
						stat.setTicketCount(maps.get("count"));
						stat.setCriteriaDtl(maps.get("priority"));
						stat.setCommTime(Utility.getCurrentDatetime(timeZone));

						ReadSplunkBean.insertCommData(stat);
						ReadSplunkBean.updateSMSData(stat);
						qrys = "update comm_status_dtls set call_process_status ='true' where upper(comm_channel)='SMS' and incident_id='"
								+ maps.get("INC") + "'";

						dbUtil.executeUpdate(qrys);
					}
				}
			}

		} catch (SQLException ex) {
			logger.error("SQL Exception in sendEscalationMsg method of EscalationCallBean : "+ex);
		} catch (Exception e) {
			logger.error("Exception in sendEscalationMsg method of EscalationCallBean : "+e);
		} finally{

			dbUtil.closeConnection(rss);
		}
	}

}
