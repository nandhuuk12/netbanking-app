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
import java.util.Optional;
import java.util.Set;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Component;

import com.myalert.model.AssignmentMapping;
import com.myalert.model.AssignmentMappingRouterBean;
import com.myalert.model.AssignmentMappingStatus;
import com.myalert.model.CommentsAlertRules;
import com.myalert.model.CommunicationAPIConfig;
import com.myalert.model.Incident;
import com.myalert.model.RuleBean;
import com.myalert.model.SCTask;
import com.myalert.model.ServiceRequestAssignmentStatus;
import com.myalert.model.ShiftRoasterBean;
import com.myalert.model.ShiftView;
import com.myalert.utils.Configurations;
import com.myalert.utils.DBUtil;
import com.myalert.utils.MyAlertDBConstants;
import com.myalert.utils.SendSMS;
import com.myalert.utils.Utility;

import lombok.Synchronized;

@Component
public class AutoAssignmentDAOImpl extends MyAlertDBConstants {

	private final static Logger logger = Logger.getLogger(AutoAssignmentDAOImpl.class);
	private final static String DELIMITER = "_";
	/*private final static String ASSGNMNT_MAPPING_QRY = "select app_grp,assgn_grp_dtl,assignee,enabled, call_start_time, call_end_time  from auto_assignment_mapping",
			                    APP_GRP="app_grp",ASSGN_GRP_DTL = "assgn_grp_dtl", ASSIGNEE="assignee", ENABLED="enabled", CALL_START_TIME="call_start_time",
			                    CALL_END_TIME="call_end_time";
	*/

	private static final String  AUTO_ASSIGNMENT_QUERY= "insert into myalertbot.auto_assignment_mapping (week_start_date,week_end_date," +
			"app_grp,ASSGN_GRP_DTL,application_dtl,assignee,CRITERIA_DTL,shift_start_time,shift_end_time," +
			"time_zone,start_day,end_day,ENABLED) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";

	static final String  SHIFT_ROASTER_QUERY= "insert into myalertbot.shift_roaster (alert_id,week_start_date,week_end_date," +
			"app_grp_dtl,ASSGN_GRP_DTL,application_dtl,resource_id,CRITERIA_DTL,start_minutes,end_minutes,call_number,offset,call_start_time,call_end_time," +
			"time_zone,start_day,end_day,COMM_CHANNEL,UPDATED_TIME,ENABLED) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

	private static final String  SR_ASSIGNMENT_STATUS= "insert into sr_auto_assignment_status_dtls(task_id,request_item,assignment_group,priority,assignee,assignment_status,created_time) " +
			"VALUES (?,?,?,?,?,?,?)";



