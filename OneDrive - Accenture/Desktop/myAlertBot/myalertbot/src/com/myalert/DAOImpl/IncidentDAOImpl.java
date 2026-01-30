package com.myalert.DAOImpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Component;

import com.google.common.base.Strings;
import com.myalert.model.AssignDtlsBean;
import com.myalert.model.Incident;
import com.myalert.model.Incidents;
import com.myalert.model.TaskSLA;
import com.myalert.utils.DBUtil;
import com.myalert.utils.MyAlertDBConstants;
import com.myalert.utils.Utility;

@Component
public class IncidentDAOImpl extends MyAlertDBConstants {

	private final static Logger logger = Logger.getLogger(IncidentDAOImpl.class);

	private final static String NEW = "New", REASSIGNED = "ReAssigned", RESOLVED = "Resolved", CLOSED = "Closed",
			CANCELLED = "Cancelled", ONHOLD = "On Hold", COMPLETED_CLOSED = "Closed Complete";

	private static final String TASK_SLA_INSERT_DATA = "INSERT INTO resolution_sla(incident_id,business_time_left,business_percentage,business_duration,planned_end_time,sla,state,start_time,schedule,has_breached,logged_at,updated_at) "
			+ "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";

	private static final String GOOGLE_CHAT_INCIDENT_NOTIFICATION_INSERT_DATA = "INSERT INTO google_chat_incident_notification_log(number,assignment_group,priority,userId,incident_logged_time,created_time) "
			+ "VALUES (?,?,?,?,?,?)";

	private static final String REPLACEMENT_ASSIGNMENT_LOG_INSERT = "INSERT INTO assignment_group_replacement_log(incidentNumber,old_assignment_group,new_assignment_group,created_time) "
			+ "VALUES (?,?,?,?)";

