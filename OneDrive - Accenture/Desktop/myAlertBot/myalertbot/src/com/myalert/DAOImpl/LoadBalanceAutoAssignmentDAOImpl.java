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

import org.apache.log4j.Logger;

import com.myalert.model.ShiftView;
import com.myalert.utils.DBUtil;
import com.myalert.utils.MyAlertDBConstants;
import com.myalert.utils.Utility;

public class LoadBalanceAutoAssignmentDAOImpl extends MyAlertDBConstants {

	private final static Logger logger = Logger.getLogger(LoadBalanceAutoAssignmentDAOImpl.class);

	private static final String INSERT_QUERY = "insert into shift_view(assignment_grp_dtl,assignee,level_id,phone_number,shift_start_time,shift_end_time,critical_tkt_count ,"
			                                   + "normal_tkt_count,service_offering,service_request_count) values (?,?,?,?,?,?,?,?,?,?)";
	private static final String LOG_INSERT_QUERY = "insert into shift_log_history(assignment_grp_dtl,assignee,level_id,phone_number,shift_start_time,shift_end_time,"
			                                      + "critical_tkt_count ,normal_tkt_count,shift_logged_dt,service_offering,service_request_count) values (?,?,?,?,?,?,?,?,?,?,?)";

	public Map<Object,Object> fetchCurrentShift(String currentDate, String dateTime, String weekDay) {

		ShiftView shiftView = null;
		List<ShiftView> shiftViewLst= new ArrayList<>();
		Map<String,ShiftView> nextShiftMap= new HashMap<>();
		StringBuffer shiftRoasterSb,shifViewSb = null;
		Map<Object,Object> shiftMap = new HashMap<>();
		String key, enabled = null;

		DBUtil dbUtil = null;
		ResultSet rs = null, rss = null;

		int alertID = 0;
		boolean timeRangeMatch = false;

		try {

			shiftRoasterSb = new StringBuffer();
			dbUtil = new DBUtil();
			shifViewSb= new StringBuffer();
			shifViewSb.append("select view_id, assignment_grp_dtl,assignee,level_id,phone_number,shift_start_time,");
			shifViewSb.append("shift_end_time,critical_tkt_count,normal_tkt_count,service_offering,service_request_count from shift_view ");

			rs = dbUtil.executePreparedStatment(shifViewSb.toString());

			while (rs.next()) {
				shiftView = new ShiftView();
				shiftView.setAssignmentGroup(rs.getString("assignment_grp_dtl"));
				shiftView.setAssignee(rs.getString(ASSIGNEE));
				shiftView.setLevelId(rs.getInt(LEVEL_ID));
				shiftView.setPhoneNumber(rs.getString(PHONE_NUMBER));
				shiftView.setShiftStartTime(rs.getString(SHIFT_START_TIME));
				shiftView.setShiftEndTime(rs.getString(SHIFT_END_TIME));
				shiftView.setCriticalTicketCount(rs.getInt(CRITICAL_TKT_COUNT));
				shiftView.setNormalTicketCount(rs.getInt(NORMAL_TKT_COUNT));
				shiftView.setServiceOffering(rs.getString("service_offering"));
				shiftView.setSrCount(rs.getInt("service_request_count"));
				shiftView.setViewId(rs.getInt("view_id"));
				shiftViewLst.add(shiftView);
			}

			rs.close();

			shiftRoasterSb.append("select sr.ASSGN_GRP_DTL as assignmentGroup,rd.resource_name  as assignee,sr.alert_id,sr.call_number,sr.call_start_time,");
			shiftRoasterSb.append(" sr.call_end_time,sr.week_start_date, sr.week_end_date,sr.start_day,sr.end_day,sr.application_dtl, sr.enabled ");
			shiftRoasterSb.append(" from resource_dtls rd ,shift_roaster sr ");
			shiftRoasterSb.append(" where rd.resource_id = sr.resource_id and ");
			shiftRoasterSb.append(" '"+ currentDate + "' between sr.week_start_date and sr.week_end_date ");
			shiftRoasterSb.append(" and '" + weekDay + "' between sr.start_day and sr.end_day ");
			shiftRoasterSb.append(" order by assignmentGroup, assignee, sr.alert_id ");


				logger.debug("shiftRoasterSb.toString()  "+shiftRoasterSb.toString());
				rss = dbUtil.executePreparedStatment(shiftRoasterSb.toString());

			while (rss.next()) {

				timeRangeMatch = false;
				enabled = rss.getString("enabled");
				alertID = rss.getInt("alert_id");

				if(enabled!=null && enabled.equalsIgnoreCase(YES)&& (alertID==LEVEL_1 || alertID ==LEVEL_10)){

					shiftView = new ShiftView();
					shiftView.setAssignmentGroup(rss.getString("assignmentGroup"));
					shiftView.setAssignee(rss.getString(ASSIGNEE));
					shiftView.setLevelId(rss.getInt("alert_id"));
					shiftView.setPhoneNumber(rss.getString(CALL_NUMBER));
					shiftView.setShiftStartTime(rss.getString("call_start_time"));
					shiftView.setShiftEndTime(rss.getString("call_end_time"));
					shiftView.setServiceOffering(rss.getString("application_dtl"));

					timeRangeMatch = Utility.isTimeInBetween(shiftView.getShiftStartTime(),shiftView.getShiftEndTime(),dateTime);

					if (timeRangeMatch) {
						key = String.format("%s%s%s%s%s", shiftView.getAssignee(), DELIMITER, shiftView.getAssignmentGroup(), DELIMITER, shiftView.getServiceOffering());
						if(!nextShiftMap.containsKey(key)){

							nextShiftMap.put(key, shiftView);
						}
					}
				}
			}
			shiftMap.put("list", shiftViewLst);
			shiftMap.put("map", nextShiftMap);

		} catch (Exception e) {

			logger.error("Exception in getCurrentShiftDetails method of LoadBalanceAutoAssignmentDAOImpl : " + e);
		} finally {

			try{

				if(rs!=null && !rs.isClosed()){

					rs.close();
				}
			}catch(SQLException sqle){

				logger.error("Exception while closing resultset : "+ sqle);
			}

				dbUtil.closeConnection(rss);
		}

		return shiftMap;
	}


