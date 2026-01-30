package com.myalert.DAOImpl;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;

import com.myalert.model.AutoAssignmentGroupResponse;
import com.myalert.model.Incident;
import com.myalert.utils.DBUtil;
import com.myalert.utils.MyAlertDBConstants;

public class AssignmentGrpAssignmentDAOImpl extends MyAlertDBConstants{

	private final static Logger logger = Logger.getLogger(AssignmentGrpAssignmentDAOImpl.class);

	public List<Incident> getUnAssignedGrpIncidents(){

		List<Incident> incidentDetails = null;

		DBUtil dbUtil = null;
		ResultSet rss = null;

		Incident incident =  null;

		final StringBuffer incidentQuery = new StringBuffer();

		try{

			incidentQuery.append("select incident_id, PRIORITY ,INCIDENT_STATUS,created_at, logged_at, short_description, snow_sys_id ");
			incidentQuery.append("from incidentlog inclog where inclog.INCIDENT_STATUS not in ('"+RESOLVED+"','"+CLOSED+"','"+REASSIGNED+"')");
			incidentQuery.append("and (inclog.ASSGN_GRP_DTL is null or inclog.ASSGN_GRP_DTL = '')");
			incidentQuery.append("and not exists (select 1 from assignment_grp_assignment_status_dtls where incident_id = inclog.incident_id ");
			incidentQuery.append("                and assgnmnt_status != 'Undone')");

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
				incident.setSysId(rss.getString("snow_sys_id"));

				incidentDetails.add(incident);
			}

		}catch(Exception e){

			logger.error("Exception in getUnAssignedGrpIncidents method of AssignmentGrpAssignmentDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(rss);
		}

		return incidentDetails;
	}

	public void updateAssignmentGroup(List<AutoAssignmentGroupResponse> successList){

		DBUtil dbUtil = null;
		Statement statement = null;

		StringBuffer updateBuffer = null;

		try{

			dbUtil = new DBUtil();
			statement = dbUtil.getStatement();

			for(AutoAssignmentGroupResponse response : successList){

				updateBuffer = new StringBuffer();
				updateBuffer.append("update incidentlog set ASSGN_GRP_DTL = '"+response.getAssignmentGroup()+"' , UPDATED_AT = '"+response.getCreatedTime()+"' ");
				updateBuffer.append("where incident_id = '"+response.getIncidentNumber()+"'");

				statement.addBatch(updateBuffer.toString());
			}

			statement.executeBatch();
		}catch(Exception e){

			logger.error("Exception in updateAssignmentGroup method of AssignmentGrpAssignmentDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(null);
		}
	}

	public void insertAssignmentStatus(List<AutoAssignmentGroupResponse> responseList){

		DBUtil dbUtil =  null;
		Statement statement = null;

		String insertQry="";

		try{

			dbUtil = new DBUtil();
			statement= dbUtil.getStatement();

			for(AutoAssignmentGroupResponse response: responseList){

				insertQry = "insert into assignment_grp_assignment_status_dtls(incident_id,pred_assgn_grp_dtl,pred_confidence,priority, "
						    + " assgnmnt_status,created_time,last_updated_time) "
						    +" values('"+response.getIncidentNumber()+"', "
						     + "'"+response.getAssignmentGroup()+"', "
						     + "'"+response.getConfidence()+"', "
						     + "'"+response.getPriority()+"', "
						     + "'"+response.getAssignmentStatus()+"', "
						     + "'"+response.getCreatedTime()+"', "
						     + "'"+response.getLastUpdatedTime()+"')";

				statement.addBatch(insertQry);
			}

			statement.executeBatch();

		}catch(Exception e){

			logger.error("Exception in insertAssignmentStatus method of AssignmentGrpAssignmentDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(null);
		}
	}
}
