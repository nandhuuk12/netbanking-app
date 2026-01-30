package com.myalert.DAOImpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.myalert.model.CallAlertBean;
import com.myalert.model.CallAlertRouterBean;
import com.myalert.model.CallAlertStatusBean;
import com.myalert.model.CallStatus;
import com.myalert.model.CallStatusResponse;
import com.myalert.model.DescriptionLookup;
import com.myalert.model.Incident;
import com.myalert.utils.DBUtil;
import com.myalert.utils.Utility;


@Component
public class CallAlertDAOImpl {

    private static final String  INSERT_QUERY= "insert into myalertbot.call_alert_config (alert_id,week_start_date,week_end_date," +
            "app_grp_dtl,ASSGN_GRP_DTL,application_dtl,CRITERIA_DTL,start_minutes,end_minutes,call_number,offset,call_start_time," +
            "call_end_time,time_zone,start_day,end_day,ENABLED,COMM_CHANNEL, resource_id) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

	private final static Logger logger = LoggerFactory.getLogger(CallAlertDAOImpl.class);
	private final static String DELIMITER = "_",CALL_ALERT="Y",REASSIGNED = "ReAssigned",
			                    RESOLVED="Resolved",CLOSED="Closed",CANCELLED="Canceled",ONHOLD="On Hold", PENDINGFORINFO="Pending";

	public Map<Object,Object> getCallAlertConfig(boolean reAssignment, String currentDate){

		DBUtil dbUtil = null;
		ResultSet rs = null;
		CallAlertBean callAlertBean = null;

		Map<String,List<CallAlertBean>> configMap=new HashMap<>();
		Map<Object,Object> resultMap=new HashMap<>();
		List <CallAlertBean> alertList = new ArrayList<>(), configList = null;

		StringBuffer buffer = new StringBuffer();
		String key="", tableName = "";


		try{

			dbUtil = new DBUtil();

            if(reAssignment){
                tableName = "reassign_alert_config";
                buffer.append("select alert_id, week_start_date,week_end_date ,app_grp_dtl,ASSGN_GRP_DTL,application_dtl,CRITERIA_DTL ,start_minutes, ");
                buffer.append("end_minutes,call_number,offset,call_start_time,call_end_time,time_zone,start_day,end_day, enabled,description_flag,resource_id from ")
                        .append(tableName).append(" where '"+currentDate+"' between week_start_date and week_end_date and enabled='")
                        .append(CALL_ALERT).append("'");
            }else{

				tableName = "call_alert_config";
                buffer.append("select alert_id,week_start_date,week_end_date,app_grp_dtl,ASSGN_GRP_DTL,application_dtl,CRITERIA_DTL ,start_minutes,");
                buffer.append("end_minutes,call_number,offset,call_start_time,call_end_time,time_zone,start_day,end_day,enabled,description_flag,resource_id,COMM_CHANNEL from ")
                        .append(tableName)
                        .append(" where '"+currentDate+"' between week_start_date and week_end_date and enabled='")
                        .append(CALL_ALERT).append("'");
			}

			rs = dbUtil.executePreparedStatment(buffer.toString());

			while(rs.next()){

				callAlertBean = new CallAlertBean();
				callAlertBean.setAlertId(rs.getLong("alert_id"));
				callAlertBean.setApplicationGroup(rs.getString("app_grp_dtl"));
				callAlertBean.setAssignmentGroup(rs.getString("ASSGN_GRP_DTL"));
				callAlertBean.setPriority(rs.getString("CRITERIA_DTL"));
				callAlertBean.setStartMinutes(rs.getLong("start_minutes"));
				callAlertBean.setEndMinutes(rs.getLong("end_minutes"));
				callAlertBean.setCallNumber(rs.getString("call_number"));
				callAlertBean.setEnabled(rs.getString("enabled"));
				callAlertBean.setOffset(rs.getInt("offset"));
				callAlertBean.setCallStartTime(rs.getString("call_start_time"));
				callAlertBean.setCallEndTime(rs.getString("call_end_time"));
                callAlertBean.setWeekStartDate(rs.getString("week_start_date"));
                callAlertBean.setWeekEndDate(rs.getString("week_end_date"));
                callAlertBean.setStartDay(rs.getInt("start_day"));
                callAlertBean.setEndDay(rs.getInt("end_day"));
                callAlertBean.setApplication(rs.getString("application_dtl"));
                callAlertBean.setDescriptionLookupFlag(rs.getString("description_flag"));
				callAlertBean.setResourceId(rs.getString("resource_id"));
				callAlertBean.setCommChannel(rs.getString("COMM_CHANNEL"));

                key = String.format("%s%s%s%s%s%s%d", callAlertBean.getAssignmentGroup(), DELIMITER,callAlertBean.getApplication(),
                        DELIMITER,callAlertBean.getPriority(), DELIMITER, callAlertBean.getAlertId());

				if(configMap.containsKey(key)){

					configMap.get(key).add(callAlertBean);
				}else{

					configList = new ArrayList<>();
					configList.add(callAlertBean);

					configMap.put(key,configList);
				}

				alertList.add(callAlertBean);

			}

			resultMap.put("list", alertList);
			resultMap.put("map", configMap);

		}catch(Exception e){

			logger.error("Exception in getCALLAlertConfig method of CallAlertDAOImpl : "+ e.getLocalizedMessage(), e);
		}finally{

			dbUtil.closeConnection(rs);
		}

		return resultMap;
	}