	public void insertShiftView(List<ShiftView> nextShiftLst, String date, String dateTime) {

		DBUtil dbUtil = null;
		Connection connection = null;

		try {

			dbUtil = new DBUtil();
			connection = dbUtil.getConnection();

			try (PreparedStatement statement = connection.prepareStatement(INSERT_QUERY)) {
				nextShiftLst.forEach(shiftBean -> {
					try {

						statement.setString(1, shiftBean.getAssignmentGroup());
						statement.setString(2, shiftBean.getAssignee());
						statement.setInt(3, shiftBean.getLevelId());
						statement.setString(4, shiftBean.getPhoneNumber());
						statement.setString(5, shiftBean.getShiftStartTime());
						statement.setString(6, shiftBean.getShiftEndTime());
						statement.setInt(7, shiftBean.getCriticalTicketCount());
						statement.setInt(8, shiftBean.getNormalTicketCount());
						statement.setString(9,shiftBean.getServiceOffering());
						statement.setInt(10,shiftBean.getSrCount());


						statement.addBatch();
					} catch (Exception ignored) {
					}
				});
				dbUtil.executeBatch(statement, connection);
			}
		} catch (Exception e) {
			logger.error(MessageFormat.format("Exception in insertShiftView method of AutoAssignmentDAOImpl : {0}", e));
		} finally {

			dbUtil.closeConnection(null);
		}
	}

	public void deleteCurrentShiftData(List<ShiftView> deleteList) {

		StringBuffer shiftRoasterSb = null;

		DBUtil dbUtil = null;
		Statement statement = null;

		try {

			dbUtil = new DBUtil();
			statement = dbUtil.getStatement();

			for(ShiftView shiftView : deleteList){

				shiftRoasterSb = new StringBuffer();
				shiftRoasterSb.append("delete from shift_view where view_id = "+ shiftView.getViewId());

				statement.addBatch(shiftRoasterSb.toString());
			}

		    statement.executeBatch();

		} catch (Exception e) {

			logger.error("Exception in deleteCurrentShiftData method of LoadBalanceAutoAssignmentDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(null);
		}

	}

	public void insertShiftHistoryLog(List<ShiftView> deleteList, String dateTime) {

		DBUtil dbUtil = new DBUtil();
		Connection connection = null;

		try {

			connection = dbUtil.getConnection();

			try (PreparedStatement statement = connection.prepareStatement(LOG_INSERT_QUERY)) {

				try{

					deleteList.forEach(shiftViewBean -> {
						try {
                            statement.setString(1, shiftViewBean.getAssignmentGroup());
							statement.setString(2, shiftViewBean.getAssignee());
							statement.setInt(3, shiftViewBean.getLevelId());
							statement.setString(4, shiftViewBean.getPhoneNumber());
							statement.setString(5, shiftViewBean.getShiftStartTime());
							statement.setString(6, shiftViewBean.getShiftEndTime());
							statement.setInt(7, shiftViewBean.getCriticalTicketCount());
							statement.setInt(8, shiftViewBean.getNormalTicketCount());
							statement.setString(9, dateTime);
							statement.setString(10,shiftViewBean.getServiceOffering());
							statement.setInt(11,shiftViewBean.getSrCount());
							statement.addBatch();
						} catch (Exception ignored) {

						}
					});

					 dbUtil.executeBatch(statement, connection);

				}catch(Exception sqle){

					logger.error("Exception while executing batch insert shift log history : "+ sqle);
				}finally{

					if(statement!=null && !statement.isClosed()){

						statement.close();
					}
				}

			}

		} catch (Exception e) {

			logger.error("Exception in insertShiftHistoryLog method of LoadBalanceAutoAssignmentDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(null);
		}

	}
}
