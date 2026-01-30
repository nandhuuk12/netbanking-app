package com.myalert.DAOImpl;

import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Component;

import com.myalert.model.HealthCheckValues;
import com.myalert.utils.DBUtil;

@Component
public class HealthCheckDAOImpl {

	private static final Logger logger = Logger.getLogger(HealthCheckDAOImpl.class);

	private static final String HEALTH_CHECK_CALL = "call myalertbot.sp_myAlert_health_check()",
			COMPONENT = "component", MINS_DIFF="minutes_diff", THRESHOLD_MINS = "threshold_minutes";

	public List<HealthCheckValues> getHealthCheckValues(){

		List<HealthCheckValues> valuesList = null;
		HealthCheckValues healthCheckValues =  null;

		DBUtil dbUtil = null;
		CallableStatement callableStatement =  null;
		ResultSet rss = null;

		try{

			valuesList = new ArrayList<>();
			dbUtil = new DBUtil();
			callableStatement  = dbUtil.getCallableStatement(HEALTH_CHECK_CALL);
			rss = callableStatement.executeQuery();

			while(rss.next()){

				healthCheckValues = new HealthCheckValues();
				healthCheckValues.setComponent(rss.getString(COMPONENT));
				healthCheckValues.setMinutesDifference(rss.getLong(MINS_DIFF));
				healthCheckValues.setThresholdMinutes(rss.getLong(THRESHOLD_MINS));

				valuesList.add(healthCheckValues);
			}

		}catch(Exception e){

			logger.error("Exception in getHealthCheckValues method of HealthCheckDAOImpl  : "+ e);
		}finally{

			dbUtil.closeConnection(rss);
		}

		return valuesList;
	}
}
