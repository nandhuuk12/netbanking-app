package com.myalert.DAOImpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import com.myalert.model.CommunicationAPIConfig;
import com.myalert.model.CriticalEventBean;
import com.myalert.model.CriticalEventCommentBean;
import com.myalert.model.CriticalEventStatusBean;
import com.myalert.model.EventDetailsBean;
import com.myalert.model.EventDetailsStatusBean;
import com.myalert.utils.Configurations;
import com.myalert.utils.DBUtil;
import com.myalert.utils.MakeCall;
import com.myalert.utils.Utility;

public class EventNotificationDAOImpl {

	private final static Logger logger = Logger.getLogger(EventNotificationDAOImpl.class);
	private final String UPDATE_EVENTDETAILS_QUERY= "update event_details set processed='Y' where event_id=?";

	private final String INSERT_EVENTLOG_QUERY= "INSERT INTO critical_event_status_dtls(id,event_id,email_status,comment,created_time)VALUES(null,?,?,?,?)";

	private final String INSERT_EVENTDETAILS_QUERY= "INSERT INTO event_communication_status(event_id,call_number,call_status,sms_status,sms_sid,call_sid,comm_channel,logged_at)VALUES(?,?,?,?,?,?,?,?)";

	public List<EventDetailsBean> getEventDetails()
	{
		List<EventDetailsBean> eventDetailList=null;
		ResultSet resultset=null;
		StringBuffer buffer;
		DBUtil dbUtil=null;
		EventDetailsBean eventDetailsBean;
		try {
			dbUtil = new DBUtil();
			buffer = new StringBuffer();

			buffer.append("select event_id, event_name, event_description, event_date, event_start_time, ");
			buffer.append("event_end_time, level_id,email,CALL_NUMBER,comm_channel,logged_at,processed,call_count ");
			buffer.append("from event_details where processed='N'");// and call_count<3");

			resultset = dbUtil.executePreparedStatment(buffer.toString());
			eventDetailList= new ArrayList<>();
			while (resultset.next()) {

				eventDetailsBean = new EventDetailsBean();

				eventDetailsBean.setEventId(resultset.getLong("event_id"));
				eventDetailsBean.setCommChannel(resultset.getString("comm_channel"));
				eventDetailsBean.setEmailId(resultset.getString("email"));
				eventDetailsBean.setEventDate(resultset.getString("event_date"));
				eventDetailsBean.setEventDescription(resultset.getString("event_description"));
				eventDetailsBean.setCallNumber(resultset.getString("CALL_NUMBER"));
				eventDetailsBean.setEventName(resultset.getString("event_name"));
				eventDetailsBean.setEventStartTime(resultset.getString("event_start_time"));
				eventDetailsBean.setEvetEndTime(resultset.getString("event_end_time"));
				eventDetailsBean.setLevelId(resultset.getInt("level_id"));
				eventDetailsBean.setLoggedat(resultset.getString("logged_at"));
				eventDetailsBean.setProcessed(resultset.getString("processed"));
				eventDetailsBean.setCallCount(resultset.getInt("call_count"));
				eventDetailList.add(eventDetailsBean);
			}

		}
		catch(Exception e) {
			logger.error("Exception in getEventDetails method of EventNotificationDAOImpl : " + e);
		}
		finally {

			dbUtil.closeConnection(resultset);
		}
	return  eventDetailList;
	}

	public List<EventDetailsBean> getEventDetails(String currentDate)
	{
		List<EventDetailsBean> eventDetailList=null;
		ResultSet resultset=null;
		StringBuffer buffer;
		DBUtil dbUtil=null;
		EventDetailsBean eventDetailsBean;
		try {
			dbUtil = new DBUtil();
			buffer = new StringBuffer();

			buffer.append("select event_id, event_name, event_description, event_date, event_start_time, ");
			buffer.append("event_end_time, level_id,email,CALL_NUMBER,comm_channel,logged_at,processed ");
			buffer.append("from event_details where lower(processed) = 'n' and event_date = cast(( "+"'"+currentDate+ "'"+" ) as Date)");

			resultset = dbUtil.executePreparedStatment(buffer.toString());
			eventDetailList= new ArrayList<>();
			while (resultset.next()) {

				eventDetailsBean = new EventDetailsBean();

				eventDetailsBean.setEventId(resultset.getLong("event_id"));
				eventDetailsBean.setCommChannel(resultset.getString("comm_channel"));
				eventDetailsBean.setEmailId(resultset.getString("email"));
				eventDetailsBean.setEventDate(resultset.getString("event_date"));
				eventDetailsBean.setEventDescription(resultset.getString("event_description"));
				eventDetailsBean.setCommChannel(resultset.getString("CALL_NUMBER"));
				eventDetailsBean.setEventName(resultset.getString("event_name"));
				eventDetailsBean.setEventStartTime(resultset.getString("event_start_time"));
				eventDetailsBean.setEvetEndTime(resultset.getString("event_end_time"));
				eventDetailsBean.setLevelId(resultset.getInt("level_id"));
				eventDetailsBean.setLoggedat(resultset.getString("logged_at"));
				eventDetailsBean.setProcessed(resultset.getString("processed"));
				eventDetailList.add(eventDetailsBean);
			}

		}
		catch(Exception e) {
			logger.error("Exception in getEventDetails method of EventNotificationDAOImpl : " + e);
		}
		finally {

			dbUtil.closeConnection(resultset);
		}
		return  eventDetailList;
	}

