package com.myalert.DAOImpl;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;

import com.myalert.model.AssigneePredictionResponse;
import com.myalert.model.Incident;
import com.myalert.utils.DBUtil;
import com.myalert.utils.MyAlertDBConstants;

public class ApplicationClassifierDAOImpl extends MyAlertDBConstants{

	private final static Logger logger = Logger.getLogger(AssignmentGrpAssignmentDAOImpl.class);

	public List<Incident> getUnClassifiedIncidents(){

		List<Incident> incidentDetails = null;

		DBUtil dbUtil = null;
		ResultSet rss = null;

		Incident incident =  null;

		final StringBuffer incidentQuery = new StringBuffer();

		try{

			incidentQuery.append("select incident_id, ASSGN_GRP_DTL, PRIORITY ,INCIDENT_STATUS,created_at, logged_at, short_description, snow_sys_id ");
			incidentQuery.append("from incidentlog inclog where inclog.INCIDENT_STATUS not in ('"+RESOLVED+"','"+CLOSED+"','"+REASSIGNED+"')");
			incidentQuery.append("and (inclog.application_dtl is null or inclog.application_dtl = '')");

			dbUtil = new DBUtil();
			incidentDetails = new ArrayList<>();

			rss  = dbUtil.executePreparedStatment(incidentQuery.toString());

			while(rss.next()){

				incident = new Incident();
				incident.setNumber(rss.getString("incident_id"));
				incident.setPriority(rss.getString("PRIORITY"));
				incident.setIncident_state(rss.getString("INCIDENT_STATUS"));
				incident.setOpened_at(rss.getString("created_at"));
				incident.setLogged_at(rss.getString("logged_at"));
				incident.setShort_description(rss.getString("short_description"));
				incident.setAssignedGroup(rss.getString("ASSGN_GRP_DTL"));
				incident.setSysId(rss.getString("snow_sys_id"));

				incidentDetails.add(incident);
			}

		}catch(Exception e){

			logger.error("Exception in getUnClassifiedIncidents method of ApplicationClassifierDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(rss);
		}

		return incidentDetails;
	}

	public void updateApplicationInfo(List<Incident> incidentList, String currentTime){

		DBUtil dbUtil = null;
		Statement statement = null;

		StringBuffer updateBuffer = null;
		try{

			dbUtil = new DBUtil();
			statement = dbUtil.getStatement();

			for(Incident incident : incidentList){

				updateBuffer = new StringBuffer();
				updateBuffer.append("update incidentlog set application_dtl = '"+incident.getApplication()+"' , UPDATED_AT = '"+currentTime+"' ");
				updateBuffer.append("where incident_id = '"+incident.getNumber()+"'");

				statement.addBatch(updateBuffer.toString());
			}

			statement.executeBatch();

		}catch(Exception e){

			logger.error("Exception in updateApplicationInfo method of ApplicationClassifierDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(null);
		}
	}

	public void insertPredictionStatus(List<AssigneePredictionResponse> responseList){

		DBUtil dbUtil = null;
		Statement statement = null;

		String insertQry="";

		try{

			dbUtil = new DBUtil();
			statement = dbUtil.getStatement();

			for(AssigneePredictionResponse response : responseList){

				insertQry = "insert into assignee_prediction_status_dtls(incident_id,assgn_grp_dtl,pred_assignee,pred_confidence,priority, "
					    + " created_time,last_updated_time) "
					    +" values('"+response.getIncidentNumber()+"', "
					     + "'"+response.getAssignmentGroup()+"', "
					     + "'"+response.getAssignee()+"', "
					     + "'"+response.getConfidence()+"', "
					     + "'"+response.getPriority()+"', "
					     + "'"+response.getCreatedTime()+"', "
					     + "'"+response.getLastUpdatedTime()+"')";

				statement.addBatch(insertQry);
			}

			statement.executeBatch();

		}catch(Exception e){

			logger.error("Exception in insertPredictionStatus method of ApplicationClassifierDAOImpl : "+ e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}
}
