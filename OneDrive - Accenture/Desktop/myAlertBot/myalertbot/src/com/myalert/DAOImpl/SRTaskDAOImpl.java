package com.myalert.DAOImpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.base.Strings;
import com.myalert.model.SCTask;
import com.myalert.utils.DBUtil;
import com.myalert.utils.MyAlertDBConstants;
import com.myalert.utils.Utility;

public class SRTaskDAOImpl extends MyAlertDBConstants {
	private final static Logger logger = LoggerFactory.getLogger(SRTaskDAOImpl.class);

	private static final String  SR_INSERT_DATA= "INSERT INTO srtasklog(srtask_id,short_description,request_item,assigned_to,assignment_group,service_offering,due_date,priority,opened_at,updated_at,state,logged_at,updated_by,closed_at) " +
			"VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

	private static final String  SR_REPLACEMENT_ASSIGNMENT_LOG_INSERT= "INSERT INTO sr_assignment_group_replacement_log(srNumber,old_assignment_group,new_assignment_group,created_time) " +
			"VALUES (?,?,?,?)";


	public void insertSRTaskData(List<SCTask> srList) {

		DBUtil dbUtil = new DBUtil();
		Connection connection = dbUtil.getConnection();
		List<SCTask> additionList = new ArrayList<>();
		try {
			try (PreparedStatement statement = connection.prepareStatement(SR_INSERT_DATA)) {
				srList.forEach(task -> {
					String serviceOffering = !Strings.isNullOrEmpty(task.getService_offering())
							? task.getService_offering()
							: "default";

					String logged_at = Utility.getCurrentDatetime();
					try {
						statement.setString(1, task.getNumber());
						statement.setString(2, task.getShortDescription());
						statement.setString(3, task.getParent());
						statement.setString(4, task.getAssignedTo());
						statement.setString(5, task.getAssignmentGroup());
						statement.setString(6, serviceOffering);
						statement.setString(7, task.getDue_date());
						statement.setString(8, task.getPriority());
						statement.setString(9,  task.getOpenedAt());
						statement.setString(10, task.getSysUpdatedOn());
						statement.setString(11, task.getState());
						statement.setString(12, logged_at);
						statement.setString(13, task.getSysUpdatedBy());
						statement.setString(14, task.getClosed_at());
						statement.addBatch();

						if((!task.getState().equalsIgnoreCase(RESOLVED) ||
								!task.getState().equalsIgnoreCase(CLOSED_SKIPPED)
								|| !task.getState().equalsIgnoreCase(CLOSED_COMPLETE)
								|| !task.getState().equalsIgnoreCase(CLOSED_INCOMPLETE))
								&& (task.getAssignedTo()!=null && !task.getAssignedTo().equalsIgnoreCase(""))){

							additionList.add(task);
						}
					} catch (Exception ignored) {
					}
				});
				dbUtil.executeBatch(statement, connection);

				if(additionList.size() > 0){

					AutoAssignmentDAOImpl.updateSRTicketCount(additionList, true);
				}
			}
		} catch (Exception e) {
			logger.error(MessageFormat.format("Exception in inserting service request method of SRTaskDAO : {0}", e));
		} finally {
			dbUtil.closeConnection(null);
		}
	}

	public static List<SCTask> getServiceRequestTaskDetails() {

		List<SCTask> scTaskList = null;

		DBUtil dbUtil = null;
		ResultSet rss = null;

		SCTask task;

		final String incidentQry = "select srtask_id, short_description,request_item,assignment_group,assigned_to ,service_offering,due_date, priority, opened_at ,updated_at,state,logged_at,updated_by "
				+ "from srtasklog";

		try{

			dbUtil = new DBUtil();
			scTaskList = new ArrayList<>();

			rss  = dbUtil.executePreparedStatment(incidentQry);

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
				scTaskList.add(task);
			}

		}catch(Exception e){

			logger.error("Exception in get Service Requests method of SRTaskDAOImpl : "+ e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(rss);
		}

		return scTaskList;
	}