	public void insertCallCommStatus(CallAlertStatusBean alertStatusBean) {

		final StringBuffer insertBuffer = new StringBuffer();
		DBUtil dbUtil = null;

		try {

			dbUtil = new DBUtil();
			insertBuffer.append("insert into call_alert_status_dtls(INCIDENT_ID,ASSGN_GRP_DTL,CALL_NUMBER, ");
			insertBuffer.append("COMM_CHANNEL,CRITERIA_DTL,call_time,alert_id,CALL_SID,resource_id) ");
			insertBuffer.append(
					"values('" + alertStatusBean.getIncidentNo() + "','" + alertStatusBean.getAssignmentGroup() + "',");
			insertBuffer
					.append("'" + alertStatusBean.getCallNumber() + "','" + alertStatusBean.getCommChannel() + "',");
			insertBuffer.append("'" + alertStatusBean.getCriteriaDtl() + "','" + alertStatusBean.getCallTime() + "','"
					+ alertStatusBean.getAlertId() + "',");
			insertBuffer.append("'" + alertStatusBean.getCallSID() +"','" +alertStatusBean.getResourceId()+ "')");

			logger.info("insertCallCommStatus query >> " + insertBuffer.toString());

			dbUtil.executeUpdate(insertBuffer.toString());

		} catch (Exception e) {

			logger.error("Exception in insertCallCommStatus method of CallAlertDAOImpl : " + e.getLocalizedMessage(), e);
		} finally {

			dbUtil.closeConnection(null);
		}
	}

	public boolean getCallAlertStatus(String incidentNumber){

		final StringBuffer queryBuffer = new StringBuffer();
		DBUtil dbUtil = null;
		ResultSet rs = null;

		boolean resultFound = false;

		try{

			dbUtil = new DBUtil();
			queryBuffer.append("select * from call_alert_status_dtls where incident_id = '").append(incidentNumber).append("'").append(" and alert_id=").append(2);
			rs = dbUtil.executePreparedStatment(queryBuffer.toString());

			while(rs.next()){

				resultFound = true;
			}

		}catch(Exception e){

			logger.error("Exception in getCallAlertStatus method of CallAlertDAOImpl : "+ e.getLocalizedMessage(), e);
		}finally{

			dbUtil.closeConnection(rs);
		}

		return resultFound;
	}

    public List<Incident> getIncidentListForMultiCall(){

		DBUtil dbUtil = null;
		ResultSet rs = null;
		Incident incident =  null;

		List<Incident> incidentList = new ArrayList<>();
		StringBuffer buffer = new StringBuffer();
		try{

			dbUtil = new DBUtil();

            buffer.append("select incident_id, short_description, ASSGN_GRP_DTL,application_dtl,PRIORITY ,INCIDENT_STATUS,");
			buffer.append("created_at, logged_at , assigned_to, old_incident_status, comments_flag from incidentlog ");
			buffer.append("where INCIDENT_STATUS not in ('"+RESOLVED+"','"+CLOSED+"','"+REASSIGNED+"','"+CANCELLED+"','"+ONHOLD+"','" + PENDINGFORINFO + "')");
			buffer.append("and comm_processed != 'Y' OR comments_flag != 'Y' ");

			rs = dbUtil.executePreparedStatment(buffer.toString());

			while(rs.next()){

				incident = new Incident();
				incident.setNumber(rs.getString("incident_id"));
				incident.setShort_description(rs.getString("short_description"));
				incident.setAssignedGroup(rs.getString("ASSGN_GRP_DTL"));
				incident.setAssigned_to(rs.getString("assigned_to"));
				incident.setPriority(rs.getString("PRIORITY"));
				incident.setIncident_state(rs.getString("INCIDENT_STATUS"));
				incident.setOpened_at(rs.getString("created_at"));
				incident.setLogged_at(rs.getString("logged_at"));
				incident.setOldIncidentState(rs.getString("old_incident_status"));
                incident.setApplication(rs.getString("application_dtl"));
                incident.setIsCommentUpdate(rs.getString("comments_flag"));

				incidentList.add(incident);
			}

		}catch(Exception e){

			logger.error("Exception in getIncidentListForMultiCall mehtod of CallAlertDAOImpl : "+ e.getLocalizedMessage(), e);
		}finally{

			dbUtil.closeConnection(rs);
		}

		return incidentList;
	}