	public void updateIncidentData(List<Incident> incidentList, List<Incident> incidentDBList, String timeZone) {

		DBUtil dbUtil;

		Statement statement;

		Incident incidentBean, incident;

		String updateQuery, currentTime;

		int searchIndex;

		List<Incident> additionList, reductionList;

		AutoAssignmentDAOImpl autoAssignmentDAOImpl = null;

		try {
			autoAssignmentDAOImpl = new AutoAssignmentDAOImpl();
			additionList = new ArrayList<>();
			reductionList = new ArrayList<>();

			if (incidentList.size() > 0) {

				dbUtil = new DBUtil();
				statement = dbUtil.getStatement();
				incidentBean = new Incident();
				currentTime = Utility.getCurrentDatetime(timeZone);

				if (statement != null) {

					for (Incident incidentObj : incidentList) {

						incidentBean.setNumber(incidentObj.getNumber());
						searchIndex = Collections.binarySearch(incidentDBList, incidentBean);

						incident = incidentDBList.get(searchIndex);

						if (!incident.getAssignedGroup().equalsIgnoreCase(incidentObj.getAssignedGroup())
								|| !incident.getPriority().equalsIgnoreCase(incidentObj.getPriority())
								|| !incident.getIncident_state().equalsIgnoreCase(incidentObj.getIncident_state())
								|| !StringUtils.equalsIgnoreCase(incident.getAssigned_to(),
										incidentObj.getAssigned_to())
								|| !StringUtils.equalsIgnoreCase(incident.getUpdatedBy(), incidentObj.getUpdatedBy())
								|| !incident.getCommentCount().equalsIgnoreCase(incidentObj.getCommentCount())
								|| !incident.getmaxUpdatedDate().equalsIgnoreCase(incidentObj.getmaxUpdatedDate())
								|| !incident.getCommentAuthor().equalsIgnoreCase(incidentObj.getCommentAuthor())
					            || !StringUtils.equalsIgnoreCase(incident.getMajorIncidentState(),
										incidentObj.getMajorIncidentState())
					            || !StringUtils.equalsIgnoreCase(incident.getIsCommentUpdate(),
										incidentObj.getIsCommentUpdate())) {

							updateQuery = "update incidentlog  SET ";

							if (!incident.getAssignedGroup().equalsIgnoreCase(incidentObj.getAssignedGroup())) {

								updateQuery += "ASSGN_GRP_DTL='" + incidentObj.getAssignedGroup() + "',"
										+ " comm_processed = 'N', logged_at='" + currentTime + "', ";
							}

							if (!Strings.isNullOrEmpty(incidentObj.getApplication())) {
								if (!StringUtils.equalsIgnoreCase(incident.getApplication(),
										incidentObj.getApplication())) {
									String serviceOffering = !Strings.isNullOrEmpty(incidentObj.getApplication())
											? incidentObj.getApplication()
											: "default";
									updateQuery += "application_dtl='" + serviceOffering + "',"
											+ " comm_processed = 'N', logged_at='" + currentTime + "', ";
								}
							}

							if (!incident.getPriority().equalsIgnoreCase(incidentObj.getPriority())) {

								updateQuery += " PRIORITY='" + incidentObj.getPriority() + "',"
										+ " comm_processed = 'N', logged_at='" + currentTime + "', ";
							}

							if (!incident.getCommentCount().equalsIgnoreCase(incidentObj.getCommentCount())) {

								updateQuery += " comment_count='" + incidentObj.getCommentCount() + "',";
							}

							if (!incident.getmaxUpdatedDate().equalsIgnoreCase(incidentObj.getmaxUpdatedDate())) {

								updateQuery += " comment_updated_on='" + incidentObj.getmaxUpdatedDate() + "',";
							}

							if (!incident.getCommentAuthor().equalsIgnoreCase(incidentObj.getCommentAuthor())) {

								updateQuery += " comment_author='" + incidentObj.getCommentAuthor() + "',";
							}

							if (!incident.getIncident_state().equalsIgnoreCase(incidentObj.getIncident_state())) {

								updateQuery += " INCIDENT_STATUS='" + incidentObj.getIncident_state() + "',"
										+ " old_incident_status = '" + incident.getIncident_state() + "', ";

								if (incident.getIncident_state().equalsIgnoreCase(REASSIGNED)
										|| (incident.getIncident_state().equalsIgnoreCase(RESOLVED)
												&& !incidentObj.getIncident_state().equalsIgnoreCase(CLOSED))) {

									updateQuery += " logged_at='" + currentTime + "', " + " comm_processed = 'N', ";
									if (incidentObj.getAssigned_to() == null || incidentObj.getAssigned_to().isEmpty()
											|| incidentObj.getAssigned_to().equalsIgnoreCase(" ")) {
										updateQuery += " responded_at=" + null + ", ";
									}
								}

								if (incidentObj.getIncident_state().equalsIgnoreCase(RESOLVED)) {

									reductionList.add(incidentObj);
								}

								if (incident.getIncident_state().equalsIgnoreCase(RESOLVED)
										&& !incidentObj.getIncident_state().equalsIgnoreCase(CLOSED)) {

									additionList.add(incidentObj);
								}
							}

							if (!StringUtils.equalsIgnoreCase(incident.getAssigned_to(),
									incidentObj.getAssigned_to())) {

								updateQuery += " assigned_to='" + incidentObj.getAssigned_to() + "',";
								if (incident.getAssigned_to() == null || incident.getAssigned_to().isEmpty()
										|| incident.getAssigned_to().equalsIgnoreCase(" ")) {
									updateQuery += " responded_at='" + currentTime + "', ";
								}

								if (incidentObj.getAssigned_to() != null
										&& !incidentObj.getAssigned_to().equalsIgnoreCase("")) {

									additionList.add(incidentObj);
								}
								if (incident.getAssigned_to() != null
										&& !incident.getAssigned_to().equalsIgnoreCase("")) {

									reductionList.add(incident);
								}
							}

							updateQuery += " UPDATED_AT='" + incidentObj.getUpdated_on() + "'";
							if (incidentObj.getUpdatedBy() != null) {
								updateQuery += "," + " previous_updated_at='" + incident.getUpdated_on() + "'";
								updateQuery += "," + " updated_by='" + incidentObj.getUpdatedBy() + "'";
							}

							if (!Strings.isNullOrEmpty(incidentObj.getMajorIncidentState())
									&& !StringUtils.equalsIgnoreCase(incident.getMajorIncidentState(),
											incidentObj.getMajorIncidentState())) {

								updateQuery += "," + " major_incident_state='" + incidentObj.getMajorIncidentState()
										+ "'";

							}

							if (!Strings.isNullOrEmpty(incidentObj.getResolvedAt()) && !StringUtils
									.equalsIgnoreCase(incident.getResolvedAt(), incidentObj.getResolvedAt())) {

								updateQuery += "," + " resolved_at='" + incidentObj.getResolvedAt() + "'";

							}

							if (!Strings.isNullOrEmpty(incidentObj.getClosedAt()) && !StringUtils
									.equalsIgnoreCase(incident.getClosedAt(), incidentObj.getClosedAt())) {

								updateQuery += "," + " closed_at='" + incidentObj.getClosedAt() + "'";

							}

							if(!StringUtils.equalsIgnoreCase(incident.getIsCommentUpdate(),
									incidentObj.getIsCommentUpdate())) {
								updateQuery += "," + " comments_flag='" + incidentObj.getIsCommentUpdate()+ "'";
							}

							updateQuery += " where incident_id ='" + incident.getNumber() + "'";

							statement.addBatch(updateQuery);

						}
					}

					statement.executeBatch();
					if (additionList.size() > 0) {

						autoAssignmentDAOImpl.updateShiftTicketCount(additionList, true);
					}

					if (reductionList.size() > 0) {

						autoAssignmentDAOImpl.updateShiftTicketCount(reductionList, false);
					}
				}
			}

		} catch (Exception e) {

			logger.error("Exception in updateIncidentData method of IncidentDAOImpl : " + e);
		}

	}

