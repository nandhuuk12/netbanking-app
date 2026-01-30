package com.myalert.DAOImpl;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myalert.model.SRSLAAlertBean;
import com.myalert.model.SRSLAAlertStatusBean;
import com.myalert.utils.DBUtil;

public class SRSLAAlertDAOImpl {
	private final static String DELIMITER = "_";
	private final static Logger logger = LoggerFactory.getLogger(SLAAlertDAOImpl.class);

	public Map<Object, Object> getSRSLAAlertConfig() {

		DBUtil dbUtil = null;
		ResultSet rs = null;
		SRSLAAlertBean srSLAAlertBean = null;
		Map<Object, Object> resultMap = new HashMap<>();
		Map<String, List<SRSLAAlertBean>> configMap = new HashMap<>();
		List<SRSLAAlertBean> alertList = new ArrayList<>(), configList = null;

		StringBuffer buffer = new StringBuffer();
		String key = "";

		try {

			dbUtil = new DBUtil();

			buffer.append("select alert_id, app_grp_dtl,ASSGN_GRP_DTL,CRITERIA_DTL ,start_minutes, ");
			buffer.append(
					"end_minutes,call_number,offset,call_start_time,call_end_time,enabled from sr_sla_alert_details ");

			logger.info("SR_SLA_ALERT_DETAILS Query [" + buffer.toString() + "]");

			rs = dbUtil.executePreparedStatment(buffer.toString());

			while (rs.next()) {

				srSLAAlertBean = new SRSLAAlertBean();
				srSLAAlertBean.setAlertId(rs.getLong("alert_id"));
				srSLAAlertBean.setApplicationGroup(rs.getString("app_grp_dtl"));
				srSLAAlertBean.setAssignmentGroup(rs.getString("ASSGN_GRP_DTL"));
				srSLAAlertBean.setPriority(rs.getString("CRITERIA_DTL"));
				srSLAAlertBean.setStartMinutes(rs.getLong("start_minutes"));
				srSLAAlertBean.setEndMinutes(rs.getLong("end_minutes"));
				srSLAAlertBean.setCallNumber(rs.getString("call_number"));
				srSLAAlertBean.setEnabled(rs.getString("enabled"));
				srSLAAlertBean.setOffset(rs.getInt("offset"));
				srSLAAlertBean.setCallStartTime(rs.getString("call_start_time"));
				srSLAAlertBean.setCallEndTime(rs.getString("call_end_time"));

				key = srSLAAlertBean.getAssignmentGroup() + DELIMITER + srSLAAlertBean.getPriority() + DELIMITER
						+ srSLAAlertBean.getAlertId();

				if (configMap.containsKey(key)) {

					configMap.get(key).add(srSLAAlertBean);
				} else {

					configList = new ArrayList<>();
					configList.add(srSLAAlertBean);

					configMap.put(key, configList);
				}

				alertList.add(srSLAAlertBean);

			}

			resultMap.put("list", alertList);
			resultMap.put("map", configMap);

		} catch (Exception e) {

			logger.error("Exception in getSRSLAAlertConfig method of SRSLAAlertDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(rs);
		}

		return resultMap;
	}

	public List<SRSLAAlertStatusBean> getSRSLAAlertStatus(String srNumber, String assignmentGroup, long alertId) {

		DBUtil dbUtil = null;
		ResultSet rs = null;
		SRSLAAlertStatusBean alertStatusBean = null;

		List<SRSLAAlertStatusBean> slaAlertStatus = new ArrayList<>();
		StringBuffer buffer = new StringBuffer();

		try {

			dbUtil = new DBUtil();

			buffer.append(" SELECT COMM_ID, ");
			buffer.append(" SR_ID, ");
			buffer.append(" ASSGN_GRP_DTL, ");
			buffer.append(" CALL_NUMBER, ");
			buffer.append(" CALL_SID, ");
			buffer.append(" CALL_STATUS, ");
			buffer.append(" CALL_PROCESS_STATUS, ");
			buffer.append(" SMS_NUMBER, ");
			buffer.append(" SMS_STATUS, ");
			buffer.append(" COMM_CHANNEL, ");
			buffer.append(" CRITERIA_DTL, ");
			buffer.append(" CALL_TIME, ");
			buffer.append(" ALERT_ID ");
			buffer.append(" FROM SR_SLA_ALERT_STATUS_DTLS  ");
			buffer.append(" WHERE SR_ID = '" + srNumber + "'");
			buffer.append(" AND ASSGN_GRP_DTL = '" + assignmentGroup + "'");
			buffer.append(" AND ALERT_ID =  " + alertId);

			logger.info("SR_SLA_ALERT_STATUS Query [" + buffer.toString() + "]");

			rs = dbUtil.executePreparedStatment(buffer.toString());

			while (rs.next()) {

				alertStatusBean = new SRSLAAlertStatusBean();

				alertStatusBean.setCommId(rs.getInt("COMM_ID"));
				alertStatusBean.setServiceReqNo(rs.getString("SR_ID"));
				alertStatusBean.setAssignmentGroup(rs.getString("ASSGN_GRP_DTL"));
				alertStatusBean.setCallNumber(rs.getString("CALL_NUMBER"));
				alertStatusBean.setCallSID(rs.getString("CALL_SID"));
				alertStatusBean.setCallStatus(rs.getString("CALL_STATUS"));
				alertStatusBean.setCallProcessStatus(rs.getString("CALL_PROCESS_STATUS"));
				alertStatusBean.setSmsNumber(rs.getString("SMS_NUMBER"));
				alertStatusBean.setSmsStatus(rs.getString("SMS_STATUS"));
				alertStatusBean.setCommChannel(rs.getString("COMM_CHANNEL"));
				alertStatusBean.setCriteriaDtl(rs.getString("CRITERIA_DTL"));
				alertStatusBean.setCallTime(rs.getString("call_time"));
				alertStatusBean.setAlertId(rs.getInt("alert_id"));

				slaAlertStatus.add(alertStatusBean);
			}

		} catch (Exception e) {

			logger.error("Exception in getSRSLAAlertStatus method of SRSLAAlertDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(rs);
		}

		return slaAlertStatus;
	}

	public void insertSRSLACommStatus(SRSLAAlertStatusBean alertStatusBean) {

		final StringBuffer insertBuffer = new StringBuffer();
		DBUtil dbUtil = null;

		try {

			dbUtil = new DBUtil();
			insertBuffer.append("insert into sr_sla_alert_status_dtls(SR_ID,ASSGN_GRP_DTL,CALL_NUMBER, ");
			insertBuffer.append("COMM_CHANNEL,CRITERIA_DTL,call_time,alert_id,CALL_SID) ");
			insertBuffer.append("values('" + alertStatusBean.getServiceReqNo() + "','"
					+ alertStatusBean.getAssignmentGroup() + "',");
			insertBuffer
					.append("'" + alertStatusBean.getCallNumber() + "','" + alertStatusBean.getCommChannel() + "',");
			insertBuffer.append("'" + alertStatusBean.getCriteriaDtl() + "','" + alertStatusBean.getCallTime() + "','"
					+ alertStatusBean.getAlertId() + "',");
			insertBuffer.append("'" + alertStatusBean.getCallSID() + "')");

			dbUtil.executeUpdate(insertBuffer.toString());

		} catch (Exception e) {

			logger.error("Exception in insertSRSLACommStatus method of SRSLAAlertDAOImpl : " + e);
		} finally {

			dbUtil.closeConnection(null);
		}
	}
}