	public Map<Object,Object> getAssignmentMapping(String currentDate) {

		List<AssignmentMapping> mappingList = null, configList = null;
		List<AssignmentMapping> assignmentList = null;
		Map<String,List<AssignmentMapping>> assignmentMap = null;

		Map<Object,Object> resultMap = null;
		AssignmentMapping assignmentMapping = null;
		StringBuffer assignmentMappingBuffer = null;

		String key="";
		Map<String,List<AssignmentMapping>> configMap=new HashMap<>();

		DBUtil dbUtil = null;
		ResultSet rs = null;

		try{

			assignmentMappingBuffer = new StringBuffer();

			assignmentMappingBuffer.append("select app_grp,assgn_grp_dtl,criteria_dtl,application_dtl,assignee,shift_start_time,shift_end_time,start_day,end_day  ");
			assignmentMappingBuffer.append(" from auto_assignment_mapping where '"+currentDate+"' between week_start_date and week_end_date ");
			assignmentMappingBuffer.append(" and enabled = '"+YES+"'");


			dbUtil = new DBUtil();
			mappingList = new ArrayList<>();
			assignmentMap = new HashMap<>();
			resultMap = new HashMap<>();
			rs  = dbUtil.executePreparedStatment(assignmentMappingBuffer.toString());


			while(rs.next()){

				assignmentMapping = new AssignmentMapping();
				assignmentMapping.setApplicationGroup(rs.getString(APP_GRP));
				assignmentMapping.setAssignmentGroup(rs.getString(ASSGN_GRP_DTL));
				assignmentMapping.setPriority(rs.getString(CRITERIA_DTL));
				assignmentMapping.setApplication(rs.getString(APP_DTL));
				assignmentMapping.setAssignee(rs.getString(ASSIGNEE));
				assignmentMapping.setShiftStartTime(rs.getString(SHIFT_START_TIME));
				assignmentMapping.setShiftEndTime(rs.getString(SHIFT_END_TIME));
				assignmentMapping.setStartDay(rs.getInt(START_DAY));
				assignmentMapping.setEndDay(rs.getInt(END_DAY));


				key = String.format("%s%s%s%s%s", assignmentMapping.getAssignmentGroup(), DELIMITER,assignmentMapping.getApplication(),
						DELIMITER,assignmentMapping.getPriority());

				if(assignmentMap.containsKey(key)){

					assignmentMap.get(key).add(assignmentMapping);
				}else{

					assignmentList = new ArrayList<>();
					assignmentList.add(assignmentMapping);

					assignmentMap.put(key, assignmentList);
				}
				mappingList.add(assignmentMapping);
			}

			resultMap.put(LIST_NAME, mappingList);
			resultMap.put(MAP_NAME, assignmentMap);

		}catch(Exception e){

			logger.error("Exception in getAssignmentMapping method of AutoAssignmentDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(rs);
		}

		return resultMap;
	}


	public List<Incident> getUnAssignedIncidents(){

		List<Incident> incidentDetails = null;

		DBUtil dbUtil = null;
		ResultSet rss = null;

		final StringBuffer incidentQuery = new StringBuffer();

		try{

			incidentQuery.append("select incident_id, ASSGN_GRP_DTL, PRIORITY ,application_dtl,INCIDENT_STATUS,created_at, logged_at, short_description ");
			incidentQuery.append(" from incidentlog inclog where inclog.INCIDENT_STATUS not in ('"+RESOLVED+"','"+CLOSED+"','"+REASSIGNED+"') ");
			incidentQuery.append("and (inclog.assigned_to is null or inclog.assigned_to = '') ");
			incidentQuery.append("order by PRIORITY,logged_at ");

			dbUtil = new DBUtil();
			incidentDetails = new ArrayList<>();

			rss  = dbUtil.executePreparedStatment(incidentQuery.toString());

			while(rss.next()){
				incidentDetails.add(mapIncidentData(rss));
			}

		}catch(Exception e){

			logger.error("Exception in getUnAssignedIncidents method of AutoAssignmentDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(rss);
		}

		return incidentDetails;
	}

	public void insertAssignmentStatus(List<AssignmentMappingStatus> statusList){

		DBUtil dbUtil =  null;
		Statement statement = null;

		String insertQry="";

		try{

			if(statusList.size() > 0){

				dbUtil = new DBUtil();
				statement= dbUtil.getStatement();

				for(AssignmentMappingStatus assignmentMappingStatus: statusList) {
					if (assignmentMappingStatus.getIncidentNumber() != null) {
						insertQry = "insert into auto_assignment_status_dtls(incident_id,assgn_grp_dtl,priority,assignee,assgnmnt_status,created_time,last_updated_time) "
								+ " values('" + assignmentMappingStatus.getIncidentNumber() + "', "
								+ "'" + assignmentMappingStatus.getAssignmentGroup() + "', "
								+ assignmentMappingStatus.getPriority() + ", "
								+ "'" + assignmentMappingStatus.getAssignee() + "', "
								+ "'" + assignmentMappingStatus.getAssignmentStatus() + "', "
								+ "'" + assignmentMappingStatus.getCreatedTime() + "', "
								+ "'" + assignmentMappingStatus.getLastUpdatedTime() + "')";

						statement.addBatch(insertQry);
					}
				}
				statement.executeBatch();
			}

		}catch(Exception e){

			logger.error("Exception in insertAssignmentStatus method of AutoAssignmentDAOImpl : "+ e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}

public void updateAssignedTo(List<AssignmentMappingStatus> statusList){

		DBUtil dbUtil =  null;
		Statement statement = null;

		String updateQuery="";

		try{

			if(statusList.size() > 0){

				dbUtil = new DBUtil();
				statement= dbUtil.getStatement();

				for(AssignmentMappingStatus assignmentMappingStatus: statusList) {
					if (assignmentMappingStatus.getIncidentNumber() != null) {
						if (assignmentMappingStatus.getAssignmentStatus().equalsIgnoreCase("Success")) {

							updateQuery = "UPDATE incidentlog SET assigned_to = '" + assignmentMappingStatus.getAssignee() + "'" +
				                    ",responded_at = '" + Utility.getCurrentDatetime("CET")+ "'" +
				                    " WHERE incident_id = '" + assignmentMappingStatus.getIncidentNumber() + "'";

							statement.addBatch(updateQuery);
							logger.info("updateAssignedTo : "+ updateQuery);
							System.out.println("updateAssignedTo : "+ updateQuery);

						}
					}
				}
				statement.executeBatch();
			}

		}catch(Exception e){

			logger.error("Exception in insertAssignmentStatus method of AutoAssignmentDAOImpl : "+ e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}

	public void bulkCallAutoAssignmentSuccess (List<AssignmentMappingStatus>  statusList) {
		Map<String, String> srcDtlsMap = getBulkResourceDtls(statusList);

		statusList.forEach(incidentStatus->{
			if(incidentStatus.getAssignmentStatus().equalsIgnoreCase("Success")) {
				String toNumberSMS = srcDtlsMap.get(incidentStatus.getAssignee());
				sendSMSAutoAssignmentSuccess(toNumberSMS, incidentStatus.getAssignee(), incidentStatus);
			}
		});

	}

	private static void sendSMSAutoAssignmentSuccess(String toNumberSMS, String memberName, AssignmentMappingStatus incident) {

		try {

			String text = "Hello <b>%s</b> ! A new JIRA incident <b>%s</b> with priority <b>%s</b> in the <b>%s</b>, is assigned to your name"
					+ "Request you to response to the user tickets with your comments in the JIRA. Thank you, I am MyAlertBOT from Dingle Transformation";

			String message = String.format(text, memberName, incident.getIncidentNumber(),incident.getPriority(), incident.getAssignmentGroup());

			/*String text = "Hello <b>%s</b> ! A new JIRA priority <b>%s</b> incident <b>%s</b> is assigned to <b>%s</b>. "
					+ "Thank you for attending the call, I am MyAlertBOT from Dingle Transformation";

			String message = String.format(text, memberName, incident.getPriority(), incident.getIncidentNumber(), incident.getAssignmentGroup());*/
			logger.info("Inside sendSMSHeighPriority : " + message);
			CommunicationAPIConfig apiConfig = Configurations.getCommunicationAPIConfig();
			Map<String, String> commConfig = new HashMap<>();
			commConfig.put("ACCOUNT_SID_SMS", apiConfig.getCallAccountSID());
			commConfig.put("AUTH_TOKEN_SMS", apiConfig.getAuthToken());
			commConfig.put("from_number_SMS", apiConfig.getCallFromNumber());
			commConfig.put("to_number_SMS", toNumberSMS);
			commConfig.put("text", message.replaceAll("<b>", "").replaceAll("</b>", ""));

			SendSMS.SendSMSMsg(commConfig);
		} catch (Exception e) {
			logger.error("Exception in sendSMSHeighPriority method of ReadSplunkBean : " + e);
		}

	}

	public Map<String, String> getBulkResourceDtls(List<AssignmentMappingStatus>  statusList) {

		final StringBuilder queryBuffer = new StringBuilder();
		DBUtil dbUtil = null;
		ResultSet rs = null;

		Map<String, String>  result = new HashMap<>();

		StringBuffer resourceNames = new StringBuffer();
		if (statusList.size() > 0) {
			for (AssignmentMappingStatus assignmentMappingStatus : statusList) {
				if (assignmentMappingStatus.getAssignee() != null) {
					resourceNames.append("'"+assignmentMappingStatus.getAssignee()+"',");
				}
			}

			try {

				dbUtil = new DBUtil();
				queryBuffer.append("select resource_id, phone_number from resource_dtls where resource_id in (").append(resourceNames.deleteCharAt(resourceNames.length()-1).toString()).append(")");
				rs = dbUtil.executePreparedStatment(queryBuffer.toString());
				while (rs.next()) {
					result.put(rs.getString("resource_id"), rs.getString("phone_number"));
				}

			} catch (Exception e) {

				logger.error("Exception in getResourceName method of Auto Assignment DAO : " + e.getLocalizedMessage(), e);
			} finally {

				assert dbUtil != null;
				dbUtil.closeConnection(rs);
			}
		}



		return result;
	}



	/*public void updateAssignedToTest(List<AssignmentMappingStatus>  assignmentMappingStatusList) {

		DBUtil dbUtil = null;

		final StringBuffer updateBuffer = new StringBuffer();

		try {

			dbUtil = new DBUtil();

			updateBuffer.append("update incidentlog set assigned_to = '" + assignee + "' ");
			updateBuffer.append("where incident_id in (" + incident + ")");

			dbUtil.executeUpdate(updateBuffer.toString());

		} catch (Exception e) {

			logger.error("Exception in updateIncidentStatus method of IncidentDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(null);
		}
	}*/

	public Map<Object, Object> getAssignmentMappingForWeekRoaster(String currentWeekStartDate, String currentWeekEndDate, String nextWeekStartDate, String nextWeekEndDate, String secondNextWeekStartDate, String secondNextWeekEndDate) {

		DBUtil dbUtil = null;
		ResultSet rs = null;

		List<AssignmentMappingRouterBean> currentWeekAlertList = new ArrayList<>();
		List<AssignmentMappingRouterBean> nextWeekAlertList = new ArrayList<>();
		List<AssignmentMappingRouterBean> secondNextWeekAlertList = new ArrayList<>();
		Map<Object, Object> resultMap = new HashMap<>();

		StringBuilder builder = new StringBuilder();

		try {

			dbUtil = new DBUtil();

			builder.append("select app_grp,assgn_grp_dtl,criteria_dtl,application_dtl,assignee,enabled, ");
			builder.append("week_start_date, week_end_date,shift_start_time,shift_end_time,time_zone,start_day,end_day from auto_assignment_mapping ");
			builder.append("where enabled='Y'");

			rs = dbUtil.executePreparedStatment(builder.toString());

			while (rs.next()) {

				if (currentWeekStartDate.equalsIgnoreCase(rs.getString("week_start_date")) && currentWeekEndDate.equalsIgnoreCase(rs.getString("week_end_date"))) {

					currentWeekAlertList.add(mapAssignmentGroupDetails(rs));

				}

				if (nextWeekStartDate.equalsIgnoreCase(rs.getString("week_start_date")) && nextWeekEndDate.equalsIgnoreCase(rs.getString("week_end_date"))) {

					nextWeekAlertList.add(mapAssignmentGroupDetails(rs));

				}
				if (secondNextWeekStartDate.equalsIgnoreCase(rs.getString("week_start_date")) && secondNextWeekEndDate.equalsIgnoreCase(rs.getString("week_end_date"))) {

					secondNextWeekAlertList.add(mapAssignmentGroupDetails(rs));

				}
			}
			resultMap.put("currentWeek", currentWeekAlertList);
			resultMap.put("nextWeek", nextWeekAlertList);
			resultMap.put("secondNextWeek", secondNextWeekAlertList);
		} catch (Exception e) {
			logger.error("Exception in getAssignmentMapping method of AutoAssignmentDaoImpl : " + e);
		} finally {
			assert dbUtil != null;
			dbUtil.closeConnection(rs);
		}

		return resultMap;

	}

	public AssignmentMappingRouterBean mapAssignmentGroupDetails(ResultSet rs) throws SQLException {

		return AssignmentMappingRouterBean.builder()
				.applicationGroup(rs.getString("app_grp"))
				.assignmentGroup(rs.getString("assgn_grp_dtl"))
				.priority(rs.getInt("criteria_dtl"))
				.application(rs.getString("application_dtl"))
				.assignee(rs.getString("assignee"))
				.enabled(rs.getString("enabled"))
				.weekStartDate(rs.getString("week_start_date"))
				.weekEndDate(rs.getString("week_end_date"))
				.shiftStartTime(rs.getString("shift_start_time"))
				.shiftEndTime(rs.getString("shift_end_time"))
				.timeZone(rs.getString("time_zone"))
				.startDay(Integer.parseInt(rs.getString("start_day")))
				.endDay(Integer.parseInt(rs.getString("end_day")))
				.build();

	}

	public ShiftRoasterBean mapRoasterDetails(ResultSet rs) throws SQLException {

		return ShiftRoasterBean.builder()
				.alertId(rs.getLong("alert_id"))
				.applicationGroup(rs.getString("app_grp_dtl"))
				.assignmentGroup(rs.getString("ASSGN_GRP_DTL"))
				.priority(rs.getString("CRITERIA_DTL"))
				.application(rs.getString("application_dtl"))
				.resourceId(rs.getString("resource_id"))
				.weekStartDate(rs.getString("week_start_date"))
				.weekEndDate(rs.getString("week_end_date"))
				.startMinutes(rs.getLong("start_minutes"))
				.endMinutes(rs.getLong("end_minutes"))
				.callNumber(rs.getString("call_number"))
				.offset(rs.getInt("offset"))
				.callStartTime(rs.getString("call_start_time"))
				.callEndTime(rs.getString("call_end_time"))
				.timeZone(rs.getString("time_zone"))
				.startDay(Integer.parseInt(rs.getString("start_day")))
				.endDay(Integer.parseInt(rs.getString("end_day")))
				.commChannel(rs.getString("COMM_CHANNEL"))
				.updatedTime(rs.getString("UPDATED_TIME"))
				.enabled(rs.getString("ENABLED"))
				.build();

	}

	public Map<Object, Object> getShiftRoaster(String currentWeekStartDate, String currentWeekEndDate, String nextWeekStartDate, String nextWeekEndDate, String secondNextWeekStartDate, String secondNextWeekEndDate) {

		DBUtil dbUtil = null;
		ResultSet rs = null;

		List<ShiftRoasterBean> currentRoasterList = new ArrayList<>();
		List<ShiftRoasterBean> nextWeekRoasterList = new ArrayList<>();
		List<ShiftRoasterBean> secondNextWeekRoasterList = new ArrayList<>();
		Map<Object, Object> resultMap = new HashMap<>();

		StringBuilder builder = new StringBuilder();

		try {

			dbUtil = new DBUtil();

			builder.append("select alert_id,app_grp_dtl,assgn_grp_dtl,criteria_dtl,application_dtl,resource_id,enabled, ");
			builder.append("week_start_date, week_end_date,start_minutes,end_minutes,call_number,offset,call_start_time,call_end_time,time_zone,start_day,end_day,COMM_CHANNEL,UPDATED_TIME from shift_roaster ");
			builder.append("where enabled='Y'");

			rs = dbUtil.executePreparedStatment(builder.toString());

			while (rs.next()) {

				if (currentWeekStartDate.equalsIgnoreCase(rs.getString("week_start_date")) && currentWeekEndDate.equalsIgnoreCase(rs.getString("week_end_date"))) {

					currentRoasterList.add(mapRoasterDetails(rs));

				}

				if (nextWeekStartDate.equalsIgnoreCase(rs.getString("week_start_date")) && nextWeekEndDate.equalsIgnoreCase(rs.getString("week_end_date"))) {

					nextWeekRoasterList.add(mapRoasterDetails(rs));

				}
				if (secondNextWeekStartDate.equalsIgnoreCase(rs.getString("week_start_date")) && secondNextWeekEndDate.equalsIgnoreCase(rs.getString("week_end_date"))) {

					secondNextWeekRoasterList.add(mapRoasterDetails(rs));

				}
			}
			resultMap.put("currentWeek", currentRoasterList);
			resultMap.put("nextWeek", nextWeekRoasterList);
			resultMap.put("secondNextWeek", secondNextWeekRoasterList);
		} catch (Exception e) {
			logger.error("Exception in shift roaster copy method : " + e);
		} finally {
			assert dbUtil != null;
			dbUtil.closeConnection(rs);
		}

		return resultMap;

	}

	public void insertAssignmentMappingDetails(List<AssignmentMappingRouterBean> assignmentMapping,String weekStartDate,String weekEndDate) {

		DBUtil dbUtil = new DBUtil();
		Connection connection = dbUtil.getConnection();
		try {
			try (PreparedStatement statement = connection.prepareStatement(AUTO_ASSIGNMENT_QUERY)) {
				assignmentMapping.forEach(assignmentGroupMapping -> {
					try {
						statement.setString(1, weekStartDate);
						statement.setString(2, weekEndDate);
						statement.setString(3, assignmentGroupMapping.getApplicationGroup());
						statement.setString(4, assignmentGroupMapping.getAssignmentGroup());
						statement.setString(5, assignmentGroupMapping.getApplication());
						statement.setString(6, assignmentGroupMapping.getAssignee());
						statement.setInt(7, assignmentGroupMapping.getPriority());
						statement.setString(8, assignmentGroupMapping.getShiftStartTime());
						statement.setString(9, assignmentGroupMapping.getShiftEndTime());
						statement.setString(10, assignmentGroupMapping.getTimeZone());
						statement.setInt(11, assignmentGroupMapping.getStartDay());
						statement.setInt(12, assignmentGroupMapping.getEndDay());
						statement.setString(13, assignmentGroupMapping.getEnabled());
						statement.addBatch();
					} catch (Exception ignored) {
					}
				});
				dbUtil.executeBatch(statement, connection);
			}
		} catch (Exception e) {
			logger.error(MessageFormat.format("Exception in inserting assignment details: {0}", e));
		}
	}


	public void insertShiftRoasterDetails(List<ShiftRoasterBean> roasterBeans,String weekStartDate,String weekEndDate) {

		DBUtil dbUtil = new DBUtil();
		Connection connection = dbUtil.getConnection();
		try {
			try (PreparedStatement statement = connection.prepareStatement(SHIFT_ROASTER_QUERY)) {
				roasterBeans.forEach(roasterBean -> {
					try {
						statement.setLong(1, roasterBean.getAlertId());
						statement.setString(2, weekStartDate);
						statement.setString(3, weekEndDate);
						statement.setString(4, roasterBean.getApplicationGroup());
						statement.setString(5, roasterBean.getAssignmentGroup());
						statement.setString(6, roasterBean.getApplication());
						statement.setString(7, roasterBean.getResourceId());
						statement.setString(8, roasterBean.getPriority());
						statement.setLong(9, roasterBean.getStartMinutes());
						statement.setLong(10, roasterBean.getEndMinutes());
						statement.setString(11, roasterBean.getCallNumber());
						statement.setInt(12, roasterBean.getOffset());
						statement.setString(13, roasterBean.getCallStartTime());
						statement.setString(14, roasterBean.getCallEndTime());
						statement.setString(15, roasterBean.getTimeZone());
						statement.setInt(16, roasterBean.getStartDay());
						statement.setInt(17, roasterBean.getEndDay());
						statement.setString(18, roasterBean.getCommChannel());
						statement.setString(19, roasterBean.getUpdatedTime());
						statement.setString(20, roasterBean.getEnabled());
						statement.addBatch();
					} catch (Exception ignored) {
					}
				});
				dbUtil.executeBatch(statement, connection);
			}
		} catch (Exception e) {
			logger.error(MessageFormat.format("Exception in inserting shift roaster copy details: {0}", e));
		}
	}

	public List<Incident> getAllUnAssignedIncidents(){

		List<Incident> incidentDetails = null;
		DBUtil dbUtil = null;
		ResultSet rss = null;
		final StringBuilder incidentQuery = new StringBuilder();

		try{
			incidentQuery.append("select incident_id, ASSGN_GRP_DTL, PRIORITY ,application_dtl,INCIDENT_STATUS,created_at, logged_at, short_description,comm_processed ");
			incidentQuery.append(" from incidentlog inclog where inclog.INCIDENT_STATUS not in ('"+RESOLVED+"','"+CLOSED+"','"+REASSIGNED+"','"+CANCELLED+"','"+IN_PROGRESS+"','"+PENDINGFORINFO+"')");
			incidentQuery.append(" and (inclog.assigned_to is null or inclog.assigned_to = '') ");
			incidentQuery.append(" order by logged_at ");

			dbUtil = new DBUtil();
			incidentDetails = new ArrayList<>();

			rss  = dbUtil.executePreparedStatment(incidentQuery.toString());

			while(rss.next()){
				incidentDetails.add(mapIncidentData(rss));
			}
		}catch(Exception e){
			logger.error("Exception in getUnAssignedIncidents method of AutoAssignmentDAOImpl : "+ e);
		}finally{
			assert dbUtil != null;
			dbUtil.closeConnection(rss);
		}
		return incidentDetails;
	}

	public List<Incident> getAllUnAutoAssignedIncidents(){

		List<Incident> incidentDetails = null;
		DBUtil dbUtil = null;
		ResultSet rss = null;
		final StringBuilder incidentQuery = new StringBuilder();

		try{
			incidentQuery.append("select incident_id, ASSGN_GRP_DTL, PRIORITY ,application_dtl,INCIDENT_STATUS,created_at, logged_at, short_description,comm_processed ");
			incidentQuery.append(" from (select * from incidentlog where INCIDENT_STATUS not in ('"+RESOLVED+"','"+CLOSED+"','"+REASSIGNED+"','"+CANCELLED+"','"+PENDINGFORINFO+"')");
			incidentQuery.append(" and INCIDENT_ID not in (select INCIDENT_ID from auto_assignment_status_dtls) and PRIORITY in (1,2) and comm_processed!='Y') A");
			incidentQuery.append(" where INCIDENT_ID not in (select INCIDENT_ID from call_alert_status_dtls)");
			incidentQuery.append(" order by logged_at ");
			logger.debug("getAllUnAutoAssignedIncidents Query :" + incidentQuery.toString());
			dbUtil = new DBUtil();
			incidentDetails = new ArrayList<>();

			rss  = dbUtil.executePreparedStatment(incidentQuery.toString());

			while(rss.next()){
				incidentDetails.add(mapIncidentData(rss));
			}
		}catch(Exception e){
			logger.error("Exception in getAllUnAutoAssignedIncidents method of AutoAssignmentDAOImpl : "+ e);
		}finally{
			assert dbUtil != null;
			dbUtil.closeConnection(rss);
		}
		return incidentDetails;
	}

	public List<Incident> getHighPriorityUnAssignedIncidents(){

		List<Incident> incidentDetails = null;
		DBUtil dbUtil = null;
		ResultSet rss = null;
		final StringBuilder incidentQuery = new StringBuilder();

		try{
			incidentQuery.append("select incident_id, ASSGN_GRP_DTL, PRIORITY ,application_dtl,INCIDENT_STATUS,created_at, logged_at, short_description,comm_processed ");
			incidentQuery.append(" from incidentlog inclog where inclog.PRIORITY in ('1','2') and inclog.INCIDENT_STATUS not in ('"+RESOLVED+"','"+CLOSED+"','"+REASSIGNED+"','"+CANCELLED+"')");
			incidentQuery.append(" and (inclog.assigned_to is null or inclog.assigned_to = '') ");
			incidentQuery.append(" order by logged_at ");

			dbUtil = new DBUtil();
			incidentDetails = new ArrayList<>();

			rss  = dbUtil.executePreparedStatment(incidentQuery.toString());

			while(rss.next()){
				incidentDetails.add(mapIncidentData(rss));
			}
		}catch(Exception e){
			logger.error("Exception in getHighPriorityUnAssignedIncidents method of AutoAssignmentDAOImpl : "+ e);
		}finally{
			assert dbUtil != null;
			dbUtil.closeConnection(rss);
		}
		return incidentDetails;
	}

	private Incident mapIncidentData(ResultSet rss) throws SQLException {
		Incident incident = new Incident();
		incident.setNumber(rss.getString("incident_id"));
		incident.setPriority(rss.getString("PRIORITY"));
		incident.setIncident_state(rss.getString("INCIDENT_STATUS"));
		incident.setOpened_at(rss.getString("created_at"));
		incident.setLogged_at(rss.getString("logged_at"));
		incident.setShort_description(rss.getString("short_description"));
		incident.setAssignedGroup(rss.getString("ASSGN_GRP_DTL"));
		incident.setApplication(rss.getString("application_dtl"));
		incident.setCommProcessed(rss.getString("comm_processed"));
		return incident;
	}

	public boolean isAssignmentGroupBelongsToSAPBundle(String assignmentGroup){

		DBUtil dbUtil = null;
		ResultSet rss = null;
		final StringBuilder incidentQuery = new StringBuilder();

		try{
			incidentQuery.append("select app_grp from assignment_group_mapping where Queue_name='").append(assignmentGroup).append("'");

			dbUtil = new DBUtil();

			rss  = dbUtil.executePreparedStatment(incidentQuery.toString());

			if (rss.next()){
				String bundleId = rss.getString("app_grp");
				if (bundleId.equalsIgnoreCase(SAP_BUNDLE)){
					return Boolean.TRUE;
				}else {
					return Boolean.FALSE;
				}
			}

		}catch(Exception e){
			logger.error("Exception in getUnAssignedIncidents method of AutoAssignmentDAOImpl : "+ e);
		}finally{
			assert dbUtil != null;
			dbUtil.closeConnection(rss);
		}
		return false;
	}

	public Map<String,List<ShiftView>> getShiftView(){

		Map<String,List<ShiftView>> shiftViewMap = null;
		List<ShiftView> shiftViewDetails, criticalViewDetails,serviceRequestList;

		StringBuffer queryBuffer = new StringBuffer();

		DBUtil dbUtil = null;

		ResultSet rss = null;

		ShiftView shiftView = null;

		try{

			dbUtil = new DBUtil();
			shiftViewMap = new HashMap<>();
			shiftViewDetails = new ArrayList<>();
			criticalViewDetails = new ArrayList<>();
			serviceRequestList = new ArrayList<>();

			queryBuffer.append("select view_id, assignment_grp_dtl, assignee, level_id, ");
			queryBuffer.append("phone_number, shift_start_time, shift_end_time, ");
			queryBuffer.append("critical_tkt_count, normal_tkt_count,service_offering,service_request_count from shift_view ");

			rss = dbUtil.executePreparedStatment(queryBuffer.toString());

			while(rss.next()){

				shiftView = new ShiftView();
				shiftView.setViewId(rss.getLong("view_id"));
				shiftView.setAssignmentGroup(rss.getString("assignment_grp_dtl"));
				shiftView.setAssignee(rss.getString("assignee"));
				shiftView.setLevelId(rss.getInt("level_id"));
				shiftView.setPhoneNumber(rss.getString("phone_number"));
				shiftView.setShiftStartTime(rss.getString("shift_start_time"));
				shiftView.setShiftEndTime(rss.getString("shift_end_time"));
				shiftView.setCriticalTicketCount(rss.getInt("critical_tkt_count"));
				shiftView.setNormalTicketCount(rss.getInt("normal_tkt_count"));
				shiftView.setSrCount(rss.getInt("service_request_count"));
				shiftView.setServiceOffering(rss.getString("service_offering"));

				//if(shiftView.getLevelId() == LEVEL_1){

					criticalViewDetails.add(shiftView);
				//}

				shiftViewDetails.add(shiftView);
				serviceRequestList.add(shiftView);
			}
			shiftViewMap.put(SHIFT_LIST, shiftViewDetails);
			shiftViewMap.put(CRITICAL_LIST, criticalViewDetails);
			shiftViewMap.put(SERVICE_REQUEST_LIST,serviceRequestList);

		}catch(Exception e){

			logger.error("Exception in getShiftView method of AutoAssignmentDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(rss);
		}

		return shiftViewMap;
	}

	public void updateShiftViewChanges(Set<ShiftView> viewSet){

		DBUtil dbUtil = null;

		Statement statement = null;

		String updateQuery = "";

		try{

			dbUtil = new DBUtil();
			statement = dbUtil.getStatement();

			for(ShiftView shiftView : viewSet){

				updateQuery = "update shift_view set critical_tkt_count = "+shiftView.getCriticalTicketCount()+" , normal_tkt_count = "+shiftView.getNormalTicketCount()+
						" where view_id = "+shiftView.getViewId();

				statement.addBatch(updateQuery);
			}

			statement.executeBatch();
		}catch(Exception e){

			logger.error("Exception in updateShiftViewChanges method of AutoAssignmentDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(null);
		}
	}

	@Synchronized
	public void updateShiftTicketCount(List<Incident> incidentList, boolean isAddition){

		DBUtil dbUtil = null;

		Statement statement = null;

		String updateQuery = "", columnName = "", operation = "";

		try{

			dbUtil = new DBUtil();
			statement = dbUtil.getStatement();

			if(isAddition){

				operation = PLUS;
			}else{

				operation = MINUS;
			}

			for(Incident incident:incidentList){

				if(incident.getPriority().equalsIgnoreCase(P1) ||
						incident.getPriority().equalsIgnoreCase(P2)){

					columnName = CRITICAL_TKT_COUNT;
				}else{

					columnName = NORMAL_TKT_COUNT;
				}

				updateQuery = "update shift_view set "+columnName+" = "+columnName+operation+"1 where assignment_grp_dtl = '"+incident.getAssignedGroup()+"'"+
						" and assignee = '"+incident.getAssigned_to()+"'";

				statement.addBatch(updateQuery);
			}

			statement.executeBatch();

		}catch(Exception e){

			logger.error("Exception in updateShiftTicketCount method of AutoAssignmentDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(null);
		}
	}
	public List<RuleBean> getRules(String assignmentGroup,int ruleNumber) {
	return getRules(assignmentGroup,ruleNumber,"3");
	}

	public List<RuleBean> getRules(String assignmentGroup,int ruleNumber,String priority){

		List<RuleBean> ruleBeanList = null;
		DBUtil dbUtil = null;
		ResultSet rss = null;
		final StringBuilder incidentQuery = new StringBuilder();

		try{
			incidentQuery.append("select rule_id, bundle_id, assignment_group ,service_offering,priority,start_minutes, end_minutes, rule_name,enabled ");
			incidentQuery.append(" from auto_assignment_rule_engine where assignment_group = '").append(assignmentGroup).append("'");
			incidentQuery.append(" and rule_id=").append(ruleNumber)
					.append(" and priority = '").append(priority).append("'")
					.append(" and enabled='Y'");

			dbUtil = new DBUtil();
			ruleBeanList = new ArrayList<>();

			rss  = dbUtil.executePreparedStatment(incidentQuery.toString());

			while(rss.next()){
				ruleBeanList.add(mapRuleData(rss));
			}
		}catch(Exception e){
			logger.error("Exception in getRules method of AutoAssignmentDAOImpl : "+ e);
		}finally{
			assert dbUtil != null;
			dbUtil.closeConnection(rss);
		}
		return ruleBeanList;
	}

	private RuleBean mapRuleData(ResultSet rss) throws SQLException {
		RuleBean ruleBean = new RuleBean();
		ruleBean.setRuleId(rss.getString("rule_id"));
		ruleBean.setPriority(rss.getString("PRIORITY"));
		ruleBean.setBundleId(rss.getString("bundle_id"));
		ruleBean.setAssignmentGroup(rss.getString("assignment_group"));
		ruleBean.setEndMinutes(rss.getLong("end_minutes"));
		ruleBean.setStartMinutes(rss.getLong("start_minutes"));
		ruleBean.setRuleName(rss.getString("rule_name"));
		ruleBean.setServiceOffering(rss.getString("service_offering"));
		return ruleBean;
	}

	public String getPhoneNumber(String assignee){

		List<ShiftView> shiftViewDetails = null;

		StringBuilder queryBuffer = new StringBuilder();

		DBUtil dbUtil = null;

		ResultSet rss = null;

		ShiftView shiftView;

		try{

			dbUtil = new DBUtil();
			queryBuffer.append("select phone_number from shift_view where assignee=").append(assignee);

			rss = dbUtil.executePreparedStatment(queryBuffer.toString());

			while(rss.next()){

				shiftView = new ShiftView();
				shiftView.setPhoneNumber(rss.getString("phone_number"));
				assert false;
				shiftViewDetails.add(shiftView);
			}
		}catch(Exception e){
			logger.error("Exception in getShiftView method of AutoAssignmentDAOImpl : "+ e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(rss);
		}

		assert false;
		return shiftViewDetails.get(0).getPhoneNumber();
	}

	public void insertIncidentStatusForRuleMatch(int ruleNumber, String incident,String sid,String phoneNumber,String callTime, String smsSid) {

		DBUtil dbUtil = null;

		final String insertQuery;

		try {

			dbUtil = new DBUtil();

			insertQuery = "INSERT INTO auto_assignment_rule_status(incident_id,rule_number_triggered,sid,call_number,call_time,sms_sid) " +
					"VALUES('" + incident + "','" + ruleNumber + "','" + sid + "','" + phoneNumber + "','" + callTime + "','" + smsSid + "')";

			dbUtil.executeUpdate(insertQuery);

		} catch (Exception e) {

			logger.error("Exception in inserting incident in rule status method of IncidentDAOImpl : " + e);
		} finally {
			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}


	public List<String> getIncidentsBasedOnRuleNumber(int ruleNumber){

		StringBuilder queryBuffer = new StringBuilder();

		DBUtil dbUtil = null;

		ResultSet rss = null;

		List<String> incidentList = new ArrayList<>();

		try{

			dbUtil = new DBUtil();
			queryBuffer.append("select incident_id from auto_assignment_rule_status where rule_number_triggered=").append(ruleNumber);

			rss = dbUtil.executePreparedStatment(queryBuffer.toString());

			while(rss.next()){
				incidentList.add(rss.getString("incident_id"));
			}
		}catch(Exception e){
			logger.error("Exception in getting incidents based on rule method of AutoAssignmentDAOImpl : "+ e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(rss);
		}

		return incidentList;
	}

	public void updateStatus(String incidentNumber, int ruleNumber,String sid){

		DBUtil dbUtil = null;

		final StringBuilder updateBuffer = new StringBuilder();

		try{

			dbUtil = new DBUtil();

			updateBuffer.append("update auto_assignment_rule_status set sid = '").append(sid).append("'");
			updateBuffer.append(" where incident_id= '").append(incidentNumber).append("'")
					.append(" and rule_number_triggered =").append(ruleNumber);

			dbUtil.executeUpdate(updateBuffer.toString());

		}catch(Exception e){

			logger.error("Exception in updateIncidentStatus method of IncidentDAOImpl : "+ e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}

	public List<String> getCallSid() {

		final StringBuilder queryBuffer = new StringBuilder();
		List<String> sidlist = new ArrayList<>();
		DBUtil dbUtil = null;
		ResultSet rs = null;


		try {

			dbUtil = new DBUtil();
			queryBuffer.append("select sid from auto_assignment_rule_status where sid !='' and (status is null or status!='completed')");

			rs = dbUtil.executePreparedStatment(queryBuffer.toString());

			while (rs.next()) {
				sidlist.add(rs.getString("sid"));
			}


		} catch (Exception e) {

			logger.error("Exception in getCallAlertStatus method of Auto Assignment DAO : " + e.getLocalizedMessage(), e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(rs);
		}
		return sidlist;
	}

	public void updateCallStatus(String sid, String status){

		DBUtil dbUtil = null;

		final StringBuilder updateBuffer = new StringBuilder();

		try{

			dbUtil = new DBUtil();

			updateBuffer.append("update auto_assignment_rule_status set status = '").append(status).append("'");
			updateBuffer.append("where sid= '").append(sid).append("'");
			dbUtil.executeUpdate(updateBuffer.toString());

		}catch(Exception e){

			logger.error("Exception in updateIncidentStatus method of Auto assignment DAO : "+ e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}

	public boolean isAlertTriggred(String incidentNumber,int ruleNumber){

		final StringBuilder queryBuffer = new StringBuilder();
		DBUtil dbUtil = null;
		ResultSet rs = null;

		boolean resultFound = false;

		try{

			dbUtil = new DBUtil();
			queryBuffer.append("select * from auto_assignment_rule_status where incident_id = '")
					.append(incidentNumber).append("'").append(" and rule_number_triggered = '")
					.append(ruleNumber).append("'")/*.append("and status='completed'")*/;
			rs = dbUtil.executePreparedStatment(queryBuffer.toString());

			while(rs.next()){
				resultFound = true;
			}

		}catch(Exception e){

			logger.error("Exception in isALertTriggered method of Auto Assignment DAO : "+ e.getLocalizedMessage(), e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(rs);
		}

		return resultFound;
	}

	public boolean alertConfirmationStatus(String incidentNumber,int ruleNumber){

		final StringBuilder queryBuffer = new StringBuilder();
		DBUtil dbUtil = null;
		ResultSet rs = null;

		boolean resultFound = false;

		try{

			dbUtil = new DBUtil();
			queryBuffer.append("select * from auto_assignment_rule_status where incident_id = '")
					.append(incidentNumber).append("'").append(" and rule_number_triggered = '")
					.append(ruleNumber).append("'").append("and status='completed'");
			rs = dbUtil.executePreparedStatment(queryBuffer.toString());

			while(rs.next()){
				resultFound = true;
			}

		}catch(Exception e){

			logger.error("Exception in alertConfirmationStatus method of Auto Assignment DAO : "+ e.getLocalizedMessage(), e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(rs);
		}

		return resultFound;
	}

	public boolean isAutoAssignedForTheResource(String incidentNumber,String assignee){

		final StringBuilder queryBuffer = new StringBuilder();
		DBUtil dbUtil = null;
		ResultSet rs = null;

		boolean resultFound = false;

		try{

			dbUtil = new DBUtil();
			queryBuffer.append("select * from auto_assignment_status_dtls where incident_id = '")
					.append(incidentNumber).append("'").append(" and assignee = '")
					.append(assignee).append("'")/*.append("and assgnmnt_status='success'")*/;
			rs = dbUtil.executePreparedStatment(queryBuffer.toString());

			while(rs.next()){
				resultFound = true;
			}

		}catch(Exception e){

			logger.error("Exception in auto assignment status method of Auto Assignment DAO : "+ e.getLocalizedMessage(), e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(rs);
		}

		return resultFound;
	}

	public String getResourceName(String phoneNumber){

		final StringBuilder queryBuffer = new StringBuilder();
		DBUtil dbUtil = null;
		ResultSet rs = null;

		String result = null;

		try{

			dbUtil = new DBUtil();
			queryBuffer.append("select resource_name from resource_dtls where phone_number = '").append(phoneNumber).append("'");
			rs = dbUtil.executePreparedStatment(queryBuffer.toString());

			while (rs.next()) {
				result = rs.getString("resource_name");
				return result;
			}

		}catch(Exception e){

			logger.error("Exception in getResourceName method of Auto Assignment DAO : "+ e.getLocalizedMessage(), e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(rs);
		}

		return result;
	}

	public List<SCTask> getUnAssignedServiceRequests(){

		List<SCTask> tasks = null;
		DBUtil dbUtil = null;
		ResultSet rss = null;
		SCTask task;

		try{
			final String srquery = "select srtask_id, short_description,request_item,assignment_group,assigned_to ,service_offering,due_date, priority, opened_at ,updated_at,state,logged_at,updated_by "
					+ "from srtasklog where state not in ('"+CLOSED_COMPLETE+"','"+CLOSED_INCOMPLETE+"','"+CLOSED_SKIPPED+"','"+REASSIGNED+"') and (assigned_to is null or assigned_to ='') ";


			dbUtil = new DBUtil();
			tasks = new ArrayList<>();

			rss  = dbUtil.executePreparedStatment(srquery);

			while(rss.next()){

				task = new SCTask();
				task.setNumber(rss.getString("srtask_id"));
				task.setShortDescription(rss.getString("short_description"));
				task.setPriority(rss.getString("PRIORITY"));
				task.setParent(rss.getString("request_item"));
				task.setAssignedTo(rss.getString("assigned_to"));
				task.setAssignmentGroup(rss.getString("assignment_group"));
				task.setService_offering(rss.getString("service_offering"));
				task.setDue_date(rss.getString("due_date"));
				task.setOpenedAt(rss.getString("opened_at"));
				task.setState(rss.getString("state"));
				task.setLoggedAt(rss.getString("logged_at"));
				task.setSysUpdatedBy(rss.getString("updated_by"));
				tasks.add(task);
			}
		}catch(Exception e){
			logger.error("Exception in getUnAssignedServiceRequests method of AutoAssignmentDAOImpl : "+ e);
		}finally{
			assert dbUtil != null;
			dbUtil.closeConnection(rss);
		}
		return tasks;
	}

	public void insertAssignmentStatusForServiceRequest(List<ServiceRequestAssignmentStatus> statusList){

		DBUtil dbUtil = new DBUtil();
		Connection connection = dbUtil.getConnection();
		try {
			try (PreparedStatement statement = connection.prepareStatement(SR_ASSIGNMENT_STATUS)) {
				statusList.forEach(task -> {
					String logged_at = Utility.getCurrentDatetime();
					try {
						statement.setString(1, task.getTaskNumber());
						statement.setString(2, task.getRequestItem());
						statement.setString(3, task.getAssignmentGroup());
						statement.setString(4, task.getPriority());
						statement.setString(5, task.getAssignee());
						statement.setString(6, task.getAssignmentStatus());
						statement.setString(7, logged_at);
						statement.addBatch();
					} catch (Exception ignored) {
					}
				});
				dbUtil.executeBatch(statement, connection);
			}
		} catch (Exception e) {
			logger.error(MessageFormat.format("Exception in inserting service request assignment status method of Auto assignment DAO : {0}", e));
		} finally {
			dbUtil.closeConnection(null);
		}
	}

	@Synchronized
	public static void updateShiftSRTicketCount(List<ShiftView> shiftViewList){

		DBUtil dbUtil = null;

		Statement statement;

		String updateQuery;

		try{

			dbUtil = new DBUtil();
			statement = dbUtil.getStatement();

			for(ShiftView view:shiftViewList){

				updateQuery = "update shift_view set service_request_count = "+view.getSrCount()+" where assignment_grp_dtl = '"+view.getAssignmentGroup()+"'"+
						" and assignee = '"+view.getAssignee()+"'";

				statement.addBatch(updateQuery);
			}

			statement.executeBatch();
			statement.close();

		}catch(Exception e){

			logger.error("Exception in updateShiftSRTicketCount method of AutoAssignmentDAOImpl : "+ e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}

	@Synchronized
	public static void updateSRTicketCount(List<SCTask> scTaskList, boolean isAddition){

		DBUtil dbUtil = null;

		Statement statement;

		String updateQuery, operation;

		try{

			dbUtil = new DBUtil();
			statement = dbUtil.getStatement();

			if(isAddition){

				operation = PLUS;
			}else{

				operation = MINUS;
			}

			for(SCTask scTask:scTaskList){

				updateQuery = "update shift_view set service_request_count = service_request_count "+operation+"1 where assignment_grp_dtl = '"+scTask.getAssignmentGroup()+"'"+
						" and assignee = '"+scTask.getAssignedTo()+"'";

				statement.addBatch(updateQuery);
			}

			statement.executeBatch();

		}catch(Exception e){

			logger.error("Exception in updateSRTicketCount method of AutoAssignmentDAOImpl : "+ e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}

	public String getResourceNameBasedOnResourceId(String resourceId){

		final StringBuilder queryBuffer = new StringBuilder();
		DBUtil dbUtil = null;
		ResultSet rs = null;

		String result = null;

		try{

			dbUtil = new DBUtil();
			queryBuffer.append("select resource_name from resource_dtls where resource_id = '").append(resourceId).append("'");
			rs = dbUtil.executePreparedStatment(queryBuffer.toString());

			while (rs.next()) {
				result = rs.getString("resource_name");
				return result;
			}

		}catch(Exception e){

			logger.error("Exception in getResourceNameBasedOnResourceId method of Auto Assignment DAO : "+ e.getLocalizedMessage(), e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(rs);
		}

		return result;
	}

//	samiksha: comment updates
	public boolean isCommentAlertTriggredSMS(String assignee,String currentDate, int ruleDays){

		final StringBuilder queryBuffer = new StringBuilder();
		DBUtil dbUtil = null;
		ResultSet rs = null;

		boolean resultFound = false;

		try{

			dbUtil = new DBUtil();
			queryBuffer.append("select * from comment_alert_status_dtls where assignee = '")
					.append(assignee).append("'").append(" and call_date = '")
					.append(currentDate).append("'").append(" and rule_days = '").append(ruleDays).append("'")
					.append(" and sms_sid != ''");
			rs = dbUtil.executePreparedStatment(queryBuffer.toString());

			while(rs.next()){
				resultFound = true;
			}

		}catch(Exception e){

			logger.error("Exception in isALertTriggered method of Auto Assignment DAO : "+ e.getLocalizedMessage(), e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(rs);
		}

		return resultFound;
	}


//	samiksha : added method
	public boolean isCommentAlertTriggred(String assignee,String currentDate, int ruleDays){

		final StringBuilder queryBuffer = new StringBuilder();
		DBUtil dbUtil = null;
		ResultSet rs = null;

		boolean resultFound = false;

		try{

			dbUtil = new DBUtil();
			queryBuffer.append("select * from comment_alert_status_dtls where assignee = '")
					.append(assignee).append("'").append(" and call_date = '")
					.append(currentDate).append("'").append(" and rule_days = '").append(ruleDays).append("'")
					.append(" and sid != ''");
			rs = dbUtil.executePreparedStatment(queryBuffer.toString());

			while(rs.next()){
				resultFound = true;
			}

		}catch(Exception e){

			logger.error("Exception in isALertTriggered method of Auto Assignment DAO : "+ e.getLocalizedMessage(), e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(rs);
		}

		return resultFound;
	}


	public void insertAsigneeStatusForCommentsUpdate(String assignee, String sid, String smsId,String phoneNumber,String callDate, int ruleDays) {

		DBUtil dbUtil = null;

		final String insertQuery;

		try {

			dbUtil = new DBUtil();

			insertQuery = "INSERT INTO comment_alert_status_dtls(assignee,sid,sms_sid,call_number,call_date,rule_days) " +
					"VALUES('" + assignee + "','" + sid + "','" + smsId + "','" + phoneNumber + "','" + callDate +"','" + ruleDays + "')";

			dbUtil.executeUpdate(insertQuery);

		} catch (Exception e) {

			logger.error("Exception in inserting incident in rule status method of IncidentDAOImpl : " + e);
		} finally {
			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}
	//samiksha for comments Update
	public List<String> getCallSidForComments() {

		final StringBuilder queryBuffer = new StringBuilder();
		List<String> sidlist = new ArrayList<>();
		DBUtil dbUtil = null;
		ResultSet rs = null;


		try {

			dbUtil = new DBUtil();
			queryBuffer.append("select sid from comment_alert_status_dtls where sid !='' and (status is null or status!='completed')");

			rs = dbUtil.executePreparedStatment(queryBuffer.toString());

			while (rs.next()) {
				sidlist.add(rs.getString("sid"));
			}


		} catch (Exception e) {

			logger.error("Exception in getCallSidForComments method of Auto Assignment DAO : " + e.getLocalizedMessage(), e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(rs);
		}
		return sidlist;
	}

	public void updateCallStatusForCommentsUpdate(String sid, String status){

		DBUtil dbUtil = null;

		final StringBuilder updateBuffer = new StringBuilder();

		try{

			dbUtil = new DBUtil();

			updateBuffer.append("update comment_alert_status_dtls set status = '").append(status).append("'");
			updateBuffer.append("where sid= '").append(sid).append("'");
			dbUtil.executeUpdate(updateBuffer.toString());

		}catch(Exception e){

			logger.error("Exception in updateCallStatusForCommentsUpdate method of Auto assignment DAO : "+ e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}


	public List<CommentsAlertRules> getCommentsAlertRules() {
		  DBUtil dbUtil = null;
	       ResultSet rs = null;
	        List<CommentsAlertRules> commentsAlertRulesList = new ArrayList<>();

	        try{

	            dbUtil = new DBUtil();

	            String query = "select * from comments_alert_rule_dtls ";

	            rs = dbUtil.executePreparedStatment(query);

	            while(rs.next()) {
	            	CommentsAlertRules commentAlertRules = new CommentsAlertRules();
	            	commentAlertRules.setRuleName(rs.getString("rule_name"));
	            	commentAlertRules.setEnabled(rs.getString("enabled"));
	            	commentAlertRules.setRuleDays(rs.getInt("rule_days"));
	                commentsAlertRulesList.add(commentAlertRules);
	            }

	        }catch(Exception e){

	            logger.error("Exception in getCommentsAlertRules : "+ e.getLocalizedMessage(), e);
	        }finally{

	            assert dbUtil != null;
	            dbUtil.closeConnection(rs);
	        }

	        return commentsAlertRulesList;

	}


	public Optional<String> getEnabledStatus(String ruleName, List<CommentsAlertRules> commentsAlertRules) {
		// TODO Auto-generated method stub

		 if (commentsAlertRules.size()>0) {
	            return commentsAlertRules.stream()
	                    .filter(commentAlertRule -> commentAlertRule.getRuleName().equalsIgnoreCase(ruleName))
	                    .map(CommentsAlertRules::getEnabled)
	                    .findFirst();
	        }

	        return Optional.empty();

	}

	/*public static void main(String[] args) {
		CommentsAlertRules rule = new CommentsAlertRules();
		rule.setEnabled("Y");
		rule.setRuleDays(5);
		rule.setRuleName("call_high_priority");
		List<CommentsAlertRules> commentsAlertRules = new ArrayList<CommentsAlertRules>();
		commentsAlertRules.add(rule);

		System.out.println("Data : "+getRuleDays("call_high_priority", commentsAlertRules).get());
	}*/

	public static Optional<Integer> getRuleDays(String ruleName, List<CommentsAlertRules> commentsAlertRules) {
		 if (commentsAlertRules.size()>0) {
	            return commentsAlertRules.stream()
	                    .filter(commentAlertRule -> commentAlertRule.getRuleName().equalsIgnoreCase(ruleName))
	                    .map(CommentsAlertRules::getRuleDays)
	                    .findFirst();
	        }

	        return Optional.empty();
	}
}