	public void updateEventDetails(List<Long> eventIdList) {
		DBUtil dbUtil = new DBUtil();
		Connection connection = dbUtil.getConnection();
		try {
			if (null!=eventIdList && !eventIdList.isEmpty()) {
				try (PreparedStatement statement = connection.prepareStatement(UPDATE_EVENTDETAILS_QUERY)) {
					eventIdList.forEach(eventId -> {
						try {
							statement.setLong(1, eventId);
							statement.addBatch();
						} catch (SQLException e) {
							// TODO Auto-generated catch block
							logger.error("SQLException in updateEventDetails method of EventNotificationDAOImpl : " + e);
						}
						});
					dbUtil.executeBatch(statement, connection);
				}
			}
		}
		catch(Exception e) {
			logger.error("Exception in updateEventDetails method of EventNotificationDAOImpl : " + e);
		}

	}

	public void insertCriticalEvent(List<CriticalEventStatusBean> crList, String timeZone) {
		DBUtil dbUtil = new DBUtil();
		Connection connection = dbUtil.getConnection();
		try {
			String currentTime = Utility.getCurrentDatetime(timeZone);
			if (null!=crList && !crList.isEmpty()) {
				try (PreparedStatement statement = connection.prepareStatement(INSERT_EVENTLOG_QUERY)) {
					crList.forEach(crEventStatus -> {
						try {
							//statement.setLong(1, crEventStatus.getId());
							statement.setLong(1, crEventStatus.getEventId());
							statement.setString(2, crEventStatus.getEmailStatus());
							statement.setString(3, crEventStatus.getComment());
							statement.setString(4, currentTime);
							statement.addBatch();
						} catch (SQLException e) {
							// TODO Auto-generated catch block
							logger.error("SQLException in updateEventDetails method of EventNotificationDAOImpl : " + e);
						}
						});
					dbUtil.executeBatch(statement, connection);
				}
			}
			logger.info("End insertCriticalEvent method of EventNotificationDAOImpl : " );
		}
		catch(Exception e) {
			logger.error("Exception in insertCriticalEvent method of EventNotificationDAOImpl : " + e);
		}

	}

	public List<CriticalEventBean> getCriticalEventCommentDetails()
	{
		List<CriticalEventBean> eventDetailList=null;
		ResultSet resultset=null;
		StringBuffer buffer;
		DBUtil dbUtil=null;
		CriticalEventBean eventDetailsBean;
		try {
			dbUtil = new DBUtil();
			buffer = new StringBuffer();

			buffer.append("select ecom.comment_id,ecom.event_id,ecom.event_name,econ.config_id,econ.call_number,");
			buffer.append("econ.email,ecom.sms_processed,ecom.call_processed, ");
			buffer.append("ecom.email_processed,econ.sms_flag,econ.call_flag,econ.email_flag,ecom.comments,ecom.logged_at,econ.resource_id from ");
			buffer.append("critical_event_comments ecom, critical_event_config econ ");
			buffer.append("where ecom.event_id = econ.event_id and ( ecom.sms_processed = 'N' or ecom.call_processed ='N' or ecom.email_processed ='N' )");

			boolean isCall,isSms,isEmail;
			resultset = dbUtil.executePreparedStatment(buffer.toString());
			eventDetailList= new ArrayList<>();
			while (resultset.next()) {

				eventDetailsBean = new CriticalEventBean();
				String smsProcessed,callProcessed, emailProcessed;
				eventDetailsBean.setCommentid(resultset.getLong("comment_id"));
				eventDetailsBean.setEventid(resultset.getLong("event_id"));
				eventDetailsBean.setEventName(resultset.getString("event_name"));
				eventDetailsBean.setConfigid(resultset.getLong("config_id"));

				isCall= org.apache.commons.lang3.StringUtils.isNotBlank(resultset.getString("call_flag")) && resultset.getString("email_flag").equalsIgnoreCase("true");
				eventDetailsBean.setCallFlag(isCall);
				eventDetailsBean.setCallnumber(isCall?resultset.getString("call_number"):"");

				isSms= org.apache.commons.lang3.StringUtils.isNotBlank(resultset.getString("sms_flag")) && resultset.getString("call_flag").equalsIgnoreCase("true");
				eventDetailsBean.setSmsFlag(isSms);
				isEmail= org.apache.commons.lang3.StringUtils.isNotBlank(resultset.getString("email_flag")) && resultset.getString("comments").equalsIgnoreCase("true");
				eventDetailsBean.setEmailFlag(isEmail);
				eventDetailsBean.setEmail(isEmail?resultset.getString("email"):"");

				smsProcessed=resultset.getString("sms_processed");
				eventDetailsBean.setSmsProcessed(StringUtils.isBlank(smsProcessed)?'N':smsProcessed.toUpperCase().charAt(0));

				callProcessed=resultset.getString("call_processed");
				eventDetailsBean.setCallProcessed(StringUtils.isBlank(callProcessed)?'N':callProcessed.toUpperCase().charAt(0));

				emailProcessed=resultset.getString("email_processed");
				eventDetailsBean.setEmailProcessed(StringUtils.isBlank(emailProcessed)?'N':emailProcessed.toUpperCase().charAt(0));

				eventDetailsBean.setComments(resultset.getString("comments"));
				eventDetailsBean.setLoggedAt(resultset.getString("logged_at"));
				eventDetailsBean.setResourceId(resultset.getString("resource_id"));
				eventDetailList.add(eventDetailsBean);
			}

		}
		catch(Exception e) {
			logger.error("Exception in getEventDetails method of EventNotificationDAOImpl : " + e);
		}
		finally {

			dbUtil.closeConnection(resultset);
		}
		return  eventDetailList;
	}