    public Map<Object, Object> getCallAlertConfigForWeekRoaster(String currentWeekStartDate, String currentWeekEndDate, String nextWeekStartDate,
                                                                String nextWeekEndDate, String secondNextWeekStartDate, String secondNextWeekEndDate) {

        DBUtil dbUtil = null;
        ResultSet rs = null;

        List<com.myalert.model.CallAlertRouterBean> currentWeekAlertList = new ArrayList<>();
        List<com.myalert.model.CallAlertRouterBean> nextWeekAlertList = new ArrayList<>();
        List<com.myalert.model.CallAlertRouterBean> secondNextWeekAlertList = new ArrayList<>();
        Map<Object, Object> resultMap = new HashMap<>();

        StringBuffer buffer = new StringBuffer();

        try {

            dbUtil = new DBUtil();

            buffer.append("select alert_id, app_grp_dtl,ASSGN_GRP_DTL,application_dtl,CRITERIA_DTL ,start_minutes, ");
            buffer.append("week_start_date, week_end_date,time_zone,start_day ,end_day, ");
            buffer.append("end_minutes,call_number,offset,call_start_time,call_end_time, ");
            buffer.append("enabled,COMM_CHANNEL, resource_id from call_alert_config where enabled='" + CALL_ALERT + "'");

            rs = dbUtil.executePreparedStatment(buffer.toString());

            while (rs.next()) {

                if (currentWeekStartDate.equalsIgnoreCase(rs.getString("week_start_date")) && currentWeekEndDate.equalsIgnoreCase(rs.getString("week_end_date"))) {
                    currentWeekAlertList.add(setCallAlertBean(rs));
                }

                if (nextWeekStartDate.equalsIgnoreCase(rs.getString("week_start_date")) && nextWeekEndDate.equalsIgnoreCase(rs.getString("week_end_date"))) {
                    nextWeekAlertList.add(setCallAlertBean(rs));
                }
                if (secondNextWeekStartDate.equalsIgnoreCase(rs.getString("week_start_date")) && secondNextWeekEndDate.equalsIgnoreCase(rs.getString("week_end_date"))) {
                    secondNextWeekAlertList.add(setCallAlertBean(rs));
                }
            }
            resultMap.put("currentWeek", currentWeekAlertList);
            resultMap.put("nextWeek", nextWeekAlertList);
            resultMap.put("secondNextWeek", secondNextWeekAlertList);
        } catch (Exception e) {

            logger.error("Exception in getCallAlertConfigForWeekRoaster method of CallAlertDAOImpl : " + e);
        } finally {

            dbUtil.closeConnection(rs);
        }

        return resultMap;

    }

    private CallAlertRouterBean setCallAlertBean(ResultSet rs) throws SQLException {
        CallAlertRouterBean callAlertBean = new com.myalert.model.CallAlertRouterBean();
        callAlertBean.setAlertId(rs.getLong("alert_id"));
        callAlertBean.setApplicationGroup(rs.getString("app_grp_dtl"));
        callAlertBean.setAssignmentGroup(rs.getString("ASSGN_GRP_DTL"));
        callAlertBean.setPriority(rs.getString("CRITERIA_DTL"));
        callAlertBean.setStartMinutes(rs.getLong("start_minutes"));
        callAlertBean.setEndMinutes(rs.getLong("end_minutes"));
        callAlertBean.setCallNumber(rs.getString("call_number"));
        callAlertBean.setEnabled(rs.getString("enabled"));
        callAlertBean.setOffset(rs.getInt("offset"));
        callAlertBean.setCallStartTime(rs.getString("call_start_time"));
        callAlertBean.setCallEndTime(rs.getString("call_end_time"));
        callAlertBean.setWeekStartDate(rs.getString("week_start_date"));
        callAlertBean.setWeekEndDate(rs.getString("week_end_date"));
        callAlertBean.setTimeZone(rs.getString("time_zone"));
        callAlertBean.setStartDay(rs.getInt("start_day"));
        callAlertBean.setEndDay(rs.getInt("end_day"));
        callAlertBean.setApplication(rs.getString("application_dtl"));
        callAlertBean.setCommChannel(rs.getString("COMM_CHANNEL"));
		callAlertBean.setResourceId(rs.getString("resource_id"));
        return callAlertBean;
    }

