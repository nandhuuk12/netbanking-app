package com.myalert.DAOImpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.google.common.base.Strings;
import com.myalert.model.CommunicationAPIConfig;
import com.myalert.model.Incident;
import com.myalert.model.SLAAlertBean;
import com.myalert.model.SLAAlertCallStatusBean;
import com.myalert.model.SLAAlertRouterBean;
import com.myalert.model.SLAAlertStautsBean;
import com.myalert.model.SLAIncidentsRequest;
import com.myalert.model.SLAResponseAlertRouterBean;
import com.myalert.utils.Configurations;
import com.myalert.utils.DBUtil;
import com.myalert.utils.MakeCall;

@Component
public class SLAAlertDAOImpl {

	private final static Logger logger = LoggerFactory.getLogger(SLAAlertDAOImpl.class);
	private final static String DELIMITER = "_";
	private final static String REASSIGNED = "ReAssigned", RESOLVED="Resolved",CLOSED="Closed",CANCELLED="Canceled",ONHOLD="On Hold";


	private static final String  SLA_ALERT_INSERT_QUERY= "insert into myalertbot.sla_alert_details (alert_id,week_start_date,week_end_date," +
			"app_grp_dtl,ASSGN_GRP_DTL,application_dtl,CRITERIA_DTL,start_minutes,end_minutes,call_number,offset,call_start_time," +
			"call_end_time,time_zone,start_day,end_day,ENABLED,COMM_CHANNEL,resource_id) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

	private static final String  SLA_RESPONSE_INSERT_QUERY= "insert into myalertbot.sla_response_alert_details (alert_id,week_start_date,week_end_date," +
			"app_grp_dtl,ASSGN_GRP_DTL,application_dtl,CRITERIA_DTL,start_minutes,end_minutes,call_number,offset,call_start_time," +
			"call_end_time,time_zone,start_day,end_day,ENABLED,COMM_CHANNEL,resource_id) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";


