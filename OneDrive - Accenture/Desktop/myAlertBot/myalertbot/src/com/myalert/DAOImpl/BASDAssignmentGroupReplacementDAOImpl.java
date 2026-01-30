package com.myalert.DAOImpl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

import org.apache.log4j.Logger;

import com.myalert.utils.DBUtil;


public class BASDAssignmentGroupReplacementDAOImpl {

	private final static Logger logger = Logger.getLogger(BASDAssignmentGroupReplacementDAOImpl.class);

	public String getReplacementAssignmentGroup(String ServiceOffering , String SupportGroup){
		DBUtil dbUtil;
		ResultSet rs;

		dbUtil = new DBUtil();

		StringBuffer buffer = new StringBuffer();
		String  tableName;
		String replacementAssgnGroup = null;

		tableName = "replacement_assignment_group";
		buffer.append("select service_offering, assignment_group, replacement_assignment_group ");
		buffer.append("from ").append(tableName).append(" where service_offering = '"+ServiceOffering+"' and assignment_group = '"+SupportGroup+"'");
		rs = dbUtil.executePreparedStatment(buffer.toString());
		try {
			if (rs.next()){
				replacementAssgnGroup = rs.getString("replacement_assignment_group");
			}
		} catch (SQLException e) {
			logger.error("Fetching new assignment group from replacement assignment flow failed "  + Arrays.toString(e.getStackTrace()));
		}
		dbUtil.closeConnection(rs);
		return replacementAssgnGroup ;
	}
}