    public void insertCallAlertConfigDetails(List<com.myalert.model.CallAlertRouterBean> alertBeanList, String weekStartDate, String weekEndDate) {

        DBUtil dbUtil = new DBUtil();
        Connection connection = dbUtil.getConnection();
        try {
            try (PreparedStatement statement = connection.prepareStatement(INSERT_QUERY)) {
                alertBeanList.forEach(alertBean -> {
                    try {
                        statement.setInt(1, (int) alertBean.getAlertId());
                        statement.setString(2, weekStartDate);
                        statement.setString(3, weekEndDate);
                        statement.setString(4, alertBean.getApplicationGroup());
                        statement.setString(5, alertBean.getAssignmentGroup());
                        statement.setString(6, alertBean.getApplication());
                        statement.setString(7, alertBean.getPriority());
                        statement.setInt(8, (int) alertBean.getStartMinutes());
                        statement.setInt(9, (int) alertBean.getEndMinutes());
                        statement.setString(10, alertBean.getCallNumber());
                        statement.setInt(11, alertBean.getOffset());
                        statement.setString(12, alertBean.getCallStartTime());
                        statement.setString(13, alertBean.getCallEndTime());
                        statement.setString(14, alertBean.getTimeZone());
                        statement.setInt(15, alertBean.getStartDay());
                        statement.setInt(16, alertBean.getEndDay());
                        statement.setString(17, alertBean.getEnabled());
                        statement.setString(18, alertBean.getCommChannel());
						statement.setString(19, alertBean.getResourceId());
                        statement.addBatch();
                    } catch (Exception ignored) {
                    }
                });
                dbUtil.executeBatch(statement, connection);
            }
        } catch (Exception e) {
            logger.error(MessageFormat.format("Exception in insertCallAlertConfigDetails method of CallAlertDAOImpl : {0}", e));
        }
    }

