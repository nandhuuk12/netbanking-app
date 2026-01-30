package com.myalert.utils;

import java.io.FileInputStream;
import java.io.InputStream;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myalert.model.AssignmentGroup;
import com.myalert.model.CommunicationAPIConfig;
import com.myalert.model.ResourceData;
import com.myalert.model.TicketSLA;

public class Configurations implements Serializable {

	private static final long serialVersionUID = 2116803298338408802L;
	private static String OS = System.getProperty("os.name").toLowerCase();
	private static Logger logger = LoggerFactory.getLogger(Configurations.class);

	public static Map<String, String> GetConfig() {
		Map<String, String> map = new HashMap<>();

		String configPath = "";
		try {
			Properties prop = new Properties();
			InputStream input = null;
			if (isWindows()) {

				//configPath = "C:\\tomcat\\properties\\sabadell\\config.properties";
				//configPath = "C:\\tomcat\\properties\\sabadell\\server\\config.properties";
//				samiksha config file path
				//configPath = "C:\\Users\\nandha.k.esakkimuthu\\Downloads\\myalertbot-Sabadell@7f99bacc900\\src\\resources\\config.properties";
				configPath = "C:\\Users\\nandha.k.esakkimuthu\\Downloads\\myalertbot-Sabadell@7f99bacc900\\src\\resources\\config.properties";
				//configPath = "E:\\myAlertBot\\config.properties";
				//configPath = "C:/Tomcat/apache-tomcat-9.0.27/properties/config.properties";
				input = new FileInputStream(configPath);
			} else if (isUnix()) {
//				this is for docker
//				configPath = "/opt/myalertbot/tomcat/properties/config.properties";
//				this is for outside docker
				configPath = "/opt/splunk/myalertbot/tomcat/properties/config.properties";
				input = new FileInputStream(configPath);
			} else if (isSolaris()) {

				configPath = "/opt/splunk/myalertbot/tomcat9/properties/config.properties";
				input = new FileInputStream(configPath);
			}

			prop.load(input);
			map.put("SplunkUserName", prop.getProperty("SplunkUserName"));
			map.put("SplunkPassword", prop.getProperty("SplunkPassword"));
			map.put("SplunkHost", prop.getProperty("SplunkHost"));
			map.put("SplunkPort", prop.getProperty("SplunkPort"));
			if (isWindows()) {
				map.put("DBurl", prop.getProperty("WindowsDBurl"));
			} else if (isUnix()) {
				map.put("DBurl", prop.getProperty("linuxDBurl"));
			} else if (isSolaris()) {
				map.put("DBurl", prop.getProperty("linuxDBurl"));
			}
			map.put("ClassforName", prop.getProperty("ClassforName"));

			map.put("scheduler", prop.getProperty("scheduler"));
			map.put("primaryscheduler", prop.getProperty("primaryscheduler"));
			map.put("resolutionSLAScheduler", prop.getProperty("resolutionSLAScheduler"));
			/*map.put("secondaryscheduler", prop.getProperty("secondaryscheduler"));
			map.put("escalationscheduler", prop.getProperty("escalationscheduler"));
			map.put("newincidentscheduler", prop.getProperty("newincidentscheduler"));
			map.put("Inprogressscheduler", prop.getProperty("Inprogressscheduler"));*/
			map.put("slaAlertScheduler", prop.getProperty("slaAlertScheduler"));
			/*map.put("srSLAAlertScheduler", prop.getProperty("srSLAAlertScheduler"));
			map.put("reAssignmentScheduler", prop.getProperty("reAssignmentScheduler"));*/
			map.put("weeklyroasterscheduler", prop.getProperty("weeklyroasterscheduler"));
			map.put("autoAssignmentScheduler",prop.getProperty("autoAssignmentScheduler"));
			map.put("srTaskScheduler",prop.getProperty("srTaskScheduler"));
			map.put("min", prop.getProperty("min"));
			map.put("newstatusthreshold", prop.getProperty("newstatusthreshold"));
			map.put("mailregex", prop.getProperty("mailregex"));

			map.put("confduration", prop.getProperty("duration"));
			map.put("threexclamation", prop.getProperty("threexclamation"));
			map.put("codegroup", prop.getProperty("codegroup"));
			map.put("priority", prop.getProperty("priority"));
			map.put("emailfolder", prop.getProperty("emailfolder"));
			map.put("eventfolder", prop.getProperty("eventFolder"));
			map.put("archivefolder", prop.getProperty("archivefolder"));
			map.put("processingfolder", prop.getProperty("processingfolder"));
			map.put("archivedfile", prop.getProperty("archivedfile"));
			map.put("callMsg", prop.getProperty("primarycallmsg"));
			map.put("DBusername", prop.getProperty("DBusername"));
			map.put("DBpassword", prop.getProperty("DBpassword"));
			map.put("snowHost", prop.getProperty("snow_host"));
			map.put("snowUser", prop.getProperty("snow_usr"));
			map.put("snowPwd", prop.getProperty("snow_pwd"));
			map.put("snowUrlGet", prop.getProperty("snow_url_get"));
			map.put("snowSCReqItemUrlGet", prop.getProperty("snow_sc_req_item_url_get"));
			map.put("snowSCTaskUrlGet", prop.getProperty("snow_sc_task_url_get"));
			map.put("configPath", configPath);
			map.put("snowTimeZone", prop.getProperty("snowTimeZone"));
			map.put("slacallmsg", prop.getProperty("slacallmsg"));
			map.put("slaSMS", prop.getProperty("slaSMS"));
			map.put("res_slacallmsg", prop.getProperty("res_slacallmsg"));
			map.put("res_slaSMS", prop.getProperty("res_slaSMS"));
			map.put("srSLACallMsg", prop.getProperty("srSLACallMsg"));
			map.put("IncidentTypeClass", prop.getProperty("IncidentTypeClass"));
			map.put("archivedtimestamp", prop.getProperty("archivedtimestamp"));
			map.put("incidentstart", prop.getProperty("incidentstart"));
			map.put("assignment", prop.getProperty("assignment"));
			map.put("opened_at", prop.getProperty("opened_at"));
			map.put("incident_state", prop.getProperty("incident_state"));
			map.put("short_description", prop.getProperty("short_description"));
			map.put("alertCallMsg", prop.getProperty("alertCallMsg"));
			map.put("alertscheduler", prop.getProperty("alertscheduler"));
			map.put("mailsubjectregex", prop.getProperty("mailsubjectregex"));
			map.put("email_call_type", prop.getProperty("email_call_type"));
			map.put("ews_mail_class", prop.getProperty("ews_mail_class"));
			map.put("outlook_mail_class", prop.getProperty("outlook_mail_class"));
			map.put("ews_mail_user", prop.getProperty("ews_mail_user"));
			map.put("ews_mail_password", prop.getProperty("ews_mail_password"));
			map.put("ews_mail_uri", prop.getProperty("ews_mail_uri"));
			map.put("emailscheduler", prop.getProperty("emailscheduler"));
			map.put("autoAssignment", prop.getProperty("autoAssignment"));
			map.put("snowUrlAutoAssign", prop.getProperty("snow_auto_assign_uri"));
			map.put("defaultAssGroupName", prop.getProperty("default_assg_group_name"));
			map.put("snowQueryConstrain", prop.getProperty("snowQueryConstrain"));
			map.put("snowAutoAssignUrl",prop.getProperty("snow_url_auto_assign"));
			map.put("snowServiceCatalogUpdate",prop.getProperty("snow_service_catalog_update"));
			map.put("autoAssignmentMode", prop.getProperty("autoAssignmentMode"));
			map.put("smsMessage", prop.getProperty("smsMessage"));
			map.put("updateMessage", prop.getProperty("updateMessage"));
			map.put("escalationMessage", prop.getProperty("escalationMessage"));
			map.put("escalationMessageSecondLevel", prop.getProperty("escalationMessageSecondLevel"));
			map.put("secondAssignee", prop.getProperty("secondAssignee"));
			map.put("escalationAssignee", prop.getProperty("escalationAssignee"));
			map.put("isAutoAssignmentAllowed", prop.getProperty("isAutoAssignmentAllowed"));
			map.put("assignmentGrpMLPrediction", prop.getProperty("assignmentGrpMLPrediction"));
			map.put("assigneeMLPrediction", prop.getProperty("assigneeMLPrediction"));
			map.put("assignmentGrpMLUrl", prop.getProperty("assignmentGrpMLUrl"));
			map.put("assigneeMLUrl", prop.getProperty("assigneeMLUrl"));
			map.put("gmailHost", prop.getProperty("gmailHost"));
			map.put("gmailUser", prop.getProperty("gmailUser"));
			map.put("gmailPassword", prop.getProperty("gmailPassword"));
			map.put("gmailProtocol", prop.getProperty("gmailProtocol"));
			map.put("callerId", prop.getProperty("callerId"));
			map.put("snowIncidentUrl", prop.getProperty("snowIncidentUrl"));
			map.put("createIncident", prop.getProperty("createIncident"));
			map.put("gmailscheduler", prop.getProperty("gmailscheduler"));
			map.put("gmailalertscheduler", prop.getProperty("gmailalertscheduler"));
			map.put("maxMLConfidence", prop.getProperty("maxMLConfidence"));
			map.put("teamsChannelMsg", prop.getProperty("teamsChannelMsg"));
			map.put("teamsChannelAssignmentMsg", prop.getProperty("teamsChannelAssignmentMsg"));
			map.put("ews_mail_event_user", prop.getProperty("ews_mail_event_user"));
			map.put("ews_mail_event_password", prop.getProperty("ews_mail_event_password"));
			map.put("eventnotifyscheduler", prop.getProperty("eventnotifyscheduler"));
			map.put("eventnotifyschedulerCorn", prop.getProperty("eventnotifyschedulerCorn"));
			map.put("eventcommentscheduler", prop.getProperty("eventcommentscheduler"));
			map.put("eventcommentschedulerCorn", prop.getProperty("eventcommentschedulerCorn"));
			map.put("eventAlertMsg", prop.getProperty("eventAlertMsg"));
			map.put("criticalIncUpdateScheduler", prop.getProperty("criticalIncUpdateScheduler"));
			map.put("criticalIncUpdateCron", prop.getProperty("criticalIncUpdateCron"));
			map.put("criticalAlertMsg", prop.getProperty("criticalAlertMsg"));
			map.put("emailTemplatePath", prop.getProperty("eventMailTemplatePath"));
			map.put("eventCommentTemplatePath", prop.getProperty("eventMailTemplatePath"));
			map.put("gmailSmtpHost", prop.getProperty("gmailSmtpHost"));
			map.put("gmailSmtpPort", prop.getProperty("gmailSmtpPort"));
			map.put("gmailSmtpSSLEnable", prop.getProperty("gmailSmtpSSLEnable"));
			map.put("gmailSmtpAuth", prop.getProperty("gmailSmtpAuth"));
			map.put("gmailSocketFactoryFallback", prop.getProperty("gmailSocketFactoryFallback"));
			map.put("gmailSocketFactoryClass", prop.getProperty("gmailSocketFactoryClass"));
			map.put("eventMailTemplate", prop.getProperty("eventMailTemplate"));
			map.put("outageUpdateFailoverServerUrl", prop.getProperty("outageUpdateFailoverServerUrl"));
			map.put("OutageMailSubject", prop.getProperty("OutageMailSubject"));
			map.put("slaTeamsSMS", prop.getProperty("slaTeamsSMS"));
			map.put("response_slaTeamsSMS", prop.getProperty("response_slaTeamsSMS"));
			map.put("servicenowVendorList", prop.getProperty("servicenowVendorList"));
			map.put("GchatTimeInterval", prop.getProperty("GchatTimeInterval"));
			map.put("snow_mulesoft_generic_url", prop.getProperty("snow_mulesoft_generic_url"));
			map.put("client_secret", prop.getProperty("client_secret"));
			map.put("client_id", prop.getProperty("client_id"));
			map.put("snow_mulesoft_host", prop.getProperty("snow_mulesoft_host"));
			map.put("snow_mulesoft_incident_create", prop.getProperty("snow_mulesoft_incident_create"));
			map.put("snow_mulesoft_incident_update", prop.getProperty("snow_mulesoft_incident_update"));
			map.put("snow_mulesoft_incident_host", prop.getProperty("snow_mulesoft_incident_host"));
			map.put("snow_mulesoft_task_update", prop.getProperty("snow_mulesoft_task_update"));
			map.put("snow_mulesoft_task_update_host", prop.getProperty("snow_mulesoft_task_update_host"));


			map.put("jiraUser", prop.getProperty("jiraUser"));
			map.put("jiraToken", prop.getProperty("jiraToken"));
			map.put("jiraIssueFetchURL",prop.getProperty("jiraIssueFetchURL"));
			map.put("jiraUpdateIssueURL",prop.getProperty("jiraUpdateIssueURL"));
			map.put("pythonUrl",prop.getProperty("pythonUrl"));
			map.put("eventAlertMsgSpanish",prop.getProperty("eventAlertMsgSpanish"));
			map.put("phoneCode",prop.getProperty("phoneCode"));
			map.put("twilioSpanishUrl",prop.getProperty("twilioSpanishUrl"));
			map.put("pythonUpdateUrl",prop.getProperty("pythonUpdateUrl"));
			map.put("jira_user",prop.getProperty("jira_user"));
			map.put("p1_sla",prop.getProperty("p1_sla"));
			map.put("p2_sla",prop.getProperty("p2_sla"));
			map.put("p3_sla",prop.getProperty("p3_sla"));
			map.put("p_sla",prop.getProperty("p_sla"));
			map.put("escalation_comment_msg",prop.getProperty("escalation_comment_msg"));
			map.put("initial_comment_msg",prop.getProperty("initial_comment_msg"));
			map.put("makecall",prop.getProperty("makecall"));
			map.put("sendsms",prop.getProperty("sendsms"));
			map.put("webhookHeighPriority", prop.getProperty("webhookHeighPriority"));
			map.put("teamsChannelGroupMsg", prop.getProperty("teamsChannelGroupMsg"));
			map.put("processTicketIfGT", prop.getProperty("processTicketIfGT"));


			input.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return map;
	}

	public static Map<String, String> getConfigFromDB(String Channel, Map<String, String> dmap) {
		Map<String, String> dtlmap = new HashMap<>();
		Map<String, String> map = GetConfig();
		Connection connect = null;
		PreparedStatement pstmts = null;
		ResultSet rss = null;

		final StringBuffer queryBuf = new StringBuffer();

		queryBuf.append("SELECT *, ");
		queryBuf.append("    CASE ");
		queryBuf.append(
				"        WHEN b.work_end_time > b.work_start_time THEN (CONCAT(DATE(NOW()), ' ', b.work_start_time)) ");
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
		queryBuf.append(
				"        WHEN b.work_end_time > b.work_start_time THEN (CONCAT(DATE(NOW()), ' ', b.work_start_time)) ");
		queryBuf.append("        ELSE (CONCAT(DATE_ADD(NOW(), INTERVAL - 1 DAY), ");
		queryBuf.append("                ' ', ");
		queryBuf.append("                b.work_start_time)) ");
		queryBuf.append("    END AS `b.starttime`, ");
		queryBuf.append("    CASE ");
		queryBuf.append(
				"        WHEN b.work_end_time < b.work_start_time THEN (CONCAT(DATE(NOW()), ' ', b.work_end_time)) ");
		queryBuf.append("        ELSE (CONCAT(DATE(NOW()), ' ', b.work_end_time)) ");
		queryBuf.append("    END AS `b.endtime` ");
		queryBuf.append("FROM ");
		queryBuf.append("    call_config b ");
		queryBuf.append("WHERE ");
		queryBuf.append("    b.source_dtl = '" + dmap.get("source") + "' ");
		queryBuf.append("        AND b.criteria_dtl = '" + dmap.get("priority") + "' ");
		queryBuf.append("        AND b.assgn_grp_dtl = '" + dmap.get("assignment_group") + "' ");
		queryBuf.append("HAVING ((NOW() > `b.starttime1` ");
		queryBuf.append("    AND NOW() < `b.endtime1`) ");
		queryBuf.append("    OR (NOW() > `b.starttime` ");
		queryBuf.append("    AND NOW() < `b.endtime`)) ");

		final StringBuffer smsQueryBuf = new StringBuffer();

		smsQueryBuf.append("SELECT *, ");
		smsQueryBuf.append("    CASE ");
		smsQueryBuf.append(
				"        WHEN b.work_end_time > b.work_start_time THEN (CONCAT(DATE(NOW()), ' ', b.work_start_time)) ");
		smsQueryBuf.append("        ELSE (CONCAT(NOW(), ' ', b.work_start_time)) ");
		smsQueryBuf.append("    END AS `b.starttime1`, ");
		smsQueryBuf.append("    CASE ");
		smsQueryBuf.append("        WHEN ");
		smsQueryBuf.append("            b.work_end_time < b.work_start_time ");
		smsQueryBuf.append("        THEN ");
		smsQueryBuf.append("            (CONCAT(DATE_ADD(NOW(), INTERVAL + 1 DAY), ");
		smsQueryBuf.append("                    ' ', ");
		smsQueryBuf.append("                    b.work_end_time)) ");
		smsQueryBuf.append("        ELSE (CONCAT(DATE(NOW()), ' ', b.work_end_time)) ");
		smsQueryBuf.append("    END AS `b.endtime1`, ");
		smsQueryBuf.append("    CASE ");
		smsQueryBuf.append(
				"        WHEN b.work_end_time > b.work_start_time THEN (CONCAT(DATE(NOW()), ' ', b.work_start_time)) ");
		smsQueryBuf.append("        ELSE (CONCAT(DATE_ADD(NOW(), INTERVAL - 1 DAY), ");
		smsQueryBuf.append("                ' ', ");
		smsQueryBuf.append("                b.work_start_time)) ");
		smsQueryBuf.append("    END AS `b.starttime`, ");
		smsQueryBuf.append("    CASE ");
		smsQueryBuf.append(
				"        WHEN b.work_end_time < b.work_start_time THEN (CONCAT(DATE(NOW()), ' ', b.work_end_time)) ");
		smsQueryBuf.append("        ELSE (CONCAT(DATE(NOW()), ' ', b.work_end_time)) ");
		smsQueryBuf.append("    END AS `b.endtime` ");
		smsQueryBuf.append("FROM ");
		smsQueryBuf.append("    sms_config b ");
		smsQueryBuf.append("WHERE ");
		smsQueryBuf.append("    b.source_dtl = '" + dmap.get("source") + "' ");
		smsQueryBuf.append("        AND b.criteria_dtl = '" + dmap.get("priority") + "' ");
		smsQueryBuf.append("        AND b.assgn_grp_dtl = '" + dmap.get("assignment_group") + "' ");
		smsQueryBuf.append("HAVING ((NOW() > `b.starttime1` ");
		smsQueryBuf.append("    AND NOW() < `b.endtime1`) ");
		smsQueryBuf.append("    OR (NOW() > `b.starttime` ");
		smsQueryBuf.append("    AND NOW() < `b.endtime`)) ");

		try {
			String url = map.get("DBurl");
			String username = map.get("DBusername");
			String password = map.get("DBpassword");
			Class.forName(map.get("ClassforName"));
			connect = DriverManager.getConnection(url, username, password);

			if ("call".equals(Channel)) {

				pstmts = connect.prepareStatement(queryBuf.toString());
				rss = pstmts.executeQuery();
				if (rss.next()) {
					dtlmap.put("source", rss.getString(1));
					dtlmap.put("criteria", rss.getString(2));
					dtlmap.put("assigngrp", rss.getString(3));
					dtlmap.put("callurl", rss.getString(4));
					dtlmap.put("ACCOUNT_SID", rss.getString(5));
					dtlmap.put("AUTH_TOKEN", rss.getString(6));
					dtlmap.put("from_number", rss.getString(7));
					dtlmap.put("primary_number", rss.getString(8));
					dtlmap.put("secondary_number", rss.getString(9));
					dtlmap.put("escalation_number", rss.getString(10));
					dtlmap.put("startTime", rss.getString(13));
					dtlmap.put("endTime", rss.getString(14));
					if ("true".equalsIgnoreCase(rss.getString(16))) {
						dtlmap.put("callstatus", "true");
					} else {
						dtlmap.put("callstatus", "false");
					}
				}
			} else if ("sms".equals(Channel)) {

				pstmts = connect.prepareStatement(smsQueryBuf.toString());
				rss = pstmts.executeQuery();
				if (rss.next()) {
					dtlmap.put("source", rss.getString(1));
					dtlmap.put("criteria", rss.getString(2));
					dtlmap.put("assigngrpSMS", rss.getString(3));
					dtlmap.put("ACCOUNT_SID_SMS", rss.getString(4));
					dtlmap.put("AUTH_TOKEN_SMS", rss.getString(5));
					dtlmap.put("from_number_SMS", rss.getString(6));
					dtlmap.put("primary_number_SMS", rss.getString(7));
					dtlmap.put("secondary_number_SMS", rss.getString(8));
					dtlmap.put("escalation_number_SMS", rss.getString(9));
					dtlmap.put("startTime_SMS", rss.getString(12));
					dtlmap.put("endTime_SMS", rss.getString(13));
					if ("true".equalsIgnoreCase(rss.getString(15))) {
						dtlmap.put("smsstatus", "true");
					} else {
						dtlmap.put("smsstatus", "false");
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				if (rss != null) {
					rss.close();
				}
				if (pstmts != null) {
					pstmts.close();
				}
				if (connect != null) {
					connect.close();
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return dtlmap;

	}

	public static String getSnowFilterQuery() {

		DBUtil dbUtil = null;
		ResultSet rss = null;
		StringBuffer filterQuery = new StringBuffer();
		try {

			dbUtil = new DBUtil();
			String qry = "SELECT Queue_name FROM myalertbot.assignment_group_mapping where sys_id !=''";

			rss = dbUtil.executePreparedStatment(qry);
			while (rss.next()) {
				if (filterQuery.length() > 0) {
					filterQuery.append(",");
				}
				filterQuery.append(rss.getString(1));
			}

		} catch (Exception e) {
			System.err.println(e.getMessage());
			logger.error("Exception in getSnowFilterQuery method of Configurations : " + e);
		} finally {
			dbUtil.closeConnection(rss);
		}
		return filterQuery.toString();

	}

	public static List<AssignmentGroup> getAssignmentGroups() {

		DBUtil dbUtil = null;
		ResultSet rss = null;
		AssignmentGroup group = null;
		List<AssignmentGroup> groups = null;
		try {

			groups = new ArrayList<>();
			dbUtil = new DBUtil();
			String qry = "SELECT mapping_id,Queue_name,sys_id,app_grp FROM myalertbot.assignment_group_mapping "
					+ "where sys_id !=''";

			rss = dbUtil.executePreparedStatment(qry);
			while (rss.next()) {

				group = new AssignmentGroup();
				group.setMappingId(rss.getInt("mapping_id"));
				group.setGroupName(rss.getString("Queue_name"));
				group.setSnowSysId(rss.getString("sys_id"));
				group.setApplicationGroup(rss.getString("app_grp"));

				groups.add(group);
			}

		} catch (Exception e) {

			logger.error("Exception in getAssignmentGroups method of Configurations : " + e);
		} finally {

			dbUtil.closeConnection(rss);
		}

		return groups;
	}

	public static CommunicationAPIConfig getCommunicationAPIConfig() {

		CommunicationAPIConfig apiConfig = null;
		DBUtil dbUtil = null;
		ResultSet rs = null;

		final StringBuffer apiConfigBuffer = new StringBuffer();

		try {

			apiConfigBuffer
					.append("select CALL_URL,CALL_ACCOUNT_SID,CALL_AUTH_TOKEN,CALL_FROM_NUMBER  from commapi_config ");
			dbUtil = new DBUtil();

			rs = dbUtil.executePreparedStatment(apiConfigBuffer.toString());

			while (rs.next()) {

				apiConfig = new CommunicationAPIConfig();
				apiConfig.setCallUrl(rs.getString("CALL_URL"));
				apiConfig.setCallAccountSID(rs.getString("CALL_ACCOUNT_SID"));
				apiConfig.setAuthToken(rs.getString("CALL_AUTH_TOKEN"));
				apiConfig.setCallFromNumber(rs.getString("CALL_FROM_NUMBER"));
			}
		} catch (Exception e) {

			logger.error("Exception in getCommunicationAPIConfig method of Configurations : " + e);
		} finally {

			dbUtil.closeConnection(rs);
		}

		return apiConfig;
	}

	public static Map<String, TicketSLA> getTicketSLA() {

		Map<String, TicketSLA> slaMap = null;
		DBUtil dbUtil = null;
		TicketSLA ticketSLA = null;
		ResultSet rs = null;

		final StringBuffer queryBuf = new StringBuffer();

		try {

			dbUtil = new DBUtil();
			slaMap = new HashMap<>();

			queryBuf.append(
					"select priority, sla_minutes, amber_percentage, red_percentage,soundAlert_percentage from ticket_sla ");

			rs = dbUtil.executePreparedStatment(queryBuf.toString());

			while (rs.next()) {

				ticketSLA = new TicketSLA();
				ticketSLA.setPriority(rs.getString("priority"));
				ticketSLA.setSlaMinutes(rs.getInt("sla_minutes"));
				ticketSLA.setAmberPercent(rs.getInt("amber_percentage"));
				ticketSLA.setRedPercent(rs.getInt("red_percentage"));
				ticketSLA.setAlertThresholdPercent(rs.getInt("soundAlert_percentage"));

				slaMap.put(ticketSLA.getPriority(), ticketSLA);
			}
		} catch (Exception e) {

			logger.error("Exception in getTicketSLA method of SLAAlertDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(rs);
		}

		return slaMap;
	}

public static Map<String,String> getReportsConfigNames(){

		Map<String,String> reportsConfigMap = null;
		DBUtil dbUtil = null;
		ResultSet rs = null;

		final StringBuffer queryBuf = new StringBuffer();

		try{

			dbUtil = new DBUtil();
			reportsConfigMap = new HashMap<>();

			queryBuf.append("select filter_options from myalertbot.myalert_reports_config");

			rs = dbUtil.executePreparedStatment(queryBuf.toString());

			while(rs.next()){

				reportsConfigMap.put(rs.getString(1),rs.getString(1));
			}
		}catch(Exception e){

			logger.error("Exception in getReportsConfigNames method of Configurations : "+ e);
		}finally{

			dbUtil.closeConnection(rs);
		}

		return reportsConfigMap;
	}



public static  String getProcedureName(String filterValue){

	DBUtil dbUtil = null;
	ResultSet rs = null;

	final StringBuffer queryBuf = new StringBuffer();
	String dbProcedureName= "";
	try{

		dbUtil = new DBUtil();
		queryBuf.append("select db_procedure_name from myalertbot.myalert_reports_config where ");
		queryBuf.append("filter_options='"+filterValue+"'");

		rs = dbUtil.executePreparedStatment(queryBuf.toString());

		while(rs.next()){

			dbProcedureName = rs.getString(1);
		}
	}catch(Exception e){

		logger.error("Exception in getReportsConfigNames method of Configurations : "+ e);
	}finally{

		dbUtil.closeConnection(rs);
	}

	return dbProcedureName;
}

	public static boolean isWindows() {

		return (OS.indexOf("win") >= 0);

	}

	public static boolean isMac() {

		return (OS.indexOf("mac") >= 0);

	}

	public static boolean isUnix() {

		return (OS.indexOf("nix") >= 0 || OS.indexOf("nux") >= 0 || OS.indexOf("aix") > 0);

	}

	public static boolean isSolaris() {

		return (OS.indexOf("sunos") >= 0);

	}

	public static List<ResourceData> getResourceDetails() {

		List<ResourceData> resourceDataList = new ArrayList<>();
		DBUtil dbUtil = null;
		ResultSet resultSet = null;

		final StringBuilder builder = new StringBuilder();

		try {

			dbUtil = new DBUtil();
			builder.append(
					"select resource_id, resource_name, assignment_group, application,phone_number,created_time,last_updated_time from myalertbot.resource_dtls ");

			resultSet = dbUtil.executePreparedStatment(builder.toString());

			while (resultSet.next()) {
				resourceDataList.add(ResourceData.builder()
						.resourceId(resultSet.getString("resource_id"))
						.resourceName(resultSet.getString("resource_name"))
						.assignmentGroup(resultSet.getString("assignment_group"))
						.application(resultSet.getString("application"))
						.phoneNumber(resultSet.getString("phone_number"))
						.createdTime(resultSet.getString("created_time"))
						.lastUpdatedTime(resultSet.getString("last_updated_time"))
						.build());


			}
		} catch (Exception e) {

			logger.error("Exception in getResourceDetails method for Auto assignment : " + e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(resultSet);
		}

		return resourceDataList;
	}
}
