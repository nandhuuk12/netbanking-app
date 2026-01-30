package com.myalert.DAOImpl;

import org.apache.log4j.Logger;

import com.myalert.utils.DBUtil;
import com.myalert.utils.Utility;

public class MyAlertAuditDAOImpl {

	private static Logger logger = Logger.getLogger(MyAlertAuditDAOImpl.class);

	public void insertAuditDetails(String logId, String timeZone,String functionality){

		DBUtil dbUtil = null;

		String insertQry = "", currentTime = "";

		try{

			currentTime = Utility.getCurrentDatetime(timeZone);

			dbUtil = new DBUtil();

			insertQry = "insert into myalert_audit_log(log_id,functionality,start_time,updated_at) "
		                + " values('"+logId+"','"+functionality+"','"+currentTime+"','"+currentTime+"')";

			dbUtil.executeUpdate(insertQry);

		}catch(Exception e){

			logger.error("Exception in insertAuditDetails method of MyAlertAuditDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(null);
		}
	}

	public void updateAuditLog(String logId, String timeZone){

		DBUtil dbUtil = null;

		String currentTime = "", updateQuery = "";

		try{

			currentTime = Utility.getCurrentDatetime(timeZone);

			updateQuery = "update myalert_audit_log set end_time = '"+currentTime+"', updated_at = '"+currentTime+"'"
						+ " where log_id = '"+logId+"'";

			dbUtil = new DBUtil();
			dbUtil.executeUpdate(updateQuery);

		}catch(Exception e){

			logger.error("Exception in updateAuditLog method of MyAlertAuditDAOImpl : "+ e);
		}finally{

			dbUtil.closeConnection(null);
		}
	}
}
