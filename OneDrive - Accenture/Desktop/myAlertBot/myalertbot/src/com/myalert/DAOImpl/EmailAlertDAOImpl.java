package com.myalert.DAOImpl;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;

import com.myalert.model.AlertCallStatusLog;
import com.myalert.model.AlertConfiguration;
import com.myalert.model.AlertHistoryLog;
import com.myalert.model.AlertLog;
import com.myalert.model.AlertLookup;
import com.myalert.utils.DBUtil;
import com.myalert.utils.MyAlertDBConstants;

public class EmailAlertDAOImpl extends MyAlertDBConstants {

	private final static Logger logger = Logger.getLogger(EmailAlertDAOImpl.class);

	public List<AlertLookup> getAlertLookupList() {

		DBUtil dbUtil = null;
		AlertLookup alertLookup = null;
		StringBuffer lookupQueryBuf = null;

		ResultSet rss = null;

		List<AlertLookup> lookUpList = null;

		try {

			dbUtil = new DBUtil();
			lookUpList = new ArrayList<>();

			lookupQueryBuf = new StringBuffer();
			lookupQueryBuf.append("select lookup_id,alert_type_id,alert_description,assignment_grp, ");
			lookupQueryBuf.append("priority,system_name,interface_name,error_type,server_name ");
			lookupQueryBuf.append("from alert_look_up ");

			rss = dbUtil.executePreparedStatment(lookupQueryBuf.toString());

			while (rss.next()) {

				alertLookup = new AlertLookup();

				alertLookup.setLookupID(rss.getInt(LKUP_ID));
				alertLookup.setAlertTypeID(rss.getInt(ALERT_TYPE_ID));
				alertLookup.setAlertDescription(rss.getString(ALERT_DESC));
				alertLookup.setAssignmentGroup(rss.getString(ASGN_GRP));
				alertLookup.setPriority(rss.getString(PRIORITY));
				alertLookup.setSystemName(rss.getString(SYS_NAME));
				alertLookup.setInterfaceName(rss.getString(INTERFACE_NAME));
				alertLookup.setErrorType(rss.getString(ERR_TYPE));
				alertLookup.setServerName(rss.getString(SERVER_NAME));

				lookUpList.add(alertLookup);
			}

		} catch (Exception e) {

			logger.error("Exception in getAlertLookupList method of EmailAlertDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(rss);
		}
		return lookUpList;
	}

	public List<AlertLog> getUnAttendedAlerts() {

		DBUtil dbUtil = null;

		ResultSet rss = null;

		AlertLog alertLog = null;

		List<AlertLog> logList = null;

		StringBuffer buffer = null;

		try {

			dbUtil = new DBUtil();
			logList = new ArrayList<>();
			buffer = new StringBuffer();

			buffer.append("select alert_id, alert_type_id, alert_description, logged_at,resource_id ");
			buffer.append("from alert_log ");
			buffer.append("where comm_processed != 'Y' ");

			rss = dbUtil.executePreparedStatment(buffer.toString());

			while (rss.next()) {

				alertLog = new AlertLog();

				alertLog.setAlertID(rss.getString(ALERT_ID));
				alertLog.setAlertTypeID(rss.getInt(ALERT_TYPE_ID));
				alertLog.setAlertDescription(rss.getString(ALERT_DESC));
				alertLog.setLoggedAt(rss.getString(LOGGED_AT));
				alertLog.setResourceId(rss.getString(RESOURCE_ID));

				logList.add(alertLog);
			}
		} catch (Exception e) {

			logger.error("Exception in getUnAttendedAlerts method of EmailAlertDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(rss);
		}

		return logList;
	}

	@SuppressWarnings("rawtypes")
	public Map getAlertConfigurations() {

		DBUtil dbUtil = null;
		List<AlertConfiguration> configList = null, configurations = null;
		ResultSet rss = null;

		Map<String, List<AlertConfiguration>> configMap = null;
		Map resultMap = null;
		AlertConfiguration alertConfiguration = null;

		final StringBuffer configBuffer = new StringBuffer();

		String key = "";

		try {

			dbUtil = new DBUtil();
			configList = new ArrayList<>();

			configBuffer.append("select alert_config_id,alert_type_id,level_id, call_number, start_minutes, ");
			configBuffer.append(" end_minutes, comm_start_time, comm_end_time, comm_channel, enabled ");
			configBuffer.append(" from alert_config ");
			configBuffer.append(" where enabled = 'Y'");

			rss = dbUtil.executePreparedStatment(configBuffer.toString());

			configMap = new HashMap<>();
			resultMap = new HashMap();

			while (rss.next()) {

				alertConfiguration = new AlertConfiguration();

				alertConfiguration.setAlertConfigID(rss.getInt(ALERT_CONFIG_ID));
				alertConfiguration.setAlertTypeID(rss.getInt(ALERT_TYPE_ID));
				alertConfiguration.setLevelID(rss.getInt(LEVEL_ID));
				alertConfiguration.setCallNumber(rss.getString(CALL_NUMBER));
				alertConfiguration.setStartMinutes(rss.getInt(START_MINS));
				alertConfiguration.setEndMinutes(rss.getInt(END_MINS));
				alertConfiguration.setCommStartTime(rss.getString(COMM_START_TIME));
				alertConfiguration.setCommEndTime(rss.getString(COMM_END_TIME));
				alertConfiguration.setCommChannel(rss.getString(COMM_CHANNEL));
				alertConfiguration.setEnabled(rss.getString(ENABLED));

				key = alertConfiguration.getAlertTypeID()+"_"+alertConfiguration.getLevelID();

				if (configMap.containsKey(key)) {

					configMap.get(key).add(alertConfiguration);
				} else {

					configurations = new ArrayList<>();
					configurations.add(alertConfiguration);
					configMap.put(key, configurations);
				}
				configList.add(alertConfiguration);
			}

			resultMap.put("list", configList);
			resultMap.put("map", configMap);

		} catch (Exception e) {

			logger.error("Exception in getAlertConfigList method of EmailAlertDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(rss);
		}

		return resultMap;
	}

	public void insertAlertLogs(List<AlertLog> alertLogList) {

		StringBuffer insertQryBuffer = null;

		DBUtil dbUtil = null;

		Statement statement = null;
		try {

			dbUtil = new DBUtil();
			statement = dbUtil.getStatement();

			for (AlertLog alertLog : alertLogList) {

				if (statement != null) {

					insertQryBuffer = new StringBuffer();
					insertQryBuffer.append(
							"insert into alert_log(alert_id,alert_type_id,alert_description,logged_at,comm_processed)values(");
					insertQryBuffer.append("'" + alertLog.getAlertID() + "','" + alertLog.getAlertTypeID() + "','" + alertLog.getAlertDescription()
							+ "','" + alertLog.getLoggedAt() + "','N')");

					statement.addBatch(insertQryBuffer.toString());
				}

			}

			if (!alertLogList.isEmpty() && statement != null) {

				statement.executeBatch();
			}

		} catch (Exception e) {

			logger.error("Exception in insertAlertLogs method of EmailAlertDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(null);
		}
	}

	public void updateAlertLastProcessedTime(String processType, String processedDateTime, boolean firstExec) {
		StringBuffer qryBuffer = null;

		DBUtil dbUtil = null;

		Statement statement = null;
		try {

			dbUtil = new DBUtil();
			statement = dbUtil.getStatement();

			if (!firstExec) {
				qryBuffer = new StringBuffer();
				qryBuffer.append(" update alert_processed_time_log set processed_date_time ='"+processedDateTime+"' ");
				qryBuffer.append(" where process_type ='"+processType+"' ");
			}else {
				qryBuffer = new StringBuffer();
				qryBuffer.append("insert into alert_processed_time_log(process_type,processed_date_time)values(");
				qryBuffer.append("'" + processType + "','" + processedDateTime + "')");

			}

			statement.executeUpdate(qryBuffer.toString());

		} catch (Exception e) {
			logger.error("Exception in updateAlertLastProcessedTime method of EmailAlertDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(null);
		}
	}

	public String getAlertLastProcessedTime(String processType) {

		DBUtil dbUtil = null;
		ResultSet rss = null;
		String processedDateTime = "";

		StringBuffer buffer = null;

		try {

			dbUtil = new DBUtil();
			buffer = new StringBuffer();

			buffer.append("select processed_date_time ");
			buffer.append("from alert_processed_time_log ");
			buffer.append("where process_type = '" + processType + "' ");

			rss = dbUtil.executePreparedStatment(buffer.toString());

			while (rss.next()){

				processedDateTime = rss.getString("PROCESSED_DATE_TIME");
			}

		} catch (Exception e) {

			logger.error("Exception in getalertLastProcessedTime method of EmailAlertDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(rss);
		}

		return processedDateTime;
	}

	/**
	 *
	 * @param alertHistoryLogList
	 */
	public void insertAlertHistoryLog(List<AlertHistoryLog> alertHistoryLogList) {
		StringBuffer insertQryBuffer = null;

		DBUtil dbUtil = null;

		Statement statement = null;
		try {

			dbUtil = new DBUtil();
			statement = dbUtil.getStatement();

			for (AlertHistoryLog alertHistLog : alertHistoryLogList) {

				if (statement != null) {

					insertQryBuffer = new StringBuffer();
					insertQryBuffer
							.append("insert into alert_history_log(alert_id,process_type,alert_description,logged_at)values(");
					insertQryBuffer.append("'" + alertHistLog.getAlertID() + "','" + alertHistLog.getProcessType() + "','"
							+ alertHistLog.getAlertDescription() + "','" + alertHistLog.getLoggedAt() + "')");

					statement.addBatch(insertQryBuffer.toString());
				}

			}

			if (!alertHistoryLogList.isEmpty() && statement != null) {

				statement.executeBatch();
			}

		} catch (Exception e) {

			logger.error("Exception in insertAlertHistoryLog method of EmailAlertDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(null);
		}
	}

	public void insertCallStatusDetails(AlertCallStatusLog alertCallStatusLog) {

		StringBuffer insertBuffer = null;

		DBUtil dbUtil = null;
		try {

			dbUtil = new DBUtil();
			insertBuffer = new StringBuffer();

			insertBuffer.append("insert into alert_call_status_log(ALERT_ID,ALERT_TYPE_ID,ASSGN_GRP_DTL,CALL_NUMBER, ");
			insertBuffer.append("CRITERIA_DTL,call_time,level_id,CALL_SID,resource_id) ");
			insertBuffer.append("values('" + alertCallStatusLog.getAlertID() + "','"
					+ alertCallStatusLog.getAlertTypeID() + "','" + alertCallStatusLog.getAssignmentGroup() + "',");
			insertBuffer
					.append("'" + alertCallStatusLog.getCallNumber() + "','" + alertCallStatusLog.getPriority() + "',");
			insertBuffer
					.append("'" + alertCallStatusLog.getCallTime() + "','" + alertCallStatusLog.getLevelID() + "',");
			insertBuffer.append("'" + alertCallStatusLog.getCallSID() + "','" + alertCallStatusLog.getResourceId() + "')");

			dbUtil.executeUpdate(insertBuffer.toString());

		} catch (Exception e) {

			logger.error("Exception in insertCallStatusDetails method of EmailAlertDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(null);
		}
	}

	public void insertSMSStatusDetails(AlertCallStatusLog alertCallStatusLog, boolean isSMS) {

		DBUtil dbUtil = null;

		StringBuffer insertBuffer = null;

		String alertId = "";

		try {

			dbUtil = new DBUtil();

			insertBuffer = new StringBuffer();

			insertBuffer.append("insert into alert_sms_status_log(ALERT_ID,ALERT_TYPE_ID,ASSGN_GRP_DTL,SMS_NUMBER, ");
			insertBuffer.append("CRITERIA_DTL,sms_time,level_id,SMS_SID,resource_id) ");
			insertBuffer.append("values('" + alertCallStatusLog.getAlertID() + "','"
					+ alertCallStatusLog.getAlertTypeID() + "','" + alertCallStatusLog.getAssignmentGroup() + "',");
			insertBuffer
					.append("'" + alertCallStatusLog.getCallNumber() + "','" + alertCallStatusLog.getPriority() + "',");
			insertBuffer
					.append("'" + alertCallStatusLog.getCallTime() + "','" + alertCallStatusLog.getLevelID() + "',");
			insertBuffer.append("'" + alertCallStatusLog.getCallSID() +  "','" + alertCallStatusLog.getResourceId() + "')");

			dbUtil.executeUpdate(insertBuffer.toString());

			if(isSMS) {
				alertId = "'"+alertCallStatusLog.getAlertID()+"'";
			}
				updateCommProcessedStatus(alertId);

		} catch (Exception e) {

			logger.error("Exception in insertSMSStatusDetails method of EmailAlertDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(null);
		}
	}

	public boolean getSMSStatusDetails(String alertID, int levelID) {

		boolean hasRecords = false;

		DBUtil dbUtil = null;

		ResultSet rss = null;

		final StringBuffer queryBuffer = new StringBuffer();

		try {

			dbUtil = new DBUtil();

			queryBuffer.append("select 1 from alert_sms_status_log where ALERT_ID = '" + alertID +"' ");
			queryBuffer.append(" and level_id = " + levelID);

			//System.out.println("alert_sms_status_log --> "+queryBuffer.toString());

			rss = dbUtil.executePreparedStatment(queryBuffer.toString());

			if (rss.next()) {

				hasRecords = true;
			}

		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Exception in getSMSStatusDetails method of EmailAlertDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(rss);
		}

		return hasRecords;
	}

	public List<AlertCallStatusLog> getWaitingCalls() {

		List<AlertCallStatusLog> callStatusLogList = null;
		AlertCallStatusLog callStatusLog = null;
		final StringBuffer queryBuffer = new StringBuffer();

		DBUtil dbUtil = null;
		ResultSet rss = null;

		try {

			dbUtil = new DBUtil();
			callStatusLogList = new ArrayList<>();

			queryBuffer.append("select acsl.log_id as log_id, acsl.alert_id as alert_id, acsl.call_sid as sid   ");
			queryBuffer.append("from alert_call_status_log acsl, alert_config acg ");
			queryBuffer.append("where ((acsl.CALL_STATUS is null) OR ");
			queryBuffer.append(" (upper(acsl.call_status) != 'COMPLETED' AND UPPER(acsl.call_status) != 'FAILED' ");
			queryBuffer.append("  AND UPPER(acsl.call_status) != 'NO-ANSWER' AND UPPER(acsl.call_status) != 'BUSY')) ");
			queryBuffer.append("and acg.alert_type_id = acsl.alert_type_id ");
			queryBuffer.append("and acg.level_id = acsl.level_id ");
			queryBuffer.append("and acg.call_number = acsl.call_number ");
			queryBuffer.append("and upper(acg.enabled) = 'Y' ");

			rss = dbUtil.executePreparedStatment(queryBuffer.toString());

			while (rss.next()) {

				callStatusLog = new AlertCallStatusLog();

				callStatusLog.setLogID(rss.getInt(LOGID));
				callStatusLog.setAlertID(rss.getString(ALERT_ID));
				callStatusLog.setCallSID(rss.getString(SID));

				callStatusLogList.add(callStatusLog);
			}

		} catch (Exception e) {

			logger.error("Exception in updateMultiCallAlertStatus method of ReadSplunkBean : " + e);
		} finally {

			dbUtil.closeConnection(rss);
		}

		return callStatusLogList;
	}

	public void updateCallStatus(List<AlertCallStatusLog> callStatusLogList) {

		StringBuffer updateBuffer = null;

		DBUtil dbUtil = null;

		Statement statement = null;
		try {

			dbUtil = new DBUtil();
			statement = dbUtil.getStatement();

			if (statement != null) {

				for (AlertCallStatusLog alertCallStatusLog : callStatusLogList) {

					updateBuffer = new StringBuffer();

					updateBuffer.append("update alert_call_status_log ");
					updateBuffer.append("set CALL_STATUS = '" + alertCallStatusLog.getCallStatus()
							+ "', CALL_PROCESS_STATUS = 'true' ");
					updateBuffer.append("where log_id =  " + alertCallStatusLog.getLogID());

					statement.addBatch(updateBuffer.toString());
				}

				if (!callStatusLogList.isEmpty()) {

					statement.executeBatch();
				}
			}

		} catch (Exception e) {

			logger.error("Exception in updateCallStatus method of EmailAlertDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(null);
		}
	}

	public void updateCommProcessedStatus(String alertIds) {

		DBUtil dbUtil = null;
		final String updateQuery = "update alert_log set comm_processed = 'Y' where alert_id in (" + alertIds + ")";

		try {

			dbUtil = new DBUtil();
			dbUtil.executeUpdate(updateQuery);

		} catch (Exception e) {

			logger.error("Exception in updateCommProcessedStatus method of IncidentDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(null);
		}
	}
}