	public void insertSMSCommStatus(CallAlertStatusBean alertStatusBean) {

		final StringBuilder insertBuffer = new StringBuilder();
		DBUtil dbUtil = null;

		try {

			dbUtil = new DBUtil();
			insertBuffer.append("insert into sms_alert_status_dtls(INCIDENT_ID,ASSGN_GRP_DTL,SMS_NUMBER, ");
			insertBuffer.append("CRITERIA_DTL,SMS_TIME,alert_id,SMS_SID, resource_id) ");
			insertBuffer.append("values('").append(alertStatusBean.getIncidentNo()).append("','").append(alertStatusBean.getAssignmentGroup()).append("',");
			insertBuffer.append("'").append(alertStatusBean.getCallNumber()).append("',");
			insertBuffer.append("'").append(alertStatusBean.getCriteriaDtl()).append("','").append(alertStatusBean.getCallTime()).append("','").append(alertStatusBean.getAlertId()).append("',");
			insertBuffer.append("'").append(alertStatusBean.getCallSID()).append("','").append(alertStatusBean.getResourceId()).append("')");

			dbUtil.executeUpdate(insertBuffer.toString());

		} catch (Exception e) {

			logger.error("Exception in insertSMSCommStatus method of CallAlertDAOImpl : " + e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}

	public void insertStaticGroupSMSCommStatus(CallAlertStatusBean alertStatusBean) {

		final StringBuilder insertBuffer = new StringBuilder();
		DBUtil dbUtil = null;

		try {

			dbUtil = new DBUtil();
			insertBuffer.append("insert into sms_high_alert_status_dtls(INCIDENT_ID,ASSGN_GRP_DTL,SMS_NUMBER, ");
			insertBuffer.append("CRITERIA_DTL,SMS_TIME,alert_id,SMS_SID, resource_id) ");
			insertBuffer.append("values('").append(alertStatusBean.getIncidentNo()).append("','").append(alertStatusBean.getAssignmentGroup()).append("',");
			insertBuffer.append("'").append(alertStatusBean.getCallNumber()).append("',");
			insertBuffer.append("'").append(alertStatusBean.getCriteriaDtl()).append("','").append(alertStatusBean.getCallTime()).append("','").append(alertStatusBean.getAlertId()).append("',");
			insertBuffer.append("'").append(alertStatusBean.getCallSID()).append("','").append(alertStatusBean.getResourceId()).append("')");

			dbUtil.executeUpdate(insertBuffer.toString());

		} catch (Exception e) {

			logger.error("Exception in insertStaticGroupSMSCommStatus method of CallAlertDAOImpl : " + e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}

	public boolean isAlertTriggred(String incidentNumber,String phoneNumber){

		final StringBuffer queryBuffer = new StringBuffer();
		DBUtil dbUtil = null;
		ResultSet rs = null;

		boolean resultFound = false;

		try{

			dbUtil = new DBUtil();
			queryBuffer.append("select * from call_alert_status_dtls where incident_id = '")
					.append(incidentNumber).append("'").append(" and call_number = '")
					.append(phoneNumber).append("'");
			rs = dbUtil.executePreparedStatment(queryBuffer.toString());

			while(rs.next()){
				resultFound = true;
			}

		}catch(Exception e){

			logger.error("Exception in getCallAlertStatus method of CallAlertDAOImpl : "+ e.getLocalizedMessage(), e);
		}finally{

			dbUtil.closeConnection(rs);
		}

		return resultFound;
	}


	public List <CallAlertBean> getCallAlertConfig(String currentDate,String assignmentGroupName,String alertId,String priority){

		DBUtil dbUtil = null;
		ResultSet rs = null;
		CallAlertBean callAlertBean = null;

		Map<String,List<CallAlertBean>> configMap=new HashMap<>();
		Map<Object,Object> resultMap=new HashMap<>();
		List <CallAlertBean> alertList = new ArrayList<>(), configList = null;

		StringBuilder buffer = new StringBuilder();
		String tableName;


		try{
			dbUtil = new DBUtil();

			tableName = "call_alert_config";
			buffer.append("select alert_id,week_start_date,week_end_date,app_grp_dtl,ASSGN_GRP_DTL,application_dtl,CRITERIA_DTL ,start_minutes,");
			buffer.append("end_minutes,call_number,offset,call_start_time,call_end_time,time_zone,start_day,end_day,enabled,COMM_CHANNEL from ")
					.append(tableName).append(" where '")
					.append(currentDate).append("' between week_start_date and week_end_date and enabled='")
					.append(CALL_ALERT).append("'")
					.append(" and ASSGN_GRP_DTL='").append(assignmentGroupName).append("'")
					.append(" and alert_id = ").append(alertId)
					.append(" and CRITERIA_DTL = '").append(priority).append("'");


			rs = dbUtil.executePreparedStatment(buffer.toString());

			while(rs.next()){

				callAlertBean = new CallAlertBean();
				callAlertBean.setAlertId(rs.getLong("alert_id"));
				callAlertBean.setApplicationGroup(rs.getString("app_grp_dtl"));
				callAlertBean.setAssignmentGroup(rs.getString("ASSGN_GRP_DTL"));
				callAlertBean.setPriority(rs.getString("CRITERIA_DTL"));
				callAlertBean.setStartMinutes(rs.getLong("start_minutes"));
				callAlertBean.setEndMinutes(rs.getLong("end_minutes"));
				callAlertBean.setCallNumber(rs.getString("call_number"));
				callAlertBean.setEnabled(rs.getString("enabled"));
				callAlertBean.setOffset(rs.getInt("offset"));
				callAlertBean.setCallStartTime(rs.getString("call_start_time"));
				callAlertBean.setCallEndTime(rs.getString("call_end_time"));
				callAlertBean.setWeekStartDate(rs.getString("week_start_date"));
				callAlertBean.setWeekEndDate(rs.getString("week_end_date"));
				callAlertBean.setStartDay(rs.getInt("start_day"));
				callAlertBean.setEndDay(rs.getInt("end_day"));
				callAlertBean.setApplication(rs.getString("application_dtl"));
				callAlertBean.setApplication(rs.getString("COMM_CHANNEL"));

				alertList.add(callAlertBean);

			}

			resultMap.put("list", alertList);
			resultMap.put("map", configMap);

		}catch(Exception e){

			logger.error("Exception in getCALLAlertConfig method of CallAlertDAOImpl : "+ e.getLocalizedMessage(), e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(rs);
		}

		return alertList;
	}

	public List<DescriptionLookup> getDescription() {
		DBUtil dbUtil = null;
		DescriptionLookup priorityLookup;
		ResultSet rss = null;
		List<DescriptionLookup> lookUpList = null;

		try {

			dbUtil = new DBUtil();
			lookUpList = new ArrayList<>();

			rss = dbUtil.executePreparedStatment("select incident_description from description_look_up");

			while (rss.next()) {
				priorityLookup = new DescriptionLookup();
				priorityLookup.setDescription(rss.getString("incident_description"));
				lookUpList.add(priorityLookup);
			}

		} catch (Exception e) {
			logger.error("Exception in getDescription method of CallAlertDAOImpl : " + e);
		} finally {
			assert dbUtil != null;
			dbUtil.closeConnection(rss);
		}
		return lookUpList;

	}

	public List<CallStatusResponse> getCallAlertStatusBasedOnQueryTime(String lastQueryRuntime){

		final StringBuilder stringBuilder = new StringBuilder();
		DBUtil dbUtil = null;
		ResultSet rs = null;
		List<CallStatusResponse> callStatusResponses = new ArrayList<>();

		try{

			dbUtil = new DBUtil();
			stringBuilder.append("select * from call_alert_status_dtls where call_time >= '").append(lastQueryRuntime).append("'").append(" and CRITERIA_DTL in (1,2)");
			rs = dbUtil.executePreparedStatment(stringBuilder.toString());

			while(rs.next()){

				callStatusResponses.add(CallStatusResponse.builder()
						.alertId(Integer.parseInt(rs.getString("alert_id")))
						.assignmentGroup(rs.getString("assgn_grp_dtl"))
						.callNumber(rs.getString("call_number"))
						.priority(rs.getString("CRITERIA_DTL"))
						.callStatus(rs.getString("CALL_STATUS"))
						.callTIme(rs.getString("call_time"))
						.incidentId(rs.getString("INCIDENT_ID"))
						.sid(rs.getString("call_sid"))
						.build());
			}

		}catch(Exception e){

			logger.error("Exception in getCallAlertStatusBasedOnQueryTime method of CallAlertDAOImpl : "+ e.getLocalizedMessage(), e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(rs);
		}

		return callStatusResponses;
	}

	public static List<CallStatus> getSecurityIdentifiersforMultiCalls(){
		final StringBuilder stringBuilder = new StringBuilder();
		List<CallStatus> statusList = new ArrayList<>();
		DBUtil dbUtil = null;
		ResultSet rss = null;

		// Get all the records which are not in completed  or failed or no-answer and busy status and records not be older than 48 hours.
		stringBuilder.append("select comm_id , incident_id , CALL_SID  ");
		stringBuilder.append("from call_alert_status_dtls ");
		stringBuilder.append("where upper(COMM_CHANNEL) = 'CALL' ");
		stringBuilder.append("and ((CALL_STATUS is null) OR ");
		stringBuilder.append("(upper(call_status) != 'COMPLETED' AND UPPER(call_status) != 'FAILED' ");
		stringBuilder.append("AND UPPER(call_status) != 'NO-ANSWER' AND UPPER(call_status) != 'BUSY')) ");
		stringBuilder.append("AND call_time >='").append(Utility.get48HoursSubstractedDate()).append("' ");

		try {
			dbUtil = new DBUtil();
			logger.info(stringBuilder.toString());
			rss = dbUtil.executePreparedStatment(stringBuilder.toString());

			while (rss.next()) {
				CallStatus callStatus = new CallStatus();
				callStatus.setSid( rss.getString("CALL_SID"));
				callStatus.setCommId(rss.getString("comm_id"));
				callStatus.setIncidentId( rss.getString("incident_id"));
				statusList.add(callStatus);
			}
		}catch (Exception e){
			logger.error("Exception in updateMultiCallAlertStatus method of CallAlertDAOImpl : " + e);
		} finally {
			assert dbUtil != null;
			dbUtil.closeConnection(rss);
		}
		return statusList;
	}

	public static void updateCallStatus(List<CallStatus> callStatuses) throws SQLException {
		Statement statement ;
		DBUtil dbUtil;
		try {
			dbUtil = new DBUtil();
			statement = dbUtil.getStatement();
			if (statement != null && !callStatuses.isEmpty()) {
				callStatuses.forEach(callStatus -> {
					StringBuilder queryBuilder = new StringBuilder();
					if (callStatus.getStatus() != null) {
						queryBuilder.append("update call_alert_status_dtls ");
						queryBuilder.append("set CALL_STATUS = '").append(callStatus.getStatus()).append("', CALL_PROCESS_STATUS = 'true' ");
						queryBuilder.append("where comm_id =  ").append(callStatus.getCommId());
					}
					try {
						statement.addBatch(queryBuilder.toString());
					} catch (SQLException throwables) {
						throwables.printStackTrace();
					}
				});
				statement.executeBatch();
				statement.close();
			}
		} catch (Exception e){
			logger.error("Exception in updateCallStatus method of CallAlertDAOImpl : " + e);
		}
	}

	  public boolean isSMSSentAlready(Incident incidentBean,long levelID, String phoneNumber) {

	        DBUtil dbUtil = null;
	        ResultSet rs = null;
	        StringBuffer buffer = new StringBuffer();
	        boolean smsSent = false;
	        try {

	            dbUtil = new DBUtil();

	            buffer.append("select 1 from sms_alert_status_dtls ");
	            buffer.append("where INCIDENT_ID = '" + incidentBean.getNumber() + "' ");
	           // buffer.append("and SMS_TIME >= '"+incidentBean.getLogged_at() + "' ");
	            buffer.append("and alert_id = "+levelID+" ");
	            buffer.append("and SMS_NUMBER = '"+phoneNumber + "'");

	            rs = dbUtil.executePreparedStatment(buffer.toString());

	            if(rs.next()) {

	                smsSent = true;
	            }

	        } catch (Exception e) {

	            logger.error("Exception in isSMSSentAlready mehtod of CallAlertDAOImpl : " + e);
	        } finally {

	            dbUtil.closeConnection(rs);
	        }

	        return smsSent;
	    }

	

	  public boolean isP1SMSSentAlready(Incident incidentBean, long levelID, String phoneNumber) {
		    DBUtil dbUtil = null;
		    ResultSet rs = null;
		    StringBuffer buffer = new StringBuffer();
		    boolean smsSent = false;
		    try {
		        // Prepare the SQL query to check if SMS has already been sent for the given incident, phone number, and level
		        buffer.append("select 1 from sms_high_alert_status_dtls ");
		        buffer.append("where INCIDENT_ID = '" + incidentBean.getNumber() + "' ");
		        buffer.append("and SMS_NUMBER = '" + phoneNumber + "' ");
		        buffer.append("and alert_id = " + levelID);

		        dbUtil = new DBUtil();

		        rs = dbUtil.executePreparedStatment(buffer.toString());
		        logger.debug("isP1SMSSentAlready Query===" + buffer.toString());

		        // If a record exists, it means an SMS was already sent to the phone number for the incident
		        if (rs.next()) {
		            smsSent = true; // SMS has been sent already
		            logger.debug("SMS has already been sent for Incident: " + incidentBean.getNumber() + " and Phone: " + phoneNumber);
		        }

		    } catch (Exception e) {
		        logger.error("Exception in isP1SMSSentAlready method of CallAlertDAOImpl : " + e);
		    } finally {
		        dbUtil.closeConnection(rs);
		    }
		    
		    logger.debug("smsSent: " + smsSent + " for Incident: " + incidentBean.getNumber() + " and Phone: " + phoneNumber);
		    return smsSent;
		}

	         

//	  samiksha : added for comments update
	  public String getPhoneNumberForCommentsUpdate(String resourceId, String currentDate){

			final StringBuilder stringBuilder = new StringBuilder();
			DBUtil dbUtil = null;
			ResultSet rs = null;
			String phoneNumber = null;

			try{

				dbUtil = new DBUtil();

				stringBuilder.append("select call_number from call_alert_config where resource_id = '").append(resourceId);
				stringBuilder.append("' and '").append(currentDate).append("' between week_start_date and week_end_date and enabled='")
	                    .append(CALL_ALERT).append("'");

				rs = dbUtil.executePreparedStatment(stringBuilder.toString());

				while(rs.next()){
					phoneNumber = rs.getString("call_number");

				}

			}catch(Exception e){

				logger.error("Exception in getCallAlertStatusBasedOnQueryTime method of CallAlertDAOImpl : "+ e.getLocalizedMessage(), e);
			}finally{

				assert dbUtil != null;
				dbUtil.closeConnection(rs);
			}

			return phoneNumber;
		}

	  public String getCallAlertStatusForInProgress(String incidentNumber){

			final StringBuffer queryBuffer = new StringBuffer();
			DBUtil dbUtil = null;
			ResultSet rs = null;

			String resultFound = "0";

			try{

				dbUtil = new DBUtil();
				queryBuffer.append("select 1 from call_alert_status_dtls where CALL_STATUS='completed' and alert_id=1 and incident_id = '").append(incidentNumber).append("'").append(" order by call_time desc limit 1");

				rs = dbUtil.executePreparedStatment(queryBuffer.toString());

				while(rs.next()){

					resultFound = "1";
				}

			}catch(Exception e){

				logger.error("Exception in getCallAlertStatus method of CallAlertDAOImpl : "+ e.getLocalizedMessage(), e);
			}finally{

				dbUtil.closeConnection(rs);
			}

			return resultFound;
		}

	  public String getCallAlertStatusForPrimary(String incidentNumber){

			final StringBuffer queryBuffer = new StringBuffer();
			DBUtil dbUtil = null;
			ResultSet rs = null;

			String resultFound = "0";

			try{

				dbUtil = new DBUtil();
				queryBuffer.append("select 1 from call_alert_status_dtls where alert_id=1 and incident_id = '").append(incidentNumber).append("'").append(" order by call_time desc limit 1");
				System.out.println(queryBuffer.toString());
				rs = dbUtil.executePreparedStatment(queryBuffer.toString());

				while(rs.next()){

					resultFound = "1";
				}

			}catch(Exception e){

				logger.error("Exception in getCallAlertStatusForPrimary method of CallAlertDAOImpl : "+ e.getLocalizedMessage(), e);
			}finally{

				dbUtil.closeConnection(rs);
			}

			return resultFound;
		}

		public String getResourcePhoneNumber(String resourceName){

			final StringBuilder queryBuffer = new StringBuilder();
			DBUtil dbUtil = null;
			ResultSet rs = null;

			String result = null;

			try{

				dbUtil = new DBUtil();
				queryBuffer.append("select phone_number from resource_dtls where resource_name = '").append(resourceName).append("'");
				queryBuffer.append(" OR resource_id ='" + resourceName + "'");
				rs = dbUtil.executePreparedStatment(queryBuffer.toString());

				while (rs.next()) {
					result = rs.getString("phone_number");
					return result;
				}

			}catch(Exception e){

				logger.error("Exception in getResourcePhoneNumber method of Auto Assignment DAO : "+ e.getLocalizedMessage(), e);
			}finally{

				assert dbUtil != null;
				dbUtil.closeConnection(rs);
			}

			return result;
		}

		public String getResourceIdByNumber(String incidentId){

			final StringBuilder queryBuffer = new StringBuilder();
			DBUtil dbUtil = null;
			ResultSet rs = null;

			String result = null;

			try{

				dbUtil = new DBUtil();
				queryBuffer.append("select assignee from auto_assignment_status_dtls where INCIDENT_ID = '").append(incidentId).append("'");
				queryBuffer.append(" AND assgnmnt_status='Success'");
				logger.debug("getResourceIdByNumber Query:" + queryBuffer.toString());
				rs = dbUtil.executePreparedStatment(queryBuffer.toString());

				while (rs.next()) {
					result = rs.getString("assignee");
					return result;
				}

			}catch(Exception e){

				logger.error("Exception in getResourceIdByNumber method of Auto Assignment DAO : "+ e.getLocalizedMessage(), e);
			}finally{

				assert dbUtil != null;
				dbUtil.closeConnection(rs);
			}

			return result;
		}

		public Map<String, String> getPhoneNumberByAppGroup(String appGroup, String currentDate){

			final StringBuilder queryBuffer = new StringBuilder();
			DBUtil dbUtil = null;
			ResultSet rs = null;

			Map<String, String> mapNumbers = new HashMap<>();

			try{

				dbUtil = new DBUtil();
				queryBuffer.append("select alert_id, CRITERIA_DTL, call_number from call_alert_config");
				queryBuffer.append(" where '"+currentDate+"' between week_start_date and week_end_date");
				queryBuffer.append(" and ASSGN_GRP_DTL='" + appGroup + "' and alert_id in (2,3) and enabled='" + CALL_ALERT + "'");
				logger.debug("getPhoneNumberByAppGroup Query:" + queryBuffer.toString());
				rs = dbUtil.executePreparedStatment(queryBuffer.toString());
				List<String> listNumbers = null;
				while (rs.next()) {
					listNumbers = new ArrayList<>();
					listNumbers.add(rs.getString("alert_id"));
					listNumbers.add(rs.getString("call_number"));
					mapNumbers.put(rs.getString("CRITERIA_DTL") + rs.getString("alert_id"), rs.getString("call_number"));
				}

			}catch(Exception e){

				logger.error("Exception in getPhoneNumberByAppGroup method of Call Alert DAO : "+ e.getLocalizedMessage(), e);
			}finally{

				assert dbUtil != null;
				dbUtil.closeConnection(rs);
			}

			return mapNumbers;
		}
}
