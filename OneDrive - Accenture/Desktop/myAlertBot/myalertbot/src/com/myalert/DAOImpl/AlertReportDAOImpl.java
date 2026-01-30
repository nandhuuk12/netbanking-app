package com.myalert.DAOImpl;

import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.myalert.model.DataTableBean;
import com.myalert.utils.Configurations;
import com.myalert.utils.DBUtil;

@Component
public class AlertReportDAOImpl {
	private static final String SP_FILTER_BY_INCIDENT = "call myalertbot.sp_get_call_details(?)";
	private static final String SP_FILTER_BY_ASSIGNMENTGROUP = "call myalertbot.sp_get_assignmentGrp_details(?)";
	private final static Logger logger = LoggerFactory.getLogger(AlertReportDAOImpl.class);



	public Map<String,DataTableBean> generateReport(String filterBy, String searchValue) {


		Map<String, DataTableBean> map = new HashMap<>();
		DBUtil dbUtil = null;
		CallableStatement callableStatement = null;
		ResultSet rss = null;
		String tableName = null;

		try {

			dbUtil = new DBUtil();
			callableStatement = dbUtil.getCallableStatement(constructDBProcedureName(filterBy));
			callableStatement.setString(1, searchValue);
			boolean hasMoreResultSets = callableStatement.execute();

			while (hasMoreResultSets) {
				rss = callableStatement.getResultSet();

				DataTableBean tableData = new DataTableBean();
				while (rss.next()) {


					ResultSetMetaData mdata = rss.getMetaData();
					int numberOfColumns = mdata.getColumnCount();


					for(int i=1;i<=numberOfColumns;i++){
						if(rss.isFirst()){

						tableData.addTableHeaders(mdata.getColumnLabel(i), i);
						}
						tableData.addTableFieldData(rss.getString(i), i);

					}
//					tableData.buildTableData();
					tableData.buildTableData();


					tableName = mdata.getTableName(1);
					/*tableDataList.add(tableData);*/

				}
				//tableData.buildTableData();
				hasMoreResultSets = callableStatement.getMoreResults();
				if (map.get(tableName) == null) {

					map.put(tableName, tableData);
				}

			}
		}

		catch (Exception e) {

			logger.error("Exception in generateReport method of AlertReportDAOImpl  : " + e);
		} finally {

			dbUtil.closeConnection(rss);

		}

		return map;
	}



	private String constructDBProcedureName(String filterBy){

		return "call myalertbot."+Configurations.getProcedureName(filterBy)+"(?)";
	}
}