	public void updateServiceRequest(List<SCTask> taskList, List<SCTask> taskDBList, String timeZone){

		DBUtil dbUtil;

		Statement statement;

		SCTask scTask, task;

		int searchIndex;
		List<SCTask> additionList = new ArrayList<>();
				List<SCTask> reductionList = new ArrayList<>();

		try{
			if(taskList.size() > 0){

				dbUtil = new DBUtil();
				statement = dbUtil.getStatement();
				scTask = new SCTask();
				String currentTime = Utility.getCurrentDatetime(timeZone);

				if(statement !=null){

					taskList.forEach(x -> taskDBList.forEach(y-> {
						String updateQuery;
						if (x.getNumber().equalsIgnoreCase(y.getNumber())){
							if (!x.getAssignmentGroup().equalsIgnoreCase(y.getAssignmentGroup()) ||
									!x.getPriority().equalsIgnoreCase(y.getPriority()) ||
									!x.getState().equalsIgnoreCase(y.getState()) ||
									!StringUtils.equalsIgnoreCase(x.getAssignedTo(), y.getAssignedTo())){
								updateQuery = "update srtasklog  SET ";

								if (!x.getAssignmentGroup().equalsIgnoreCase(y.getAssignmentGroup())) {

									updateQuery += "assignment_group='" + x.getAssignmentGroup() + "'," + " logged_at='"+currentTime+"', ";
								}
								if (!Strings.isNullOrEmpty(x.getService_offering())) {
									if(!StringUtils.equalsIgnoreCase(x.getService_offering(), y.getService_offering())) {
										String serviceOffering = !Strings.isNullOrEmpty(x.getService_offering())
												? x.getService_offering() : "default";
										updateQuery += "service_offering='" + serviceOffering + "'," + " logged_at='" + currentTime + "', ";
									}
								}

								if(!y.getPriority().equalsIgnoreCase(x.getPriority())){

									updateQuery+=" priority='"+ x.getPriority()+"'," + " logged_at='"+currentTime+"', ";
								}

								if( !y.getState().equalsIgnoreCase(x.getState())) {

									updateQuery += " state='" + x.getState() + "'," + " previous_state = '" + y.getState() + "', ";
								}

								if(x.getState().equalsIgnoreCase(RESOLVED)){
									reductionList.add(x);
								}

								if(y.getState().equalsIgnoreCase(RESOLVED) &&
										(!x.getState().equalsIgnoreCase(CLOSED_COMPLETE)
												|| !x.getState().equalsIgnoreCase(CLOSED_SKIPPED)
												|| !x.getState().equalsIgnoreCase(CLOSED_INCOMPLETE))){

									additionList.add(x);
								}

								if(!StringUtils.equalsIgnoreCase(y.getAssignedTo(), x.getAssignedTo())) {

									if(x.getAssignedTo()!=null && !x.getAssignedTo().equalsIgnoreCase("")){

										additionList.add(x);
									}
									if(y.getAssignedTo() !=null && !y.getAssignedTo().equalsIgnoreCase("")){

										reductionList.add(y);
									}

									updateQuery += " assigned_to='" + x.getAssignedTo() + "',";
									if (y.getAssignedTo() == null || x.getAssignedTo().isEmpty()
											|| y.getAssignedTo().equalsIgnoreCase(" ")) {
										updateQuery += " responded_at='" + currentTime + "', ";
									}
								}

								updateQuery += " updated_at='" + x.getSysUpdatedOn() + "'";
								if (x.getSysUpdatedBy()!=null) {
									updateQuery += ","+" updated_by='" + x.getSysUpdatedBy() + "'";
								}
								if (x.getClosed_at()!=null) {
									updateQuery += ","+" closed_at='" + x.getClosed_at() + "'";
								}
								updateQuery += " where srtask_id ='" + x.getNumber() + "'";

								try {
									statement.addBatch(updateQuery);
								} catch (SQLException throwables) {
									throwables.printStackTrace();
								}
							}
						}
					}));

					statement.executeBatch();

					if(additionList.size() > 0){

						AutoAssignmentDAOImpl.updateSRTicketCount(additionList, true);
					}

					if(reductionList.size() > 0){

						AutoAssignmentDAOImpl.updateSRTicketCount(reductionList, false);
					}

				}
			}

		}catch(Exception e){

			logger.error("Exception in updateIncidentData method of IncidentDAOImpl : "+ e);
		}

	}



	public static List<SCTask> getServiceRequestTasks(String srRequests) {

		List<SCTask> scTaskList = null;

		DBUtil dbUtil = null;
		ResultSet rss = null;

		SCTask task;

		final String incidentQry = "select srtask_id, short_description,request_item,assigned_to ,assignment_group,service_offering,due_date, priority, opened_at ,updated_at,state,logged_at,updated_by "
				+ "from srtasklog where srtask_id in ("+srRequests+")";

		try{

			dbUtil = new DBUtil();
			scTaskList = new ArrayList<>();

			rss  = dbUtil.executePreparedStatment(incidentQry);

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
				scTaskList.add(task);
			}

		}catch(Exception e){

			logger.error("Exception in getIncidentDetails method of IncidentDAOImpl : "+ e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(rss);
		}

		return scTaskList;
	}

	public static List<SCTask> getOpenServiceRequests(){

		DBUtil dbUtil = null;
		ResultSet rss = null;
		SCTask task;

		List<SCTask> scTaskList = new ArrayList<>();
		StringBuilder buffer = new StringBuilder();
		try{

			dbUtil = new DBUtil();

			buffer.append("select * from srtasklog where state not in ('"+CLOSED_COMPLETE+"','"+CLOSED_INCOMPLETE+"','"+CLOSED_SKIPPED+"','"+REASSIGNED+"')");

			rss = dbUtil.executePreparedStatment(buffer.toString());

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
				scTaskList.add(task);
			}

		}catch(Exception e){

			logger.error("Exception in getOpenServiceRequests mehtod of SRTaskBiZManager : "+ e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(rss);
		}

		return scTaskList;
	}

	public static void updateSRReAssignmentList(String sr){

		final StringBuilder builder = new StringBuilder("update srtasklog set state = '"+REASSIGNED+"' where srtask_id in ( "+sr+")");

		DBUtil dbUtil = null;
		try{

			dbUtil = new DBUtil();
			dbUtil.executeUpdate(builder.toString());
		}catch(Exception e){

			logger.error("Exception in updateReAssignmentList method of SRTaskDAO : "+ e);
		}finally{

			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}

	public  void insertSRGroupReplacementLog(String srNumber,String oldAssignmentGroup,String newAssignmentGroup) {

		DBUtil dbUtil = new DBUtil();
		Connection connection = dbUtil.getConnection();
		String currentTime = Utility.getCurrentDatetime("CET");

		try {
			try (PreparedStatement statement = connection.prepareStatement(SR_REPLACEMENT_ASSIGNMENT_LOG_INSERT)) {
				try {
					statement.setString(1, srNumber);
					statement.setString(2, oldAssignmentGroup);
					statement.setString(3, newAssignmentGroup);
					statement.setString(4, currentTime);
					statement.addBatch();
				} catch (Exception ignored) {
				}
				statement.executeBatch();
			}
		} catch (Exception e) {
			logger.error(MessageFormat.format("Exception in inserting insertSRGroupReplacementLog request method of Incident DAO : {0}", e));
		} finally {
			dbUtil.closeConnection(null);
		}
	}
}