	public void updateCriticalEventComments(List<CriticalEventCommentBean> commentlist) {
		DBUtil dbUtil = new DBUtil();
		Connection connection = dbUtil.getConnection();
		StringBuilder query= new StringBuilder();
		query.append("update critical_event_comments set call_processed=? , sms_processed=?,email_processed=? where comment_id=?");
		try {
			if (null!=commentlist && !commentlist.isEmpty()) {
				try (PreparedStatement statement = connection.prepareStatement(query.toString())) {
					commentlist.forEach(comment -> {
						try {
							statement.setString(1, String.valueOf(comment.getCallProcessed()));
							statement.setString(2, String.valueOf(comment.getSmsProcessed()));
							statement.setString(3, String.valueOf(comment.getEmailProcessed()));
							statement.setLong(4, comment.getCommentid());
							//logger.error("getEventDetails method of EventNotificationDAOImpl "+statement.toString()+" : "+String.valueOf(comment.getSmsProcessed()));
							statement.addBatch();
						} catch (SQLException e) {
							// TODO Auto-generated catch block
							logger.error("SQLException in updateEventDetails method of EventNotificationDAOImpl : " + e);
						}
						});
					dbUtil.executeBatch(statement, connection);
				}
			}
		}
		catch(Exception e) {
			logger.error("Exception in updateEventDetails method of EventNotificationDAOImpl : " + e);
		}

	}

	public void updateDefaulterAlertStatus(List<EventDetailsBean> eventDetailsBeanList) {
		DBUtil dbUtil = new DBUtil();
		Connection connection = dbUtil.getConnection();
		StringBuilder query= new StringBuilder();
		//query.append("update event_details set call_count=?  where event_id=?");
		query.append("update event_details set processed=?  where event_id=?");
		try {
			if (null!=eventDetailsBeanList && !eventDetailsBeanList.isEmpty()) {
				try (PreparedStatement statement = connection.prepareStatement(query.toString())) {
					eventDetailsBeanList.forEach(comment -> {
						try {
							//statement.setString(1, String.valueOf(comment.getCallCount()));
							statement.setString(1, String.valueOf(comment.getProcessed()));
							statement.setString(2, String.valueOf(comment.getEventId()));
							statement.addBatch();
						} catch (SQLException e) {
							logger.error("SQLException in updateDefaulterAlertStatus method of EventNotificationDAOImpl : " + e);
						}
						});
					dbUtil.executeBatch(statement, connection);
				}
			}
		}
		catch(Exception e) {
			logger.error("Exception in updateDefaulterAlertStatus method of EventNotificationDAOImpl : " + e);
		}

	}