	public List<Incident> getIncidentList(String priorities){

		DBUtil dbUtil = null;
		ResultSet rs = null;
		Incident incident =  null;

		List<Incident> incidentList = new ArrayList<>();
		StringBuffer buffer = new StringBuffer();
		try{

			dbUtil = new DBUtil();

			buffer.append("select incident_id, ASSGN_GRP_DTL,application_dtl, PRIORITY ,created_at, logged_at from incidentlog ");
			buffer.append("where PRIORITY in ("+priorities+") ");
			buffer.append("and INCIDENT_STATUS not in ('"+RESOLVED+"','"+CLOSED+"','"+REASSIGNED+"','"+CANCELLED+"','"+ONHOLD+"') ");

			rs = dbUtil.executePreparedStatment(buffer.toString());

			while(rs.next()){

				incident = new Incident();
				incident.setNumber(rs.getString("incident_id"));
				incident.setAssignedGroup(rs.getString("ASSGN_GRP_DTL"));
				incident.setPriority(rs.getString("PRIORITY"));
				incident.setOpened_at(rs.getString("created_at"));
				incident.setLogged_at(rs.getString("logged_at"));
				incident.setApplication(rs.getString("application_dtl"));

				incidentList.add(incident);
			}

		}catch(Exception e){

			logger.error("Exception in getIncidentList mehtod of SLAAlertDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(rs);
		}

		return incidentList;
	}

	public List<Incident> getOpenIncidentList(){

		DBUtil dbUtil = null;
		ResultSet rs = null;
		Incident incident =  null;

		List<Incident> incidentList = new ArrayList<>();
		StringBuffer buffer = new StringBuffer();
		try{

			dbUtil = new DBUtil();

			buffer.append("select incident_id, short_description, ASSGN_GRP_DTL,PRIORITY ,INCIDENT_STATUS,");
			buffer.append("created_at, logged_at , assigned_to from incidentlog ");
			buffer.append("where INCIDENT_STATUS not in ('"+RESOLVED+"','"+CLOSED+"','"+REASSIGNED+"') ");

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

				incidentList.add(incident);
			}

		}catch(Exception e){

			logger.error("Exception in getIncidentList mehtod of SLAAlertDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(rs);
		}

		return incidentList;
	}

	public List<Incident> getOpenIncidentListForView(SLAIncidentsRequest request, String priorities){

		DBUtil dbUtil = null;
		ResultSet rs = null;
		Incident incident =  null;
		int count =0;
		List<Incident> incidentList = new ArrayList<>();
		StringBuffer buffer = new StringBuffer();
		StringBuffer countIncidents = new StringBuffer();

		try{

			dbUtil = new DBUtil();


			/*countIncidents.append("select count(*) as count from incidentlog ");
			countIncidents.append("where PRIORITY in ("+priorities+") ");
			countIncidents.append("and INCIDENT_STATUS not in ('"+RESOLVED+"','"+CLOSED+"','"+REASSIGNED+"') ");
			rs = dbUtil.executePreparedStatment(countIncidents.toString());

			while(rs.next()){
				count = rs.getInt("count");
				request.setCount(count);
				if(request.getOffset() >= count ){
					request.setOffset(0);
				}
			}
			*/
			buffer.append("select incident_id, ASSGN_GRP_DTL,PRIORITY ,INCIDENT_STATUS,created_at, logged_at, assigned_to from incidentlog inclog ");
			buffer.append("where inclog.PRIORITY in ("+priorities+") ");
			buffer.append("and inclog.INCIDENT_STATUS not in ('"+RESOLVED+"','"+CLOSED+"','"+REASSIGNED+"','"+CANCELLED+"','"+ONHOLD+"') ");
			buffer.append("and exists(select 1 from call_alert_config where ASSGN_GRP_DTL = inclog.ASSGN_GRP_DTL  ");
			buffer.append("              and PRIORITY = inclog.PRIORITY and enabled = 'Y' )");
			/*if(request.getLimit() > 0){
				buffer.append("LIMIT "+request.getLimit()+ " ");
				buffer.append("OFFSET " +request.getOffset());

			}*/

		/*	if(rs!=null && !rs.isClosed()){

				rs.close();
			}*/
			rs = dbUtil.executePreparedStatment(buffer.toString());

			while(rs.next()){

				incident = new Incident();
				incident.setNumber(rs.getString("incident_id"));
				incident.setAssignedGroup(rs.getString("ASSGN_GRP_DTL"));
				incident.setPriority(rs.getString("PRIORITY"));
				incident.setIncident_state(rs.getString("INCIDENT_STATUS"));
				incident.setOpened_at(rs.getString("created_at"));
				incident.setLogged_at(rs.getString("logged_at"));
				incident.setAssigned_to(rs.getString("assigned_to"));

				incidentList.add(incident);
			}

		}catch(Exception e){

			logger.error("Exception in getIncidentList mehtod of SLAAlertDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(rs);
		}

		return incidentList;
	}

	public void updateReAssignmentList(String incidents){

		final StringBuffer updateQuery = new StringBuffer("update incidentlog set old_incident_status=INCIDENT_STATUS, INCIDENT_STATUS = 'ReAssigned' "
				                                       + " where INCIDENT_ID in ( "+incidents+")");

		DBUtil dbUtil = null;
		try{

			dbUtil = new DBUtil();
			dbUtil.executeUpdate(updateQuery.toString());
		}catch(Exception e){

			logger.error("Exception in updateReAssignmentList method of SLAAlertDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(null);
		}
	}

	public Map<Object,Object> getSLAAlertConfig(String currentDate){

		DBUtil dbUtil = null;
		ResultSet rs = null;
		SLAAlertBean slaAlertBean = null;

		Map<String,List<SLAAlertBean>> configMap=new HashMap<>();
		Map<Object,Object> resultMap=new HashMap<>();
		List <SLAAlertBean> alertList = new ArrayList<>(), configList = null;

		StringBuffer buffer = new StringBuffer();
		String key="";

		try{

			dbUtil = new DBUtil();

			buffer.append("select alert_id, app_grp_dtl,ASSGN_GRP_DTL,application_dtl,CRITERIA_DTL ,start_minutes, ");
			buffer.append("end_minutes,call_number,time_zone,start_day,end_day,offset,call_start_time,call_end_time,enabled, resource_id,COMM_CHANNEL from sla_alert_details ");
			buffer.append(" where  '"+currentDate+"' between week_start_date and week_end_date ");

			rs = dbUtil.executePreparedStatment(buffer.toString());

			while(rs.next()){

				slaAlertBean = new SLAAlertBean();
				slaAlertBean.setAlertId(rs.getLong("alert_id"));
				slaAlertBean.setApplicationGroup(rs.getString("app_grp_dtl"));
				slaAlertBean.setAssignmentGroup(rs.getString("ASSGN_GRP_DTL"));
				slaAlertBean.setPriority(rs.getString("CRITERIA_DTL"));
				slaAlertBean.setStartMinutes(rs.getLong("start_minutes"));
				slaAlertBean.setEndMinutes(rs.getLong("end_minutes"));
				slaAlertBean.setCallNumber(rs.getString("call_number"));
				slaAlertBean.setEnabled(rs.getString("enabled"));
				slaAlertBean.setOffset(rs.getInt("offset"));
				slaAlertBean.setCallStartTime(rs.getString("call_start_time"));
				slaAlertBean.setCallEndTime(rs.getString("call_end_time"));
				slaAlertBean.setApplication(rs.getString("application_dtl"));
				slaAlertBean.setTimeZone(rs.getString("time_zone"));
				slaAlertBean.setStartDay(rs.getInt("start_day"));
				slaAlertBean.setEndDay(rs.getInt("end_day"));
				slaAlertBean.setResourceId(rs.getString("resource_id"));
				slaAlertBean.setCommChannel(rs.getString("COMM_CHANNEL"));


				key = String.format("%s%s%s%s%s%s%d%s%d%s%d", slaAlertBean.getAssignmentGroup(), DELIMITER,slaAlertBean.getApplication(),
						DELIMITER,slaAlertBean.getPriority(), DELIMITER, slaAlertBean.getAlertId(), DELIMITER,
						slaAlertBean.getStartDay(), DELIMITER, slaAlertBean.getEndDay());
				if(configMap.containsKey(key)){

					configMap.get(key).add(slaAlertBean);
				}else{

					configList = new ArrayList<>();
					configList.add(slaAlertBean);

					configMap.put(key,configList);
				}

				alertList.add(slaAlertBean);

			}

			resultMap.put("list", alertList);
			resultMap.put("map", configMap);

		}catch(Exception e){

			logger.error("Exception in getSLAAlertConfig method of SLAAlertDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(rs);
		}

		return resultMap;
	}

	public Map<Object,Object> getResponseSLAAlertConfig(String currentDate){

		DBUtil dbUtil = null;
		ResultSet rs = null;
		SLAAlertBean slaAlertBean = null;

		Map<String,List<SLAAlertBean>> configMap=new HashMap<>();
		Map<Object,Object> resultMap=new HashMap<>();
		List <SLAAlertBean> alertList = new ArrayList<>(), configList = null;

		StringBuffer buffer = new StringBuffer();
		String key="";

		try{

			dbUtil = new DBUtil();

			buffer.append("select alert_id, app_grp_dtl,ASSGN_GRP_DTL,application_dtl,CRITERIA_DTL ,start_minutes, ");
			buffer.append("end_minutes,call_number,time_zone,start_day,end_day,offset,call_start_time,call_end_time,enabled,COMM_CHANNEL, resource_id from sla_response_alert_details ");
			buffer.append(" where  '"+currentDate+"' between week_start_date and week_end_date ");

			rs = dbUtil.executePreparedStatment(buffer.toString());

			while(rs.next()){

				slaAlertBean = new SLAAlertBean();
				slaAlertBean.setAlertId(rs.getLong("alert_id"));
				slaAlertBean.setApplicationGroup(rs.getString("app_grp_dtl"));
				slaAlertBean.setAssignmentGroup(rs.getString("ASSGN_GRP_DTL"));
				slaAlertBean.setPriority(rs.getString("CRITERIA_DTL"));
				slaAlertBean.setStartMinutes(rs.getLong("start_minutes"));
				slaAlertBean.setEndMinutes(rs.getLong("end_minutes"));
				slaAlertBean.setCallNumber(rs.getString("call_number"));
				slaAlertBean.setEnabled(rs.getString("enabled"));
				slaAlertBean.setOffset(rs.getInt("offset"));
				slaAlertBean.setCallStartTime(rs.getString("call_start_time"));
				slaAlertBean.setCallEndTime(rs.getString("call_end_time"));
				slaAlertBean.setApplication(rs.getString("application_dtl"));
				slaAlertBean.setTimeZone(rs.getString("time_zone"));
				slaAlertBean.setStartDay(rs.getInt("start_day"));
				slaAlertBean.setEndDay(rs.getInt("end_day"));
				slaAlertBean.setResourceId(rs.getString("resource_id"));
				slaAlertBean.setCommChannel(rs.getString("COMM_CHANNEL"));

				key = String.format("%s%s%s%s%s%s%d%s%d%s%d", slaAlertBean.getAssignmentGroup(), DELIMITER,slaAlertBean.getApplication(),
						DELIMITER,slaAlertBean.getPriority(), DELIMITER, slaAlertBean.getAlertId(), DELIMITER,
						slaAlertBean.getStartDay(), DELIMITER, slaAlertBean.getEndDay());
				if(configMap.containsKey(key)){

					configMap.get(key).add(slaAlertBean);
				}else{

					configList = new ArrayList<>();
					configList.add(slaAlertBean);

					configMap.put(key,configList);
				}

				alertList.add(slaAlertBean);

			}

			resultMap.put("list", alertList);
			resultMap.put("map", configMap);

		}catch(Exception e){

			logger.error("Exception in getResponseSLAAlertConfig method of SLAAlertDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(rs);
		}

		return resultMap;
	}

	/**
	 *
	 * @return
	 */
	public List<String> getResponseSLAAssgGrpList(){

		DBUtil dbUtil = null;
		ResultSet rs = null;
		List <String> assgGrpList = new ArrayList<>();
		StringBuffer buffer = new StringBuffer();
		String key="";

		try{

			dbUtil = new DBUtil();

			buffer.append("select distinct ASSGN_GRP_DTL from sla_response_alert_details");

			rs = dbUtil.executePreparedStatment(buffer.toString());

			while(rs.next()){
				assgGrpList.add(rs.getString("ASSGN_GRP_DTL"));
			}
		}catch(Exception e){

			logger.error("Exception in getResponseSLAAlertConfig method of SLAAlertDAOImpl : "+ e, e);
		}finally{

			dbUtil.closeConnection(rs);
		}

		return assgGrpList;
	}

	public List<SLAAlertStautsBean> getSLAAlertStatus(String incidentNumber,String assignmentGroup,String priority,long alertId){

		DBUtil dbUtil = null;
		ResultSet rs = null;
		SLAAlertStautsBean alertStatusBean = null;

		List <SLAAlertStautsBean> slaAlertStatus = new ArrayList<>();
		StringBuffer buffer = new StringBuffer();

		try{

			dbUtil = new DBUtil();

			buffer.append("select COMM_ID,INCIDENT_ID,ASSGN_GRP_DTL,CALL_NUMBER, ");
			buffer.append("CALL_SID,CALL_STATUS,CALL_PROCESS_STATUS,SMS_NUMBER,SMS_STATUS,COMM_CHANNEL, ");
			buffer.append("CRITERIA_DTL,call_time,alert_id ");
			buffer.append("from sla_alert_status_dtls  ");
			buffer.append("where INCIDENT_ID = '"+incidentNumber+"'");
			buffer.append(" and ASSGN_GRP_DTL = '"+assignmentGroup+"'");
			buffer.append(" and CRITERIA_DTL = '"+priority+"'");
			buffer.append(" and alert_id =  "+alertId);

			rs = dbUtil.executePreparedStatment(buffer.toString());

			while(rs.next()){

				alertStatusBean = new SLAAlertStautsBean();

				alertStatusBean.setCommId(rs.getInt("COMM_ID"));
				alertStatusBean.setIncidentNo(rs.getString("INCIDENT_ID"));
				alertStatusBean.setAssignmentGroup(rs.getString("ASSGN_GRP_DTL"));
				alertStatusBean.setCallNumber(rs.getString("CALL_NUMBER"));
				alertStatusBean.setCallSID(rs.getString("CALL_SID"));
				alertStatusBean.setCallStatus(rs.getString("CALL_STATUS"));
				alertStatusBean.setCallProcessStatus(rs.getString("CALL_PROCESS_STATUS"));
				alertStatusBean.setSmsNumber(rs.getString("SMS_NUMBER"));
				alertStatusBean.setSmsStatus(rs.getString("SMS_STATUS"));
				alertStatusBean.setCommChannel(rs.getString("COMM_CHANNEL"));
				alertStatusBean.setCriteriaDtl(rs.getString("CRITERIA_DTL"));
				alertStatusBean.setCallTime(rs.getString("call_time"));
				alertStatusBean.setAlertId(rs.getInt("alert_id"));

				slaAlertStatus.add(alertStatusBean);
			}

		}catch(Exception e){

			logger.error("Exception in getSLAAlertStatus method of SLAAlertDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(rs);
		}

		return slaAlertStatus;
	}

	public void insertSLACommStatus(SLAAlertStautsBean alertStatusBean){

		final StringBuffer insertBuffer = new StringBuffer();
		DBUtil dbUtil = null;

		try{

			dbUtil = new DBUtil();
			insertBuffer.append("insert into sla_alert_status_dtls(INCIDENT_ID,ASSGN_GRP_DTL,CALL_NUMBER, ");
			insertBuffer.append("COMM_CHANNEL,CRITERIA_DTL,call_time,alert_id,CALL_SID,resource_id) ");
			insertBuffer.append("values('"+alertStatusBean.getIncidentNo()+"','"+alertStatusBean.getAssignmentGroup()+"',");
			insertBuffer.append("'"+alertStatusBean.getCallNumber()+"','"+alertStatusBean.getCommChannel()+"',");
			insertBuffer.append("'"+alertStatusBean.getCriteriaDtl()+"','"+alertStatusBean.getCallTime()+"','"+alertStatusBean.getAlertId()+"',");
			insertBuffer.append("'"+alertStatusBean.getCallSID()+"','"+alertStatusBean.getResourceId()+"')");

			dbUtil.executeUpdate(insertBuffer.toString());

		}catch(Exception e){

			logger.error("Exception in insertSLACommStatus method of SLAAlertDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(null);
		}
	}

	public List<SLAAlertStautsBean> getResponseSLAAlertStatus(String incidentNumber,String assignmentGroup,String priority,long alertId){

		DBUtil dbUtil = null;
		ResultSet rs = null;
		SLAAlertStautsBean alertStatusBean = null;

		List <SLAAlertStautsBean> slaAlertStatus = new ArrayList<>();
		StringBuffer buffer = new StringBuffer();

		try{

			dbUtil = new DBUtil();

			buffer.append("select COMM_ID,INCIDENT_ID,ASSGN_GRP_DTL,CALL_NUMBER, ");
			buffer.append("CALL_SID,CALL_STATUS,CALL_PROCESS_STATUS,SMS_NUMBER,SMS_STATUS,COMM_CHANNEL, ");
			buffer.append("CRITERIA_DTL,call_time,alert_id ");
			buffer.append("from sla_response_alert_status_dtls  ");
			buffer.append("where INCIDENT_ID = '"+incidentNumber+"'");
			buffer.append(" and ASSGN_GRP_DTL = '"+assignmentGroup+"'");
			buffer.append(" and CRITERIA_DTL = '"+priority+"'");
			buffer.append(" and alert_id =  "+alertId);



			rs = dbUtil.executePreparedStatment(buffer.toString());

			while(rs.next()){

				alertStatusBean = new SLAAlertStautsBean();

				alertStatusBean.setCommId(rs.getInt("COMM_ID"));
				alertStatusBean.setIncidentNo(rs.getString("INCIDENT_ID"));
				alertStatusBean.setAssignmentGroup(rs.getString("ASSGN_GRP_DTL"));
				alertStatusBean.setCallNumber(rs.getString("CALL_NUMBER"));
				alertStatusBean.setCallSID(rs.getString("CALL_SID"));
				alertStatusBean.setCallStatus(rs.getString("CALL_STATUS"));
				alertStatusBean.setCallProcessStatus(rs.getString("CALL_PROCESS_STATUS"));
				alertStatusBean.setSmsNumber(rs.getString("SMS_NUMBER"));
				alertStatusBean.setSmsStatus(rs.getString("SMS_STATUS"));
				alertStatusBean.setCommChannel(rs.getString("COMM_CHANNEL"));
				alertStatusBean.setCriteriaDtl(rs.getString("CRITERIA_DTL"));
				alertStatusBean.setCallTime(rs.getString("call_time"));
				alertStatusBean.setAlertId(rs.getInt("alert_id"));

				slaAlertStatus.add(alertStatusBean);
			}

		}catch(Exception e){

			logger.error("Exception in getResponseSLAAlertStatus method of SLAAlertDAOImpl : "+ e.getLocalizedMessage(), e);
		}finally{

			dbUtil.closeConnection(rs);
		}

		return slaAlertStatus;
	}

	public void insertResponseSLACommStatus(SLAAlertStautsBean alertStatusBean){

		final StringBuffer insertBuffer = new StringBuffer();
		DBUtil dbUtil = null;

		try{

			dbUtil = new DBUtil();
			insertBuffer.append("insert into sla_response_alert_status_dtls(INCIDENT_ID,ASSGN_GRP_DTL,CALL_NUMBER, ");
			insertBuffer.append("COMM_CHANNEL,CRITERIA_DTL,call_time,alert_id,CALL_SID,resource_id) ");
			insertBuffer.append("values('"+alertStatusBean.getIncidentNo()+"','"+alertStatusBean.getAssignmentGroup()+"',");
			insertBuffer.append("'"+alertStatusBean.getCallNumber()+"','"+alertStatusBean.getCommChannel()+"',");
			insertBuffer.append("'"+alertStatusBean.getCriteriaDtl()+"','"+alertStatusBean.getCallTime()+"','"+alertStatusBean.getAlertId()+"',");
			insertBuffer.append("'"+alertStatusBean.getCallSID()+"','"+alertStatusBean.getResourceId()+"')");

			dbUtil.executeUpdate(insertBuffer.toString());

		}catch(Exception e){

			logger.error("Exception in insertResponseSLACommStatus method of SLAAlertDAOImpl : "+ e.getLocalizedMessage(), e);
		}finally{

			dbUtil.closeConnection(null);
		}
	}

	// new change done on 27-6-2018
	public List<Incident> getCallLevelDetails(String incidents) {

		DBUtil dbUtil = null;
		ResultSet rs = null;
		Incident incident = null;

		List<Incident> incidentList = new ArrayList<>();
		StringBuffer buffer = new StringBuffer();
		try {

			dbUtil = new DBUtil();

			/*Changes for priority change enhancement start*/
			buffer.append("select incident_id, concat('Level ',max(alert_id)) as number_level, max(alert_id) as level_value"
					     + " from call_alert_status_dtls cal "
					    + "where cal.incident_id in (" + incidents + ") group by incident_id ");
			/*Changes for priority change enhancement end*/

			rs = dbUtil.executePreparedStatment(buffer.toString());

			while (rs.next()) {

				incident = new Incident();
				incident.setNumber(rs.getString("incident_id"));
				incident.setNumberLevel(rs.getString("number_level"));
				incident.setLevelValue(rs.getInt("level_value"));

				incidentList.add(incident);
			}

		} catch (Exception e) {

			logger.error("Exception in getCallLevelDetails mehtod of SLAAlertDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(rs);
		}
		return incidentList;

	}

	public List<SLAAlertCallStatusBean> getSLAAlertLevelDetails(String incidents) {

		DBUtil dbUtil = null;
		ResultSet rs = null;
		SLAAlertCallStatusBean alertStatusBean = null;

		List<SLAAlertCallStatusBean> slaAlertCallStatusList = new ArrayList<>();
		StringBuffer buffer = new StringBuffer();
		try {

			dbUtil = new DBUtil();

			buffer.append("select sla.incident_id, Max(sla.alert_id) as alert_id from sla_alert_status_dtls sla "
					+ "where sla.incident_id in (" + incidents + ") group by sla.incident_id");

			rs = dbUtil.executePreparedStatment(buffer.toString());

			while (rs.next()) {

				alertStatusBean = new SLAAlertCallStatusBean();
				alertStatusBean.setIncidentNo(rs.getString("incident_id"));
				alertStatusBean.setAlertId(rs.getString("alert_id"));

				slaAlertCallStatusList.add(alertStatusBean);
			}

		} catch (Exception e) {

			logger.error("Exception in getSLAAlertLevelDetails mehtod of SLAAlertDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(rs);
		}
		return slaAlertCallStatusList;

	}

	public void updateResponseSLAAlertStatus(){

		CommunicationAPIConfig apiConfig = null;
	    Map<String, String> lmap = null, maps =new HashMap<>();

		final StringBuffer queryBuffer = new StringBuffer();

		queryBuffer.append("select ssd.comm_id as comm_id ,ssd.incident_id as incident_id, ssd.CALL_SID as SID  ");
		queryBuffer.append("from sla_response_alert_status_dtls ssd, sla_response_alert_details sad ");
		queryBuffer.append("where sad.ASSGN_GRP_DTL = ssd.ASSGN_GRP_DTL ");
		queryBuffer.append("and sad.CRITERIA_DTL = ssd.CRITERIA_DTL ");
		queryBuffer.append("and sad.alert_id = ssd.alert_id ");
		queryBuffer.append("and sad.call_number = ssd.CALL_NUMBER ");
		queryBuffer.append("and upper(sad.ENABLED) = 'Y' ");
		queryBuffer.append("and upper(ssd.COMM_CHANNEL) = 'CALL' ");
		queryBuffer.append("and ((ssd.CALL_STATUS is null) OR ");
		queryBuffer.append(" (upper(ssd.call_status) != 'COMPLETED' AND UPPER(ssd.call_status) != 'FAILED' ");
		queryBuffer.append("  AND UPPER(ssd.call_status) != 'NO-ANSWER' AND UPPER(ssd.call_status) != 'BUSY')) ");

		StringBuffer updateBuffer = null;

		DBUtil dbUtil = null;
		ResultSet rss = null;

		String duration = "",status = "";

		try{

			dbUtil = new DBUtil();

			apiConfig = Configurations.getCommunicationAPIConfig();
			maps.put("ACCOUNT_SID", apiConfig.getCallAccountSID());
			maps.put("AUTH_TOKEN", apiConfig.getAuthToken());
			maps.put("check", "true");

			rss = dbUtil.executePreparedStatment(queryBuffer.toString());

			while(rss.next()){

				maps.put("sid", rss.getString("SID"));
				lmap = MakeCall.CheckCallStatus(maps);

				if(lmap!=null){

					duration = lmap.get("duration");
					status = lmap.get("status");

					updateBuffer = new StringBuffer();
					updateBuffer.append("update sla_response_alert_status_dtls ");
					updateBuffer.append("set CALL_STATUS = '"+status+"', CALL_PROCESS_STATUS = 'true' ");
					updateBuffer.append("where comm_id =  "+rss.getString("comm_id"));

					dbUtil.executeUpdate(updateBuffer.toString());
				}
			}

		}catch(Exception e){

			logger.error("Exception in updateResponseSLAAlertStatus method of SLAAlertDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(rss);
		}
	}

	public Map<Object, Object> getSlaAlertConfigForWeekRoaster(String currentWeekStartDate, String currentWeekEndDate, String nextWeekStartDate, String nextWeekEndDate, String secondNextWeekStartDate, String secondNextWeekEndDate) {
		DBUtil dbUtil = null;
		ResultSet rs = null;

		List<com.myalert.model.SLAAlertRouterBean> currentWeekAlertList = new ArrayList<>();
		List<com.myalert.model.SLAAlertRouterBean> nextWeekAlertList = new ArrayList<>();
		List<com.myalert.model.SLAAlertRouterBean> secondNextWeekAlertList = new ArrayList<>();
		Map<Object, Object> resultMap = new HashMap<>();

		StringBuffer buffer = new StringBuffer();

		try {

			dbUtil = new DBUtil();

			buffer.append("select alert_id, app_grp_dtl,ASSGN_GRP_DTL,application_dtl, CRITERIA_DTL ,start_minutes, ");
			buffer.append("week_start_date, week_end_date,time_zone,start_day ,end_day,");
			buffer.append("end_minutes,call_number,offset,call_start_time,call_end_time, ");
			buffer.append("enabled, COMM_CHANNEL,resource_id from myalertbot.sla_alert_details where enabled='Y'");

			rs = dbUtil.executePreparedStatment(buffer.toString());

			while (rs.next()) {
				if (currentWeekStartDate.equalsIgnoreCase(rs.getString("week_start_date")) && currentWeekEndDate.equalsIgnoreCase(rs.getString("week_end_date"))) {
					currentWeekAlertList.add(setSLAAlertBean(rs));
				}

				if (nextWeekStartDate.equalsIgnoreCase(rs.getString("week_start_date")) && nextWeekEndDate.equalsIgnoreCase(rs.getString("week_end_date"))) {
					nextWeekAlertList.add(setSLAAlertBean(rs));
				}
				if (secondNextWeekStartDate.equalsIgnoreCase(rs.getString("week_start_date")) && secondNextWeekEndDate.equalsIgnoreCase(rs.getString("week_end_date"))) {
					secondNextWeekAlertList.add(setSLAAlertBean(rs));
				}
			}
			resultMap.put("currentWeek", currentWeekAlertList);
			resultMap.put("nextWeek", nextWeekAlertList);
			resultMap.put("secondNextWeek", secondNextWeekAlertList);
		} catch (Exception e) {

			logger.error("Exception in getSlaAlertConfigForWeekRoaster method of SLAAlertDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(rs);
		}

		return resultMap;

	}

	private SLAAlertRouterBean setSLAAlertBean(ResultSet rs) throws SQLException {
		SLAAlertRouterBean slaAlertBean = new com.myalert.model.SLAAlertRouterBean();
		slaAlertBean.setAlertId(rs.getLong("alert_id"));
		slaAlertBean.setApplicationGroup(rs.getString("app_grp_dtl"));
		slaAlertBean.setAssignmentGroup(rs.getString("ASSGN_GRP_DTL"));
		slaAlertBean.setPriority(rs.getString("CRITERIA_DTL"));
		slaAlertBean.setStartMinutes(rs.getLong("start_minutes"));
		slaAlertBean.setEndMinutes(rs.getLong("end_minutes"));
		slaAlertBean.setCallNumber(rs.getString("call_number"));
		slaAlertBean.setEnabled(rs.getString("enabled"));
		slaAlertBean.setOffset(rs.getInt("offset"));
		slaAlertBean.setCallStartTime(rs.getString("call_start_time"));
		slaAlertBean.setCallEndTime(rs.getString("call_end_time"));
		slaAlertBean.setWeekStartDate(rs.getString("week_start_date"));
		slaAlertBean.setWeekEndDate(rs.getString("week_end_date"));
		slaAlertBean.setTimeZone(rs.getString("time_zone"));
		slaAlertBean.setStartDay(Integer.parseInt(rs.getString("start_day")));
		slaAlertBean.setEndDay(Integer.parseInt(rs.getString("end_day")));
		slaAlertBean.setApplication(rs.getString("application_dtl"));
		slaAlertBean.setCommChannel(rs.getString("COMM_CHANNEL"));
		slaAlertBean.setResourceId(rs.getString("resource_id"));
		return slaAlertBean;
	}

	public void insertSlaAlertConfigDetails(List<com.myalert.model.SLAAlertRouterBean> slaAlertList, String weekStartDate, String weekEndDate) {
		DBUtil dbUtil = new DBUtil();
		Connection connection = dbUtil.getConnection();
		try {
			try (PreparedStatement statement = connection.prepareStatement(SLA_ALERT_INSERT_QUERY)) {
				slaAlertList.forEach(slaAlertBean -> {
					try {
						statement.setInt(1, (int) slaAlertBean.getAlertId());
						statement.setString(2, weekStartDate);
						statement.setString(3, weekEndDate);
						statement.setString(4, slaAlertBean.getApplicationGroup());
						statement.setString(5, slaAlertBean.getAssignmentGroup());
						statement.setString(6, slaAlertBean.getApplication());
						statement.setString(7, slaAlertBean.getPriority());
						statement.setInt(8, (int) slaAlertBean.getStartMinutes());
						statement.setInt(9, (int) slaAlertBean.getEndMinutes());
						statement.setString(10, slaAlertBean.getCallNumber());
						statement.setInt(11, slaAlertBean.getOffset());
						statement.setString(12, slaAlertBean.getCallStartTime());
						statement.setString(13, slaAlertBean.getCallEndTime());
						statement.setString(14, slaAlertBean.getTimeZone());
						statement.setInt(15, slaAlertBean.getStartDay());
						statement.setInt(16, slaAlertBean.getEndDay());
						statement.setString(17, slaAlertBean.getEnabled());
						statement.setString(18, slaAlertBean.getCommChannel());
						statement.setString(19, slaAlertBean.getResourceId());
						statement.addBatch();
					} catch (Exception ignored) {
					}
				});
				dbUtil.executeBatch(statement, connection);
			}
		} catch (Exception e) {
			logger.error(MessageFormat.format("Exception in insertSLAAlertConfigDetails method of SLAAlertDAOImpl : {0}", e));
		}
	}

	public Map<Object, Object> getSlaResponseAlertConfigForWeekRoaster(String currentWeekStartDate, String currentWeekEndDate, String nextWeekStartDate, String nextWeekEndDate, String secondNextWeekStartDate, String secondNextWeekEndDate) {
		DBUtil dbUtil = null;
		ResultSet rs = null;
		com.myalert.model.SLAResponseAlertRouterBean slaAlertBean = null;

		List<com.myalert.model.SLAResponseAlertRouterBean> currentWeekAlertList = new ArrayList<>();
		List<com.myalert.model.SLAResponseAlertRouterBean> nextWeekAlertList = new ArrayList<>();
		List<com.myalert.model.SLAResponseAlertRouterBean> secondNextWeekAlertList = new ArrayList<>();
		Map<Object, Object> resultMap = new HashMap<>();

		StringBuffer buffer = new StringBuffer();

		try {

			dbUtil = new DBUtil();

			buffer.append("select alert_id, app_grp_dtl,ASSGN_GRP_DTL,application_dtl,CRITERIA_DTL ,start_minutes, ");
			buffer.append("week_start_date, week_end_date,time_zone,start_day ,end_day, ");
			buffer.append("end_minutes,call_number,offset,call_start_time,call_end_time, ");
			buffer.append("enabled,COMM_CHANNEL,resource_id  from myalertbot.sla_response_alert_details where enabled='Y'");

			rs = dbUtil.executePreparedStatment(buffer.toString());

			while (rs.next()) {

				if (currentWeekStartDate.equalsIgnoreCase(rs.getString("week_start_date")) && currentWeekEndDate.equalsIgnoreCase(rs.getString("week_end_date"))) {
					currentWeekAlertList.add(setSLAResponseAlertBean(rs));
				}

				if (nextWeekStartDate.equalsIgnoreCase(rs.getString("week_start_date")) && nextWeekEndDate.equalsIgnoreCase(rs.getString("week_end_date"))) {
					nextWeekAlertList.add(setSLAResponseAlertBean(rs));
				}
				if (secondNextWeekStartDate.equalsIgnoreCase(rs.getString("week_start_date")) && secondNextWeekEndDate.equalsIgnoreCase(rs.getString("week_end_date"))) {
					secondNextWeekAlertList.add(setSLAResponseAlertBean(rs));
				}
			}
			resultMap.put("currentWeek", currentWeekAlertList);
			resultMap.put("nextWeek", nextWeekAlertList);
			resultMap.put("secondNextWeek", secondNextWeekAlertList);
		} catch (Exception e) {

			logger.error("Exception in getSlaResponseAlertConfigForWeekRoaster method of SLAAlertDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(rs);
		}
		return resultMap;

	}

	private SLAResponseAlertRouterBean setSLAResponseAlertBean(ResultSet rs) throws SQLException {
		SLAResponseAlertRouterBean slaAlertBean = new com.myalert.model.SLAResponseAlertRouterBean();
		slaAlertBean.setAlertId(rs.getLong("alert_id"));
		slaAlertBean.setApplicationGroup(rs.getString("app_grp_dtl"));
		slaAlertBean.setAssignmentGroup(rs.getString("ASSGN_GRP_DTL"));
		slaAlertBean.setPriority(rs.getString("CRITERIA_DTL"));
		slaAlertBean.setStartMinutes(rs.getLong("start_minutes"));
		slaAlertBean.setEndMinutes(rs.getLong("end_minutes"));
		slaAlertBean.setCallNumber(rs.getString("call_number"));
		slaAlertBean.setEnabled(rs.getString("enabled"));
		slaAlertBean.setOffset(rs.getInt("offset"));
		slaAlertBean.setCallStartTime(rs.getString("call_start_time"));
		slaAlertBean.setCallEndTime(rs.getString("call_end_time"));
		slaAlertBean.setWeekStartDate(rs.getString("week_start_date"));
		slaAlertBean.setWeekEndDate(rs.getString("week_end_date"));
		slaAlertBean.setTimeZone(rs.getString("time_zone"));
		slaAlertBean.setStartDay(Integer.parseInt(rs.getString("start_day")));
		slaAlertBean.setEndDay(Integer.parseInt(rs.getString("end_day")));
		slaAlertBean.setApplication(rs.getString("application_dtl"));
		slaAlertBean.setCommChannel(rs.getString("COMM_CHANNEL"));
		slaAlertBean.setResourceId(rs.getString("resource_id"));
		return slaAlertBean;
	}

	public void insertSlaResponseAlertConfigDetails(List<com.myalert.model.SLAResponseAlertRouterBean> slaAlertList, String weekStartDate, String weekEndDate) {
		DBUtil dbUtil = new DBUtil();
		Connection connection = dbUtil.getConnection();
		try {
			try (PreparedStatement statement = connection.prepareStatement(SLA_RESPONSE_INSERT_QUERY)) {
				slaAlertList.forEach(slaResponseAlertBean -> {
					try {
						statement.setInt(1, (int) slaResponseAlertBean.getAlertId());
						statement.setString(2, weekStartDate);
						statement.setString(3, weekEndDate);
						statement.setString(4, slaResponseAlertBean.getApplicationGroup());
						statement.setString(5, slaResponseAlertBean.getAssignmentGroup());
						statement.setString(6, slaResponseAlertBean.getApplication());
						statement.setString(7, slaResponseAlertBean.getPriority());
						statement.setInt(8, (int) slaResponseAlertBean.getStartMinutes());
						statement.setInt(9, (int) slaResponseAlertBean.getEndMinutes());
						statement.setString(10, slaResponseAlertBean.getCallNumber());
						statement.setInt(11, slaResponseAlertBean.getOffset());
						statement.setString(12, slaResponseAlertBean.getCallStartTime());
						statement.setString(13, slaResponseAlertBean.getCallEndTime());
						statement.setString(14, slaResponseAlertBean.getTimeZone());
						statement.setInt(15, slaResponseAlertBean.getStartDay());
						statement.setInt(16, slaResponseAlertBean.getEndDay());
						statement.setString(17, slaResponseAlertBean.getEnabled());
						statement.setString(18, slaResponseAlertBean.getCommChannel());
						statement.setString(19, slaResponseAlertBean.getResourceId());
						statement.addBatch();
					} catch (Exception ignored) {
					}
				});
				dbUtil.executeBatch(statement, connection);
			}
		} catch (Exception e) {
			logger.error(MessageFormat.format("Exception in insertSlaResponseAlertConfigDetails method of SLAAlertDAOImpl : {0}", e));
		}
	}

	public String getCOMChannel(String currentDate,String assignmentGroup,String phoneNumber,String tableName){

		DBUtil dbUtil = null;
		ResultSet rs = null;

		StringBuilder builder = new StringBuilder();

		try{

			dbUtil = new DBUtil();

			builder.append("select COMM_CHANNEL from ").append(tableName).append(" ");
			builder.append(" where  '").append(currentDate).append("' between week_start_date and week_end_date and ASSGN_GRP_DTL='")
					.append(assignmentGroup).append("' and call_number='").append(phoneNumber).append("' ");

			rs = dbUtil.executePreparedStatment(builder.toString());

			while(rs.next()) {
				String commChannel = rs.getString("COMM_CHANNEL");
				if (!Strings.isNullOrEmpty(commChannel)){
					return commChannel;
				}
			}

		}catch(Exception e){
			logger.error("Exception in getCOMMChannel method of SLAAlertDAOImpl : "+ e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(rs);
		}

		return null;
	}

	public boolean getSLASMSAlertStatus(String incidentNumber, long alertId, String phoneNumber, String loggedAt) {

		DBUtil dbUtil = null;
		ResultSet rs = null;
		StringBuffer buffer = new StringBuffer();

		boolean smsSent = false;

		try{

			dbUtil = new DBUtil();

			buffer.append("select 1 ");
			buffer.append("from sla_sms_alert_status_dtls ");
			buffer.append("where INCIDENT_ID = '"+incidentNumber+"'");
			buffer.append(" and alert_id =  "+alertId);
			buffer.append(" and SMS_NUMBER =  '"+phoneNumber+"'");
			buffer.append(" and sms_time >=  '"+loggedAt+"'");

			rs = dbUtil.executePreparedStatment(buffer.toString());

			if(rs.next()){

				smsSent = true;
			}

		}catch(Exception e){

			logger.error("Exception in getSLAAlertStatus method of SLAAlertDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(rs);
		}

		return smsSent;

	}

	public void insertResponseSLASMSCommStatus(SLAAlertStautsBean alertStatusBean) {
		final StringBuffer insertBuffer = new StringBuffer();
		DBUtil dbUtil = null;

		try{

			dbUtil = new DBUtil();
			insertBuffer.append("insert into sla_sms_response_alert_status_dtls(INCIDENT_ID,ASSGN_GRP_DTL, ");
			insertBuffer.append("SMS_NUMBER,SMS_STATUS,CRITERIA_DTL,sms_time,alert_id,sms_sid,resource_id) ");
			insertBuffer.append("values('"+alertStatusBean.getIncidentNo()+"','"+alertStatusBean.getAssignmentGroup()+"',");
			insertBuffer.append("'"+alertStatusBean.getSmsNumber()+"','"+alertStatusBean.getSmsStatus()+"',");
			insertBuffer.append("'"+alertStatusBean.getCriteriaDtl()+"','"+alertStatusBean.getCallTime()+"','"+alertStatusBean.getAlertId()+"',");
			insertBuffer.append("'"+alertStatusBean.getCallSID()+"','"+alertStatusBean.getResourceId()+"') ");

			dbUtil.executeUpdate(insertBuffer.toString());

		}catch(Exception e){

			logger.error("Exception in insertResponseSLACommStatus method of SLAAlertDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(null);
		}
	}

	public boolean getResponseSLASMSAlertStatus(String incidentNumber, long alertId, String phoneNumber, String loggedAt){

		DBUtil dbUtil = null;
		ResultSet rs = null;
		StringBuffer buffer = new StringBuffer();

		boolean smsSent = false;

		try{

			dbUtil = new DBUtil();

			buffer.append("select 1 ");
			buffer.append("from sla_sms_response_alert_status_dtls ");
			buffer.append("where INCIDENT_ID = '"+incidentNumber+"'");
			buffer.append(" and alert_id =  "+alertId);
			buffer.append(" and SMS_NUMBER = '"+phoneNumber+"'");
			buffer.append(" and sms_time >= '"+loggedAt+"'");

			rs = dbUtil.executePreparedStatment(buffer.toString());

			if(rs.next()){

				smsSent = true;
			}

		}catch(Exception e){

			logger.error("Exception in getResponseSLASMSAlertStatus method of SLAAlertDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(rs);
		}

		return smsSent;
	}

	public void insertSLASMSCommStatus(SLAAlertStautsBean alertStatusBean){

		final StringBuffer insertBuffer = new StringBuffer();
		DBUtil dbUtil = null;

		try{

			dbUtil = new DBUtil();
			insertBuffer.append("insert into sla_sms_alert_status_dtls(INCIDENT_ID,ASSGN_GRP_DTL, ");
			insertBuffer.append("SMS_NUMBER,SMS_STATUS,CRITERIA_DTL,sms_time,alert_id,sms_sid,resource_id) ");
			insertBuffer.append("values('"+alertStatusBean.getIncidentNo()+"','"+alertStatusBean.getAssignmentGroup()+"',");
			insertBuffer.append("'"+alertStatusBean.getCallNumber()+"','"+alertStatusBean.getSmsStatus()+"',");
			insertBuffer.append("'"+alertStatusBean.getCriteriaDtl()+"','"+alertStatusBean.getCallTime()+"','"+alertStatusBean.getAlertId()+"',");
			insertBuffer.append("'"+alertStatusBean.getCallSID()+"','"+alertStatusBean.getResourceId()+"') ");

			dbUtil.executeUpdate(insertBuffer.toString());

		}catch(Exception e){

			logger.error("Exception in insertSLASMSCommStatus method of SLAAlertDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(null);
		}
	}


}
