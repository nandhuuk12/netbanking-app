package com.myalert.DAOImpl;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.myalert.model.CallAlertStatusBean;
import com.myalert.model.CriticalUpdateCommentsBean;
import com.myalert.model.CriticalUpdateConfigBean;
import com.myalert.utils.DBUtil;
import com.myalert.utils.MyAlertDBConstants;


@Component
public class CriticalAlertDAOImpl extends MyAlertDBConstants{

   	private final static Logger logger = LoggerFactory.getLogger(CriticalAlertDAOImpl.class);
	private final static String DELIMITER = "_",CALL_ALERT="Y",REASSIGNED = "ReAssigned",
			                    RESOLVED="Resolved",CLOSED="Closed";

	public Map<Object,Object> getCriticalAlertConfig(){

		DBUtil dbUtil = null;
		ResultSet rs = null;
		CriticalUpdateConfigBean criticalUpdateAlertBean = null;

		Map<String,List<CriticalUpdateConfigBean>> configMap=new HashMap<>();
		Map<Object,Object> resultMap=new HashMap<>();
		List <CriticalUpdateConfigBean> alertList = new ArrayList<>(), configList = null;

		StringBuffer buffer = new StringBuffer();
		String key;


		try{

			dbUtil = new DBUtil();

            buffer.append("select config_id, alert_id, ASSGN_GRP_DTL,application_dtl,CRITERIA_DTL,resource_id, call_number,");
            buffer.append("sms_number,email,teams_channel, logged_at, sms_flag, call_flag, email_flag, teams_channel_flag from critical_incident_config");
			rs = dbUtil.executePreparedStatment(buffer.toString());

			while(rs.next()){

				criticalUpdateAlertBean = new CriticalUpdateConfigBean();
				criticalUpdateAlertBean.setConfigId(rs.getInt("config_id"));
				criticalUpdateAlertBean.setAlertId(rs.getLong("alert_id"));
				criticalUpdateAlertBean.setAssignmentGroup(rs.getString("ASSGN_GRP_DTL"));
				criticalUpdateAlertBean.setApplication(rs.getString("application_dtl"));
				criticalUpdateAlertBean.setPriority(rs.getString("CRITERIA_DTL"));
				criticalUpdateAlertBean.setResourceId(rs.getString("resource_id"));
				criticalUpdateAlertBean.setCallNumber(rs.getString("call_number"));
				criticalUpdateAlertBean.setSmsNumber(rs.getString("sms_number"));
				criticalUpdateAlertBean.setEmail(rs.getString("email"));
				criticalUpdateAlertBean.setTeamsChannel(rs.getString("teams_channel"));
				criticalUpdateAlertBean.setLoggedAt(rs.getString("logged_at"));
				criticalUpdateAlertBean.setSmsFlag(rs.getString("sms_flag"));
				criticalUpdateAlertBean.setCallFlag(rs.getString("call_flag"));
				criticalUpdateAlertBean.setEmailFlag(rs.getString("email_flag"));
				criticalUpdateAlertBean.setTeamsFlag(rs.getString("teams_channel_flag"));
                key = String.format("%s%s%s%s%s", criticalUpdateAlertBean.getAssignmentGroup(), DELIMITER,criticalUpdateAlertBean.getApplication(),
                        DELIMITER,criticalUpdateAlertBean.getPriority());

				if(configMap.containsKey(key)){

					configMap.get(key).add(criticalUpdateAlertBean);
				}else{

					configList = new ArrayList<>();
					configList.add(criticalUpdateAlertBean);

					configMap.put(key,configList);
				}

				alertList.add(criticalUpdateAlertBean);

			}

			resultMap.put("list", alertList);
			resultMap.put("map", configMap);

		}catch(Exception e){

			logger.error("Exception in getCALLAlertConfig method of CallAlertDAOImpl : "+ e.getLocalizedMessage(), e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(rs);
		}

		return resultMap;
	}

    public List<CriticalUpdateCommentsBean> getCriticalIncidentList(){

		DBUtil dbUtil = null;
		ResultSet rs = null;
		CriticalUpdateCommentsBean crCommentsBean =  null;

		List<CriticalUpdateCommentsBean> crCommentsList = new ArrayList<>();
		StringBuffer buffer = new StringBuffer();
		try{

			dbUtil = new DBUtil();

            buffer.append("select comment_id, incident_id, ASSGN_GRP_DTL, application_dtl, CRITERIA_DTL, servicenow_flag, ");
            //buffer.append("sms_flag, call_flag, email_flag, teams_channel_flag,");
			buffer.append("servicenow_processed, sms_processed, call_processed, email_processed, teams_channel_processed, comments, logged_at ");
			buffer.append("from critical_incident_comments where (servicenow_processed='N' OR sms_processed='N' OR call_processed='N' OR email_processed='N' OR "
					+ "teams_channel_processed='N')");

			rs = dbUtil.executePreparedStatment(buffer.toString());

			while(rs.next()){

				crCommentsBean = new CriticalUpdateCommentsBean();
				crCommentsBean.setCommentId(rs.getInt("comment_id"));
				crCommentsBean.setIncidentId(rs.getString("incident_id"));
				crCommentsBean.setAssignmentGroup(rs.getString("ASSGN_GRP_DTL"));
				crCommentsBean.setApplication(rs.getString("application_dtl"));
				crCommentsBean.setPriority(rs.getString("CRITERIA_DTL"));
				crCommentsBean.setServiceNowFlag(rs.getString("servicenow_flag"));
				/*crCommentsBean.setSmsFlag(rs.getString("sms_flag"));
				crCommentsBean.setCallFlag(rs.getString("call_flag"));
				crCommentsBean.setEmailFlag(rs.getString("email_flag"));
				crCommentsBean.setTeamsFlag(rs.getString("teams_channel_flag"));*/
				crCommentsBean.setServiceNowProcessed(rs.getString("servicenow_processed"));
				crCommentsBean.setSmsProcessed(rs.getString("sms_processed"));
				crCommentsBean.setCallProcessed(rs.getString("call_processed"));
				crCommentsBean.setEmailProcessed(rs.getString("email_processed"));
				crCommentsBean.setTeamsProcessed(rs.getString("teams_channel_processed"));
				crCommentsBean.setComments(rs.getString("comments"));
				crCommentsBean.setLoggedAt(rs.getString("logged_at"));

				crCommentsList.add(crCommentsBean);
			}

		}catch(Exception e){

			logger.error("Exception in getIncidentListForMultiCall mehtod of CallAlertDAOImpl : "+ e.getLocalizedMessage(), e);
		}finally{

			dbUtil.closeConnection(rs);
		}

		return crCommentsList;
	}

	public void insertCallCommStatus(CallAlertStatusBean alertStatusBean, String incidentId) {

		final StringBuffer insertBuffer = new StringBuffer();
		DBUtil dbUtil = null;

		try {

			dbUtil = new DBUtil();
			insertBuffer.append("insert into critical_inc_update_alert_status_dtls(INCIDENT_ID,ASSGN_GRP_DTL,CALL_NUMBER, ");
			insertBuffer.append("COMM_CHANNEL,CRITERIA_DTL,call_time,alert_id,CALL_SID,resource_id) ");
			insertBuffer.append(
					"values('" + incidentId + "','" + alertStatusBean.getAssignmentGroup() + "',");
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

	/*public void updateCommProcessedStatus(String incidents){

		DBUtil dbUtil = null;
		final String updateQuery= "update critical_incident_comments set comm_processed = 'Y' where incident_id in ("+incidents+")";

		try{

			dbUtil = new DBUtil();
			dbUtil.executeUpdate(updateQuery);

		}catch(Exception e){

			logger.error("Exception in updateCommProcessedStatus method of IncidentDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(null);
		}
	}*/

	public void updateCriticalIncidentComments(String columnName, int commentId){

		DBUtil dbUtil = null;
		final String updateQuery= "update critical_incident_comments set " + columnName + "= 'Y' where comment_id=" + commentId;

		try{

			dbUtil = new DBUtil();
			dbUtil.executeUpdate(updateQuery);

		}catch(Exception e){
			logger.error("Exception in updateCriticalIncidentComments method of CriticalAlertDAOImpl : "+ e);
		}finally{
			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}

	public String getSnowSysId(String incidentId) {
		DBUtil dbUtil = null;
		ResultSet rss = null;
		String snowSysId = null;
		try {

			dbUtil = new DBUtil();
			String qry =  "SELECT snow_sys_id FROM incidentlog where incident_id='" + incidentId +"'";

			rss = dbUtil.executePreparedStatment(qry);
			while (rss.next()) {
				snowSysId = rss.getString("snow_sys_id");
			}

		} catch (Exception e) {
			System.err.println(e.getMessage());
			logger.error("Exception in getSnowSysId method of CriticalAlertDAOImpl : " + e);
		} finally {
			dbUtil.closeConnection(rss);
		}
		return snowSysId;
	}
}