	public List<String> getCallSid() {

		final StringBuilder queryBuffer = new StringBuilder();
		List<String> sidlist = new ArrayList<>();
		DBUtil dbUtil = null;
		ResultSet rs = null;


		try {

			dbUtil = new DBUtil();
			queryBuffer.append("select call_sid from event_details where (call_status is null or lower(call_status)!='completed')");

			rs = dbUtil.executePreparedStatment(queryBuffer.toString());

			while (rs.next()) {
				if(rs.getString("call_sid")!=null && !rs.getString("call_sid").equals("") && !rs.getString("call_sid").isEmpty() ) {
					sidlist.add(rs.getString("call_sid"));
				}
			}


		} catch (Exception e) {

			logger.error("Exception in getCallAlertStatus method of event details DAO : " + e.getLocalizedMessage(), e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(rs);
		}
		return sidlist;
	}

	public void updateCallStatus() {

		CommunicationAPIConfig apiConfig = null;
		Map<String, String> lmap = null, maps = new HashMap<>();

		final StringBuffer queryBuffer = new StringBuffer();

		queryBuffer.append("select ssd.event_id as event_id , ssd.call_sid as sid  ");
		queryBuffer.append("from event_communication_status ssd, event_details sad ");
		queryBuffer.append("where sad.event_id = ssd.event_id ");
		queryBuffer.append("and sad.call_number = ssd.call_number ");
		queryBuffer.append("and upper(sad.processed) = 'N' ");
		//queryBuffer.append("and sad.call_count<=3 ");
		queryBuffer.append("and upper(ssd.comm_channel) = 'CALL' ");
		queryBuffer.append("and ((ssd.call_status is null) OR ");
		queryBuffer.append(" (upper(ssd.call_status) != 'COMPLETED' AND UPPER(ssd.call_status) != 'FAILED' ");
		queryBuffer.append("  AND UPPER(ssd.call_status) != 'NO-ANSWER' AND UPPER(ssd.call_status) != 'BUSY')) ");

		System.out.println(queryBuffer);
		StringBuffer updateBuffer = null;

		DBUtil dbUtil = null;
		ResultSet rss = null;

		String duration = "", status = "";

		try {

			dbUtil = new DBUtil();

			apiConfig = Configurations.getCommunicationAPIConfig();
			maps.put("ACCOUNT_SID", apiConfig.getCallAccountSID());
			maps.put("AUTH_TOKEN", apiConfig.getAuthToken());
			maps.put("check", "true");

			rss = dbUtil.executePreparedStatment(queryBuffer.toString());

			while (rss.next()) {

				maps.put("sid", rss.getString("sid"));
				lmap = MakeCall.CheckCallStatus(maps);

				if (lmap != null) {

					duration = lmap.get("duration");
					status = lmap.get("status");

					updateBuffer = new StringBuffer();
					updateBuffer.append("update event_communication_status ");
					updateBuffer.append("set call_status = '" + status+"'" );
					updateBuffer.append(" where call_sid =  '" + rss.getString("sid")+"'");

					dbUtil.executeUpdate(updateBuffer.toString());

					//if(status.equalsIgnoreCase("Completed")) {
						updateEventDetailsStatus(rss.getString("event_id"));
					//}
				}
			}

		} catch (Exception e) {

			logger.error("Exception in updateCallStatus method of Event Notification : " + e);
		} finally {

			dbUtil.closeConnection(rss);
		}

	}

	public void updateEventStatus(EventDetailsStatusBean eventDetailsStatusBean) {
		DBUtil dbUtil = new DBUtil();
		Connection connection = dbUtil.getConnection();

		if (null != eventDetailsStatusBean) {

			try {

				PreparedStatement statement = connection.prepareStatement(INSERT_EVENTDETAILS_QUERY);
				statement.setLong(1, eventDetailsStatusBean.getEventId());
				statement.setString(2, eventDetailsStatusBean.getCallNumber());
				statement.setString(3, eventDetailsStatusBean.getCallStatus());
				statement.setString(4, eventDetailsStatusBean.getSmsStatus());
				statement.setString(5, eventDetailsStatusBean.getSmsSid());
				statement.setString(6, eventDetailsStatusBean.getCallSid());
				statement.setString(7, eventDetailsStatusBean.getCommChannel());
				statement.setString(8, eventDetailsStatusBean.getLoggedat());
				statement.addBatch();

				dbUtil.executeBatch(statement, connection);
			} catch (SQLException e) {
				logger.error("SQLException in updateEventDetails method of EventNotificationDAOImpl : " + e);
			}

		}
	}



	public void updateEventDetailsStatus(String event_id) {
		DBUtil dbUtil = null;
		final String updateQuery = "update event_details set processed = 'Y' where event_id ='"+ event_id+"'";

		try {

			dbUtil = new DBUtil();
			dbUtil.executeUpdate(updateQuery);

		} catch (Exception e) {

			logger.error("Exception in updateEventDetailsStatus method of EventNotificationDAOImpl : " + e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}


	}



}