	public void insertIncidentData(List<Incident> incidentList) {

		DBUtil dbUtil = null;

		Statement statement;

		String insertqry;

		AutoAssignmentDAOImpl autoAssignmentDAOImpl;

		List<Incident> additionList;

		try {

			if (incidentList.size() > 0) {

				autoAssignmentDAOImpl = new AutoAssignmentDAOImpl();
				additionList = new ArrayList<>();

				dbUtil = new DBUtil();
				statement = dbUtil.getStatement();

				if (statement != null) {

					for (Incident incident : incidentList) {

						String serviceOffering = !Strings.isNullOrEmpty(incident.getApplication())
								? incident.getApplication()
								: "default";
						String responded_at = !Strings.isNullOrEmpty(incident.getRespondedAt())
								? incident.getRespondedAt()
								: null;
						String majorIncidentState = !Strings.isNullOrEmpty(incident.getMajorIncidentState())
								? incident.getMajorIncidentState()
								: "";
						String resolvedAt = !Strings.isNullOrEmpty(incident.getResolvedAt()) ? incident.getResolvedAt()
								: "";
						String closedAt = !Strings.isNullOrEmpty(incident.getClosedAt()) ? incident.getClosedAt() : "";

						if (!Strings.isNullOrEmpty(responded_at)) {

							insertqry = "INSERT INTO incidentlog(INCIDENT_ID,short_description,ASSGN_GRP_DTL,application_dtl,assigned_to,PRIORITY,created_at,updated_at,INCIDENT_STATUS,"
									+ "source,file_name,logged_at,responded_at,major_incident_state,resolved_at,closed_at,comment_count,comment_updated_on,comment_author,comments_flag,comm_processed) VALUES('"
									+ incident.getNumber() + "','" + incident.getShort_description() + "','"
									+ incident.getAssignedGroup() + "','" + serviceOffering + "','"
									//Below Passing Empty For Assigned to Swap
									+ incident.getAssigned_to() + "','" + incident.getPriority() + "','"
									+ incident.getOpened_at() + "','" + incident.getUpdated_on() + "','"
									+ incident.getIncident_state() + "','" + "JIRA" + "','" + "','"
									+ incident.getLogged_at() + "','" + responded_at + "','" + majorIncidentState
									+ "','" + resolvedAt + "','" + closedAt + "','" + incident.getCommentCount() + "','"
									+ incident.getmaxUpdatedDate() + "','" + incident.getCommentAuthor() + "','" + incident.getIsCommentUpdate() + "','"
									+ "N')";

						} else {
							insertqry = "INSERT INTO incidentlog(INCIDENT_ID,short_description,ASSGN_GRP_DTL,application_dtl,assigned_to,PRIORITY,created_at,updated_at,INCIDENT_STATUS,"
									+ "source,file_name,logged_at,major_incident_state,resolved_at,closed_at,comment_count,comment_updated_on,comment_author,comments_flag,comm_processed) VALUES('"
									+ incident.getNumber() + "','" + incident.getShort_description() + "','"
									+ incident.getAssignedGroup() + "','" + serviceOffering + "','"
									//Below Passing Empty For Assigned to Swap
									+ "" + "','" + incident.getPriority() + "','"
									+ incident.getOpened_at() + "','" + incident.getUpdated_on() + "','"
									+ incident.getIncident_state() + "','" + "JIRA" + "','" + "','"
									+ incident.getLogged_at() + "','" + majorIncidentState + "','" + resolvedAt + "','"
									+ closedAt + "','" + incident.getCommentCount() + "','"
									+ incident.getmaxUpdatedDate() + "','" + incident.getCommentAuthor() + "','" + incident.getIsCommentUpdate() + "','"
									+ "N')";

						}
						/*

						 if (!Strings.isNullOrEmpty(responded_at)) {

							insertqry = "INSERT INTO incidentlog(INCIDENT_ID,short_description,ASSGN_GRP_DTL,application_dtl,assigned_to,PRIORITY,created_at,updated_at,INCIDENT_STATUS,"
									+ "source,file_name,logged_at,responded_at,major_incident_state,resolved_at,closed_at,comment_count,comment_updated_on,comment_author,comments_flag,comm_processed) VALUES('"
									+ incident.getNumber() + "','" + incident.getShort_description() + "','"
									+ incident.getAssignedGroup() + "','" + serviceOffering + "','"
									//Below Passing Empty For Assigned to Swap
									+ "" + "','" + "1" + "','"
									+ incident.getOpened_at() + "','" + incident.getUpdated_on() + "','"
									+ "In Progress" + "','" + "JIRA" + "','" + "','"
									+ incident.getLogged_at() + "','" + responded_at + "','" + majorIncidentState
									+ "','" + resolvedAt + "','" + closedAt + "','" + incident.getCommentCount() + "','"
									+ incident.getmaxUpdatedDate() + "','" + incident.getCommentAuthor() + "','N','"
									+ "N')";

						} else {
							insertqry = "INSERT INTO incidentlog(INCIDENT_ID,short_description,ASSGN_GRP_DTL,application_dtl,assigned_to,PRIORITY,created_at,updated_at,INCIDENT_STATUS,"
									+ "source,file_name,logged_at,major_incident_state,resolved_at,closed_at,comment_count,comment_updated_on,comment_author,comments_flag,comm_processed) VALUES('"
									+ incident.getNumber() + "','" + incident.getShort_description() + "','"
									+ incident.getAssignedGroup() + "','" + serviceOffering + "','"
									//Below Passing Empty For Assigned to Swap
									+ "" + "','" + "1" + "','"
									+ incident.getOpened_at() + "','" + incident.getUpdated_on() + "','"
									+ "In Progress" + "','" + "JIRA" + "','" + "','"
									+ incident.getLogged_at() + "','" + majorIncidentState + "','" + resolvedAt + "','"
									+ closedAt + "','" + incident.getCommentCount() + "','"
									+ incident.getmaxUpdatedDate() + "','" + incident.getCommentAuthor() + "','N','"
									+ "N')";

						}


						 */

						System.out.println(insertqry.toString());
						statement.addBatch(insertqry);

						if ((!incident.getIncident_state().equalsIgnoreCase(RESOLVED)
								|| !incident.getIncident_state().equalsIgnoreCase(CLOSED))
								&& (incident.getAssigned_to() != null
										&& !incident.getAssigned_to().equalsIgnoreCase(""))) {

							additionList.add(incident);
						}

					}

					statement.executeBatch();

					if (additionList.size() > 0) {

						autoAssignmentDAOImpl.updateShiftTicketCount(additionList, true);
					}
				}
			}

		} catch (Exception e) {

			logger.error("Exception in insertIncidentData  : " + e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}

	public List<Incident> getIncidentDetails(String incidents) {

		List<Incident> incidentDetails = null;

		DBUtil dbUtil = null;
		ResultSet rss = null;

		Incident incident;

		final String incidentQry = "select incident_id, ASSGN_GRP_DTL,application_dtl,PRIORITY ,INCIDENT_STATUS,created_at, logged_at, "
				+ "assigned_to ,updated_at,comment_count,comment_updated_on,comment_author, comments_flag "
				+ "from incidentlog where incident_id in (" + incidents + ")";

		try {

			dbUtil = new DBUtil();
			incidentDetails = new ArrayList<>();

			rss = dbUtil.executePreparedStatment(incidentQry);

			while (rss.next()) {

				incident = new Incident();
				incident.setNumber(rss.getString("incident_id"));
				incident.setAssignedGroup(rss.getString("ASSGN_GRP_DTL"));
				incident.setPriority(rss.getString("PRIORITY"));
				incident.setIncident_state(rss.getString("INCIDENT_STATUS"));
				incident.setOpened_at(rss.getString("created_at"));
				incident.setLogged_at(rss.getString("logged_at"));
				incident.setAssigned_to(rss.getString("assigned_to"));
				incident.setApplication(rss.getString("application_dtl"));
				incident.setUpdated_on(rss.getString("updated_at"));
				incident.setCommentCount(rss.getString("comment_count"));
				incident.setmaxUpdatedDate(rss.getString("comment_updated_on"));
				incident.setCommentAuthor(rss.getString("comment_author"));
				incident.setIsCommentUpdate(rss.getString("comments_flag"));

				incidentDetails.add(incident);
			}

		} catch (Exception e) {

			logger.error("Exception in getIncidentDetails method of IncidentDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(rss);
		}

		return incidentDetails;
	}

	public List<Incident> getUnAssignedIncidents() {

		List<Incident> incidentDetails = null;

		DBUtil dbUtil = null;
		ResultSet rss = null;

		Incident incident = null;

		final StringBuffer incidentQuery = new StringBuffer();

		try {

			incidentQuery.append(
					"select incident_id, ASSGN_GRP_DTL,application_dtl, PRIORITY ,INCIDENT_STATUS,created_at, logged_at ");
			incidentQuery.append("from incidentlog where INCIDENT_STATUS not in ('" + RESOLVED + "','" + CLOSED + "','"
					+ REASSIGNED + "','" + CANCELLED + "','" + ONHOLD + "')");
			incidentQuery.append("and (assigned_to is null or assigned_to = '')");

			dbUtil = new DBUtil();
			incidentDetails = new ArrayList<>();

			rss = dbUtil.executePreparedStatment(incidentQuery.toString());

			while (rss.next()) {

				incident = new Incident();
				incident.setNumber(rss.getString("incident_id"));
				incident.setAssignedGroup(rss.getString("ASSGN_GRP_DTL"));
				incident.setPriority(rss.getString("PRIORITY"));
				incident.setIncident_state(rss.getString("INCIDENT_STATUS"));
				incident.setOpened_at(rss.getString("created_at"));
				incident.setLogged_at(rss.getString("logged_at"));
				incident.setApplication(rss.getString("application_dtl"));

				incidentDetails.add(incident);
			}

		} catch (Exception e) {

			logger.error("Exception in getIncidentDetails method of IncidentDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(rss);
		}

		return incidentDetails;
	}

	public void updateIncidentStatus(String incidents, String timeZone) {

		DBUtil dbUtil = null;

		final StringBuffer updateBuffer = new StringBuffer();

		String currentTime = "";

		try {

			dbUtil = new DBUtil();

			currentTime = Utility.getCurrentDatetime(timeZone);

			updateBuffer.append(
					"update incidentlog set INCIDENT_STATUS = 'In Progress' , UPDATED_AT = '" + currentTime + "' ");
			updateBuffer.append("where incident_id in (" + incidents + ")");

			dbUtil.executeUpdate(updateBuffer.toString());

		} catch (Exception e) {

			logger.error("Exception in updateIncidentStatus method of IncidentDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(null);
		}
	}

	public void updateCommProcessedStatus(String incidents) {

		DBUtil dbUtil = null;
		final String updateQuery = "update incidentlog set comm_processed = 'Y' where incident_id in (" + incidents
				+ ")";

		try {

			dbUtil = new DBUtil();
			dbUtil.executeUpdate(updateQuery);

		} catch (Exception e) {

			logger.error("Exception in updateCommProcessedStatus method of IncidentDAOImpl : " + e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}

	public void updateMultipleStatus(String incidents, String userName) {

		DBUtil dbUtil = null;
		final String updateQuery = "update incidentlog set comm_processed = 'Y',assigned_to='" + userName
				+ "' where incident_id in (" + incidents + ")";

		try {

			dbUtil = new DBUtil();
			dbUtil.executeUpdate(updateQuery);

		} catch (Exception e) {

			logger.error("Exception in updateMultipleStatus method of IncidentDAOImpl : " + e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}

	public List<AssignDtlsBean> getAssigneeIncidentDetails() {
		StringBuffer sb = new StringBuffer();
		StringBuffer sbb = new StringBuffer();
		DBUtil dbUtil = null;
		ResultSet rs;
		ResultSet resultSet;
		AssignDtlsBean incidentBean = null;
		AssignDtlsBean bean;
		List<AssignDtlsBean> incidentAssigneeLst = new ArrayList<>();
		List<AssignDtlsBean> assignDtlsBeanList = new ArrayList<>();
		try {
			sb.append(
					"SELECT ASSGN_GRP_DTL,assigned_to,SUM(case when (PRIORITY='1' or PRIORITY='2')  THEN 1 ELSE 0 END) as critical_count,");
			sb.append(" SUM(case when (PRIORITY!='1' and PRIORITY!='2') THEN 1 ELSE 0 END) as tkt_count ");
			sb.append(" FROM myalertbot.incidentlog where INCIDENT_STATUS NOT IN('" + RESOLVED + "','" + CLOSED + "','"
					+ REASSIGNED + "') ");
			sb.append(" and assigned_to is not null and assigned_to !='' ");
			sb.append(" group by ASSGN_GRP_DTL,assigned_to ");

			dbUtil = new DBUtil();
			rs = dbUtil.executePreparedStatment(sb.toString());
			while (rs.next()) {

				incidentBean = new AssignDtlsBean();
				incidentBean.setAssignmentGroup(rs.getString("ASSGN_GRP_DTL"));
				incidentBean.setAssignee(rs.getString("assigned_to"));
				incidentBean.setCriticalCount(rs.getString("critical_count"));
				incidentBean.setNormalTicketCount(rs.getString("tkt_count"));

				incidentAssigneeLst.add(incidentBean);
			}

			sbb.append("SELECT assignment_group ,assigned_to,count(assigned_to) as service_request_count");
			sbb.append(" FROM myalertbot.srtasklog where state NOT IN('" + CLOSED_COMPLETE + "','" + CLOSED_INCOMPLETE
					+ "','" + CLOSED_SKIPPED + "','" + REASSIGNED + "') ");
			sbb.append(" and assigned_to is not null and assigned_to !='' ");
			sbb.append(" group by assignment_group,assigned_to ");

			dbUtil = new DBUtil();
			resultSet = dbUtil.executePreparedStatment(sbb.toString());

			while (resultSet.next()) {
				bean = new AssignDtlsBean();
				bean.setAssignmentGroup(resultSet.getString("assignment_group"));
				bean.setAssignee(resultSet.getString("assigned_to"));
				bean.setService_request_count(resultSet.getString("service_request_count"));
				assignDtlsBeanList.add(bean);
			}

			if (incidentAssigneeLst.size() > 0 && assignDtlsBeanList.size() > 0) {
				incidentAssigneeLst.forEach(x -> assignDtlsBeanList.forEach(y -> {
					if (x.getAssignmentGroup().equalsIgnoreCase(y.getAssignmentGroup())
							&& x.getAssignee().equalsIgnoreCase(y.getAssignee())) {
						x.setService_request_count(y.getService_request_count());
					}
				}));
			}

		} catch (Exception e) {

			logger.error("Exception in getAssigneeIncidentDetails method of IncidentDAOImpl : " + e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
		return incidentAssigneeLst;

	}

	public List<Incident> getInProgressIncidents() {

		List<Incident> incidentDetails = null;

		DBUtil dbUtil = null;
		ResultSet resultSet = null;

		Incident incident;

		final StringBuilder incidentQuery = new StringBuilder();

		try {

			incidentQuery.append(
					"select incident_id, ASSGN_GRP_DTL,application_dtl,assigned_to, PRIORITY ,INCIDENT_STATUS,created_at, logged_at,previous_updated_at ");
			incidentQuery.append("from incidentlog where INCIDENT_STATUS not in ('" + RESOLVED + "','" + CLOSED + "','"
					+ REASSIGNED + "','" + CANCELLED + "')");
			incidentQuery.append(" and PRIORITY not in (1,2) ");

			dbUtil = new DBUtil();
			incidentDetails = new ArrayList<>();

			resultSet = dbUtil.executePreparedStatment(incidentQuery.toString());

			while (resultSet.next()) {

				incident = new Incident();
				incident.setNumber(resultSet.getString("incident_id"));
				incident.setAssignedGroup(resultSet.getString("ASSGN_GRP_DTL"));
				incident.setAssigned_to(resultSet.getString("assigned_to"));
				incident.setPriority(resultSet.getString("PRIORITY"));
				incident.setIncident_state(resultSet.getString("INCIDENT_STATUS"));
				incident.setOpened_at(resultSet.getString("created_at"));
				incident.setLogged_at(resultSet.getString("logged_at"));
				incident.setApplication(resultSet.getString("application_dtl"));
				incident.setPreviousUpdatedAt(resultSet.getString("previous_updated_at"));
				incidentDetails.add(incident);
			}

		} catch (Exception e) {

			logger.error("Exception in getIncidentDetails method of IncidentDAOImpl : " + e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(resultSet);
		}

		return incidentDetails;
	}

	public List<Incident> getAllIncidentsByRule(int ruleNumber) {

		List<Incident> incidentDetails = null;

		DBUtil dbUtil = null;
		ResultSet resultSet = null;

		Incident incident;

		final StringBuilder incidentQuery = new StringBuilder();

		try {

			incidentQuery.append(
					"select incident_id, ASSGN_GRP_DTL,application_dtl, PRIORITY ,INCIDENT_STATUS,created_at, logged_at ");
			incidentQuery
					.append("from incidentlog where INCIDENT_STATUS not in ('" + RESOLVED + "','" + CLOSED + "','"
							+ REASSIGNED + "','" + CANCELLED + "','" + ONHOLD + "') and rule_number='")
					.append(ruleNumber).append("'");

			dbUtil = new DBUtil();
			incidentDetails = new ArrayList<>();

			resultSet = dbUtil.executePreparedStatment(incidentQuery.toString());

			while (resultSet.next()) {

				incident = new Incident();
				incident.setNumber(resultSet.getString("incident_id"));
				incident.setAssignedGroup(resultSet.getString("ASSGN_GRP_DTL"));
				incident.setPriority(resultSet.getString("PRIORITY"));
				incident.setIncident_state(resultSet.getString("INCIDENT_STATUS"));
				incident.setOpened_at(resultSet.getString("created_at"));
				incident.setLogged_at(resultSet.getString("logged_at"));
				incident.setApplication(resultSet.getString("application_dtl"));
				incident.setPreviousUpdatedAt(resultSet.getString("previous_updated_at"));
				incident.setUpdatedBy(resultSet.getString("updated_by"));
				incident.setRuleName(resultSet.getString("rule_name"));
				incident.setRuleTriggered(resultSet.getString("rule_triggered"));

				incidentDetails.add(incident);
			}

		} catch (Exception e) {

			logger.error("Exception in getIncidentDetails method of IncidentDAOImpl : " + e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(resultSet);
		}

		return incidentDetails;
	}

	public static String getInprogressIncidents() {

		List<String> incidentDetails;

		DBUtil dbUtil = null;
		ResultSet rss = null;

		final String incidentQry = "select incident_id from incidentlog where incident_status='In progress'";

		try {

			dbUtil = new DBUtil();
			incidentDetails = new ArrayList<>();

			rss = dbUtil.executePreparedStatment(incidentQry);

			while (rss.next()) {
				incidentDetails.add(rss.getString("incident_id"));
			}

			return String.join(",", incidentDetails);

		} catch (Exception e) {

			logger.error("Exception in getInprogressIncidents method of IncidentDAOImpl : " + e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(rss);
		}

		return null;
	}

	public static List<TaskSLA> getResolutionSLAIncidents(String incidentId) {

		DBUtil dbUtil = null;
		ResultSet rss = null;

		final String incidentQry = "select incident_id,business_time_left,business_percentage,business_duration,planned_end_time,sla,state,start_time,schedule,has_breached "
				+ "from resolution_sla where incident_id in (" + incidentId + ")";

		return getTaskSLAS(dbUtil, rss, incidentQry);
	}

	public static List<TaskSLA> getAllResolutionSLAIncidents() {

		DBUtil dbUtil = null;
		ResultSet rss = null;

		final String incidentQry = "select incident_id,business_time_left,business_percentage,business_duration,planned_end_time,sla,state,start_time,schedule,has_breached "
				+ "from resolution_sla";

		return getTaskSLAS(dbUtil, rss, incidentQry);
	}

	private static List<TaskSLA> getTaskSLAS(DBUtil dbUtil, ResultSet rss, String incidentQry) {
		List<TaskSLA> taskSLAList;
		try {

			dbUtil = new DBUtil();
			taskSLAList = new ArrayList<>();

			rss = dbUtil.executePreparedStatment(incidentQry);

			while (rss.next()) {
				taskSLAList.add(TaskSLA.builder().taskNumber(rss.getString("incident_id")).state(rss.getString("state"))
						.startTime(rss.getString("start_time")).sla(rss.getString("sla"))
						.schedule(rss.getString("schedule")).plannedSLAEndTime(rss.getString("planned_end_time"))
						.businessTimeLeft(rss.getString("business_time_left"))
						.businessPercentage(rss.getString("business_percentage"))
						.businessDuration(rss.getString("business_duration")).breached(rss.getString("has_breached"))
						.build());

			}

			return taskSLAList;

		} catch (Exception e) {

			logger.error("Exception in getInprogressIncidents method of IncidentDAOImpl : " + e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(rss);
		}

		return null;
	}

	public static void insertResolutionSLA(List<TaskSLA> taskSLAList) {

		DBUtil dbUtil = new DBUtil();
		Connection connection = dbUtil.getConnection();
		List<TaskSLA> newTaskList = taskSLAList.stream().filter(x -> !x.getState().equals("Cancelled"))
				.collect(Collectors.toList());
		String currentTime = Utility.getCurrentDatetime("CET");

		try {
			try (PreparedStatement statement = connection.prepareStatement(TASK_SLA_INSERT_DATA)) {
				newTaskList.forEach(task -> {
					try {
						statement.setString(1, task.getTaskNumber());
						statement.setString(2, task.getBusinessTimeLeft());
						statement.setString(3, task.getBusinessPercentage());
						statement.setString(4, task.getBusinessDuration());
						statement.setString(5, task.getPlannedSLAEndTime());
						statement.setString(6, task.getSla());
						statement.setString(7, task.getState());
						statement.setString(8, task.getStartTime());
						statement.setString(9, task.getSchedule());
						statement.setString(10, task.getBreached());
						statement.setString(11, currentTime);
						statement.setString(12, currentTime);
						statement.addBatch();
					} catch (Exception ignored) {
					}
				});
				statement.executeBatch();
			}
		} catch (Exception e) {
			logger.error(MessageFormat
					.format("Exception in inserting Resolution SLA request method of Incident DAO : {0}", e));
		} finally {
			dbUtil.closeConnection(null);
		}
	}

	public static void updateResolutionSLA(List<TaskSLA> taskList, List<TaskSLA> taskDBList) {

		DBUtil dbUtil;

		Statement statement;

		taskList.removeIf(x -> x.getState().equalsIgnoreCase("Cancelled"));

		try {
			if (taskList.size() > 0) {

				dbUtil = new DBUtil();
				statement = dbUtil.getStatement();

				if (statement != null) {

					taskList.forEach(x -> taskDBList.forEach(y -> {
						String updateQuery;
						if (x.getTaskNumber().equalsIgnoreCase(y.getTaskNumber())) {
							if (!x.getState().equalsIgnoreCase(y.getState())
									|| !StringUtils.equalsIgnoreCase(x.getBusinessPercentage(),
											y.getBusinessPercentage())
									|| !StringUtils.equalsIgnoreCase(x.getPlannedSLAEndTime(), y.getPlannedSLAEndTime())
									|| !StringUtils.equalsIgnoreCase(x.getBusinessDuration(), y.getBusinessDuration())
									|| !StringUtils.equalsIgnoreCase(x.getBreached(), y.getBreached()) || !StringUtils
											.equalsIgnoreCase(x.getBusinessTimeLeft(), y.getBusinessTimeLeft())) {

								updateQuery = "update resolution_sla  SET ";

								if (!x.getState().equalsIgnoreCase(y.getState())) {

									updateQuery += "state='" + x.getState() + "', ";
								}

								if (!y.getBusinessPercentage().equalsIgnoreCase(x.getBusinessDuration())) {

									updateQuery += " business_percentage='" + x.getBusinessPercentage() + "', ";
								}

								if (!y.getPlannedSLAEndTime().equalsIgnoreCase(x.getPlannedSLAEndTime())) {

									updateQuery += " planned_end_time='" + x.getPlannedSLAEndTime() + "', ";
								}

								if (!y.getBusinessDuration().equalsIgnoreCase(x.getBusinessDuration())) {

									updateQuery += " business_duration='" + x.getBusinessDuration() + "', ";
								}

								if (!y.getBusinessTimeLeft().equalsIgnoreCase(x.getBusinessTimeLeft())) {

									updateQuery += " business_time_left='" + x.getBusinessTimeLeft() + "', ";
								}

								if (!y.getBreached().equalsIgnoreCase(x.getBreached())) {

									updateQuery += " has_breached='" + x.getBreached() + "', ";
								}

								updateQuery += " updated_at='" + Utility.getCurrentDatetime("CET") + "'";

								updateQuery += " where incident_id ='" + x.getTaskNumber() + "'";

								try {
									statement.addBatch(updateQuery);
								} catch (SQLException throwables) {
									throwables.printStackTrace();
								}
							}
						}
					}));

					statement.executeBatch();

				}
			}

		} catch (Exception e) {

			logger.error("Exception in updateIncidentDataForResolutionSLA method of IncidentDAOImpl : " + e);
		}

	}

	public static TaskSLA getTaskSLA(String incidentNo) {
		List<TaskSLA> taskSLAList;
		DBUtil dbUtil = null;
		ResultSet rss = null;
		try {

			dbUtil = new DBUtil();
			taskSLAList = new ArrayList<>();
			String query = "select * from resolution_sla where incident_id=" + "'" + incidentNo + "'"
					+ " and has_breached='false'";

			rss = dbUtil.executePreparedStatment(query);

			while (rss.next()) {
				taskSLAList.add(TaskSLA.builder().taskNumber(rss.getString("incident_id")).state(rss.getString("state"))
						.startTime(rss.getString("start_time")).sla(rss.getString("sla"))
						.schedule(rss.getString("schedule")).plannedSLAEndTime(rss.getString("planned_end_time"))
						.businessTimeLeft(rss.getString("business_time_left"))
						.businessPercentage(rss.getString("business_percentage").split("\\.")[0])
						.businessDuration(rss.getString("business_duration")).breached(rss.getString("has_breached"))
						.build());
			}

			if (taskSLAList.size() > 0) {
				return taskSLAList.get(0);
			}
			return null;

		} catch (Exception e) {

			logger.error("Exception in getting task SLA's method of IncidentDAOImpl : " + e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(rss);
		}

		return null;
	}

	public void insertGoogleChatIncidentNotification(List<Incidents> incidentsList) {

		DBUtil dbUtil = new DBUtil();
		Connection connection = dbUtil.getConnection();
		String currentTime = Utility.getCurrentDatetime("CET");
		try {
			try (PreparedStatement statement = connection
					.prepareStatement(GOOGLE_CHAT_INCIDENT_NOTIFICATION_INSERT_DATA)) {
				incidentsList.forEach(incident -> {
					try {
						statement.setString(1, incident.getIncidentNumber());
						statement.setString(2, incident.getAssignmentGroup());
						statement.setString(3, incident.getPriority());
						statement.setString(4, incident.getUserId());
						statement.setString(5, incident.getLogged_at());
						statement.setString(6, currentTime);
						statement.addBatch();
					} catch (Exception ignored) {
					}
				});
				statement.executeBatch();
			}
		} catch (Exception e) {
			logger.error(MessageFormat.format(
					"Exception in inserting insertGoogleChatIncidentNotification method of Incident DAO : {0}", e));
		}
	}

	public void insertReplacementLog(String incidentNumber, String oldAssignmentGroup, String newAssignmentGroup) {
		DBUtil dbUtil = new DBUtil();
		Connection connection = dbUtil.getConnection();
		String currentTime = Utility.getCurrentDatetime("CET");
		try {
			try (PreparedStatement statement = connection.prepareStatement(REPLACEMENT_ASSIGNMENT_LOG_INSERT)) {
				try {
					statement.setString(1, incidentNumber);
					statement.setString(2, oldAssignmentGroup);
					statement.setString(3, newAssignmentGroup);
					statement.setString(4, currentTime);
					statement.addBatch();
				} catch (Exception ignored) {
				}
				statement.executeBatch();
			}
		} catch (Exception e) {
			logger.error(MessageFormat
					.format("Exception in inserting insertReplacementLog request method of Incident DAO : {0}", e));
		} finally {
			dbUtil.closeConnection(null);
		}
	}

	public boolean isCommunicationProcessed(String incidentNo) {
		DBUtil dbUtil = null;
		ResultSet rss = null;
		boolean result = false;
		try {

			dbUtil = new DBUtil();
			String query = "select * from incidentlog where incident_id=" + "'" + incidentNo + "'"
					+ " and comm_processed='Y'";

			rss = dbUtil.executePreparedStatment(query);

			while (rss.next()) {
				result = true;
			}

		} catch (Exception e) {

			logger.error("Exception in getting isCommunicationProcessed method of IncidentDAOImpl : " + e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(rss);
		}

		return result;
	}

	public List<Incident> getIncidentListForComments() {
		DBUtil dbUtil = null;
		ResultSet rs = null;
		Incident incident =  null;

		List<Incident> incidentList = new ArrayList<>();
		StringBuffer buffer = new StringBuffer();
		try{

			dbUtil = new DBUtil();

            buffer.append("select incident_id, short_description, ASSGN_GRP_DTL,application_dtl,PRIORITY ,INCIDENT_STATUS,");
			buffer.append("created_at, logged_at , assigned_to, old_incident_status,comment_count,comment_updated_on,comment_author from incidentlog ");
			buffer.append("where INCIDENT_STATUS not in ('"+RESOLVED+"','"+CLOSED+"','"+REASSIGNED+"','"+CANCELLED+"','"+ONHOLD+"')");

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
                incident.setCommentCount(rs.getString("comment_count"));
                incident.setmaxUpdatedDate(rs.getString("comment_updated_on"));
                incident.setCommentAuthor(rs.getString("comment_author"));
				incidentList.add(incident);
			}

		}catch(Exception e){

			logger.error("Exception in getIncidentListForComments mehtod of IncidentDAOImpl : "+ e.getLocalizedMessage(), e);
		}finally{

			dbUtil.closeConnection(rs);
		}

		return incidentList;

	}


//	samiksha : added a new method to fetch high and low priority incidents

	public List<Incident> getInProgressIncidentsForCommentsAlertingHighPriority() {

		List<Incident> incidentList = null;

		DBUtil dbUtil = null;
		ResultSet rs = null;

		Incident incident;

		final StringBuilder incidentQuery = new StringBuilder();
		try {
			incidentList = new ArrayList<>();
			dbUtil = new DBUtil();

			incidentQuery.append(
					"select incident_id, short_description, ASSGN_GRP_DTL,application_dtl,PRIORITY ,INCIDENT_STATUS,");
			incidentQuery.append(
					"created_at, logged_at , assigned_to, old_incident_status,comment_count,comment_updated_on,comment_author from incidentlog ");
			incidentQuery.append("where INCIDENT_STATUS not in ('" + RESOLVED + "','" + CLOSED + "','" + REASSIGNED
					+ "','" + CANCELLED + "','" + ONHOLD + "')");
			incidentQuery.append(" and PRIORITY in (1,2) ");
			rs = dbUtil.executePreparedStatment(incidentQuery.toString());

			while (rs.next()) {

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
				incident.setCommentCount(rs.getString("comment_count"));
				incident.setmaxUpdatedDate(rs.getString("comment_updated_on"));
				incident.setCommentAuthor(rs.getString("comment_author"));
				incidentList.add(incident);
			}

		} catch (Exception e) {

			logger.error("Exception in getIncidentDetails method of IncidentDAOImpl : " + e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(rs);
		}

		return incidentList;
	}

	public List<Incident> getInProgressIncidentsForCommentsAlertingAllPriority() {

		List<Incident> incidentList = null;

		DBUtil dbUtil = null;
		ResultSet rs = null;

		Incident incident;

		final StringBuilder incidentQuery = new StringBuilder();
		try {
			incidentList = new ArrayList<>();
			dbUtil = new DBUtil();

			incidentQuery.append(
					"select incident_id, short_description, ASSGN_GRP_DTL,application_dtl,PRIORITY ,INCIDENT_STATUS,");
			incidentQuery.append(
					"created_at, logged_at , assigned_to, old_incident_status,comment_count,comment_updated_on,comment_author from incidentlog ");
			incidentQuery.append("where INCIDENT_STATUS not in ('" + RESOLVED + "','" + CLOSED + "','" + REASSIGNED
					+ "','" + CANCELLED + "','" + ONHOLD + "')");
//			incidentQuery.append(" and PRIORITY not in (1,2) ");
			rs = dbUtil.executePreparedStatment(incidentQuery.toString());

			while (rs.next()) {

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
				incident.setCommentCount(rs.getString("comment_count"));
				incident.setmaxUpdatedDate(rs.getString("comment_updated_on"));
				incident.setCommentAuthor(rs.getString("comment_author"));
				incidentList.add(incident);
			}

		} catch (Exception e) {

			logger.error("Exception in getInProgressIncidentsForCommentsAlertingAllPriority method of IncidentDAOImpl : " + e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(rs);
		}

		return incidentList;
	}

	public List<Incident> getInProgressIncidentsForCommentsAlertingLowPriority() {
		List<Incident> incidentList = null;

		DBUtil dbUtil = null;
		ResultSet rs = null;

		Incident incident;

		final StringBuilder incidentQuery = new StringBuilder();
		try {
			incidentList = new ArrayList<>();
			dbUtil = new DBUtil();

			incidentQuery.append(
					"select incident_id, short_description, ASSGN_GRP_DTL,application_dtl,PRIORITY ,INCIDENT_STATUS,");
			incidentQuery.append(
					"created_at, logged_at , assigned_to, old_incident_status,comment_count,comment_updated_on,comment_author from incidentlog ");
			incidentQuery.append("where INCIDENT_STATUS not in ('" + RESOLVED + "','" + CLOSED + "','" + REASSIGNED
					+ "','" + CANCELLED + "','" + ONHOLD + "')");
			incidentQuery.append(" and PRIORITY not in (1,2) ");
			rs = dbUtil.executePreparedStatment(incidentQuery.toString());

			while (rs.next()) {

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
				incident.setCommentCount(rs.getString("comment_count"));
				incident.setmaxUpdatedDate(rs.getString("comment_updated_on"));
				incident.setCommentAuthor(rs.getString("comment_author"));
				incidentList.add(incident);
			}

		} catch (Exception e) {

			logger.error("Exception in getInProgressIncidentsForCommentsAlertingLowPriority method of IncidentDAOImpl : " + e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(rs);
		}

		return incidentList;
	}

}
