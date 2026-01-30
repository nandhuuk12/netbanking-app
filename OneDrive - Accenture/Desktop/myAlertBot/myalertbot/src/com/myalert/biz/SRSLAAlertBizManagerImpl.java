package com.myalert.biz;

import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.text.StrSubstitutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myalert.DAOImpl.SRSLAAlertDAOImpl;
import com.myalert.model.CommunicationAPIConfig;
import com.myalert.model.SCReqItem;
import com.myalert.model.SCTask;
import com.myalert.model.SRSLAAlertBean;
import com.myalert.model.SRSLAAlertStatusBean;
import com.myalert.utils.Configurations;
import com.myalert.utils.DBUtil;
import com.myalert.utils.MakeCall;
import com.myalert.utils.ServiceNow;
import com.myalert.utils.Utility;

public class SRSLAAlertBizManagerImpl {

	private static final Logger logger = LoggerFactory.getLogger(SRSLAAlertBizManagerImpl.class);
	private final static String DELIMITER = "_", COMPLETED_STATUS = "completed", CALL = "Call";

	public static void processSRSLAAlert(String snowFilterQuery) {

		SCTask scTaskBean = null;
		boolean callEligible = false;
		SCTask resultSCTask = new SCTask();
		Map<String, String> mapConfig = null;
		Map<Object, Object> resultMap = null;
		CommunicationAPIConfig apiConfig = null;
		Map<String, List<SRSLAAlertBean>> configMap = null;
		List<SRSLAAlertStatusBean> alertStatusList = null;
		SRSLAAlertStatusBean alertStatusBean = null;
		SRSLAAlertBean srSLAAlertBean = null, resultAlertBean = null;
		List<SRSLAAlertBean> alertList = null, alertListByKey = null;
		SRSLAAlertDAOImpl srSLAAlertDAOImpl = new SRSLAAlertDAOImpl();
		DateFormat timeFormat = new SimpleDateFormat("HH:mm");
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		int index = 0, timeDifference = 0, callIndex = 0, statusIndex = 0;
		String currentTime = "", timeZone = "", callMessage = "", key = "", currentTimeString = "";
		Map<String, String> commConfig = new HashMap<>();
		Date currentDate = null, srCreatedDate = null, callFromTime = null, callToTime = null, currentTimepart = null;

		try {
			logger.info("\n---Inside processSRSLAAlert----");

			List<SCTask> snowSCTask = getParentFromSCTask(snowFilterQuery);
			Collections.sort(snowSCTask);
			List<SCReqItem> scReqItemList = getScReqItemData(snowSCTask);

			scTaskBean = new SCTask();
			srSLAAlertBean = new SRSLAAlertBean();
			alertStatusBean = new SRSLAAlertStatusBean();

			resultMap = srSLAAlertDAOImpl.getSRSLAAlertConfig();

			if (resultMap.containsKey("list")) {

				alertList = (List<SRSLAAlertBean>) resultMap.get("list");
			}

			if (resultMap.containsKey("map")) {

				configMap = (Map) resultMap.get("map");
			}

			Collections.sort(alertList);

			apiConfig = Configurations.getCommunicationAPIConfig();
			commConfig.put("callstatus", "true");
			commConfig.put("ACCOUNT_SID", apiConfig.getCallAccountSID());
			commConfig.put("AUTH_TOKEN", apiConfig.getAuthToken());
			commConfig.put("from_number", apiConfig.getCallFromNumber());
			commConfig.put("callurl", apiConfig.getCallUrl());

			for (SCReqItem scReqItem : scReqItemList) {
				scTaskBean.setParent(scReqItem.getNumber());

				index = Collections.binarySearch(snowSCTask, scTaskBean);

				if (index >= 0) {

					mapConfig = Configurations.GetConfig();

					if (mapConfig != null) {
						timeZone = mapConfig.get("snowTimeZone");
						callMessage = mapConfig.get("srSLACallMsg");
					}

					resultSCTask = snowSCTask.get(index);

					if (resultSCTask.getWork_notes() == null || resultSCTask.getWork_notes().trim().equals("")) {

						srSLAAlertBean.setAssignmentGroup(resultSCTask.getAssignmentGroup());

						currentTime = Utility.getCurrentDatetime(timeZone);
						currentDate = dateFormat.parse(currentTime);

						srCreatedDate = dateFormat.parse(resultSCTask.getSysCreatedOn());

						timeDifference = Utility.getDifferenceInMinutes(srCreatedDate, currentDate);

						srSLAAlertBean.setStartMinutes(timeDifference);

						callIndex = Collections.binarySearch(alertList, srSLAAlertBean);

						currentTimeString = timeFormat.format(dateFormat.parse(currentTime));
						currentTimepart = timeFormat.parse(currentTimeString);

						if (callIndex >= 0) {

							resultAlertBean = alertList.get(callIndex);

							key = resultAlertBean.getAssignmentGroup() + DELIMITER + resultAlertBean.getPriority()
									+ DELIMITER + resultAlertBean.getAlertId();

							alertListByKey = configMap.get(key);

							for (SRSLAAlertBean alertBean : alertListByKey) {

								callEligible = true;

								if (alertBean.getCallStartTime() != null) {

									callFromTime = timeFormat.parse(alertBean.getCallStartTime());
								}

								if (alertBean.getCallEndTime() != null) {

									callToTime = timeFormat.parse(alertBean.getCallEndTime());
								}

								if (callFromTime != null && callToTime != null && (!(currentTimepart.after(callFromTime)
										&& currentTimepart.before(callToTime)))) {

									callEligible = false;
								}

								logger.info("SRSLA Alert , SRNumber: " + resultSCTask.getNumber() + " callFromTime : "
										+ callFromTime + " callToTime : " + callToTime + " currentTimepart : "
										+ currentTimepart + "Call eligible : " + callEligible);

								if (callEligible) {

									alertStatusList = srSLAAlertDAOImpl.getSRSLAAlertStatus(resultSCTask.getNumber(),
											alertBean.getAssignmentGroup(), alertBean.getAlertId());

									if (alertStatusList.size() > 0) {

										Collections.sort(alertStatusList);
										alertStatusBean.setServiceReqNo(resultSCTask.getNumber());
										alertStatusBean.setAssignmentGroup(alertBean.getAssignmentGroup());
										alertStatusBean.setAlertId(alertBean.getAlertId());
										alertStatusBean.setCallNumber(alertBean.getCallNumber());
										alertStatusBean.setCallStatus(COMPLETED_STATUS);
										statusIndex = Collections.binarySearch(alertStatusList, alertStatusBean);

									}

									logger.info("SLA Alert , SRNumber: " + resultSCTask.getNumber()
											+ " Assignment Group: " + alertBean.getAssignmentGroup() + " AlertId : "
											+ alertBean.getAlertId() + " Call number : " + alertBean.getCallNumber()
											+ " sr sla status size : " + alertStatusList.size()
											+ " sr sla status index : " + statusIndex);

									if ((alertBean.getEnabled().equalsIgnoreCase("Y"))
											&& (alertStatusList.size() == 0 || statusIndex < 0)) {
										makeCall(alertBean, resultSCTask.getNumber(), commConfig, srSLAAlertDAOImpl,
												timeDifference, timeZone, callMessage);
									}
								}
							}
						}
					}
				}
			}

		} catch (Exception e) {
			logger.error("Exception in processSRSLAAlert method of SRSLAAlertBizManagerImpl : "
					+ e.getStackTrace().toString());
		}
	}

	private static List<SCTask> getParentFromSCTask(String snowFilterQuery) {
		List<SCTask> snowSCTask = null;

		ServiceNow serviceNow = new ServiceNow();
		Map<String, String> mapConfig = new HashMap<>();
		String snowHost = "", snowUsr = "", snowPwd = "", snowGetUrl = "";

		try {
			mapConfig = Configurations.GetConfig();
			snowHost = mapConfig.get("snowHost").trim();
			snowUsr = mapConfig.get("snowUser").trim();
			snowPwd = mapConfig.get("snowPwd").trim();
			snowGetUrl = mapConfig.get("snowSCTaskUrlGet").trim();

			snowSCTask = serviceNow.getSnowSCTask(snowHost, snowUsr, snowPwd,
					snowGetUrl
							+ "?sysparm_display_value=true&sysparm_fields=number,short_description,assignment_group,sys_created_by,"
							+ "sys_created_on,sys_updated_on,priority,parent,due_date,work_notes",
					snowFilterQuery);

		} catch (Exception e) {
			logger.error("Exception in getParentFromScTask method of SRSLAAlertBizManagerImpl : " + e);
		}
		return snowSCTask;
	}

	public static List<SCReqItem> getScReqItemData(List<SCTask> snowSCTask) {
		List<SCReqItem> snowSCReqItem = null;
		ServiceNow serviceNow = new ServiceNow();
		String parentId = "";
		Map<String, String> mapConfig = new HashMap<>();
		String snowHost = "", snowUsr = "", snowPwd = "", snowGetUrl = "";

		try {
			mapConfig = Configurations.GetConfig();
			snowHost = mapConfig.get("snowHost").trim();
			snowUsr = mapConfig.get("snowUser").trim();
			snowPwd = mapConfig.get("snowPwd").trim();
			snowGetUrl = mapConfig.get("snowSCReqItemUrlGet").trim();

			for (SCTask scTasks : snowSCTask) {
				parentId += scTasks.getParent() + ",";
			}

			logger.info("Parent Id " + parentId.toString().substring(0, parentId.toString().lastIndexOf(",")));

			snowSCReqItem = serviceNow.getSnowSCReqItem(
					parentId.toString().substring(0, parentId.toString().lastIndexOf(",")), snowHost, snowUsr, snowPwd,
					snowGetUrl + "?sysparm_display_value=true&sysparm_fields=number,short_description,assignment_group,"
							+ "state,priority,assigned_to,work_notes,comments_and_work_notes,created_by,created,updated_by,updated,cat_item");

		} catch (Exception e) {
			logger.error("Exception in getParentFromScTask method of SRSLAAlertBizManagerImpl : " + e);
		}

		return snowSCReqItem;
	}

	private static void makeCall(SRSLAAlertBean alertBean, String srNumber, Map<String, String> commConfig,
			SRSLAAlertDAOImpl srSLAAlertDAOImpl, int timeDifference, String timeZone, String callMessage) {

		SRSLAAlertStatusBean alertStatusBean = null;

		Map<String, String> callMap = null, valuesMap = null;

		StrSubstitutor sub = null;

		int remainingMinutes = 0;

		try {

			alertStatusBean = new SRSLAAlertStatusBean();

			remainingMinutes = 2880 - timeDifference;

			if (remainingMinutes < 0) {

				remainingMinutes = 0;
			}

			valuesMap = new HashMap<>();
			valuesMap.put("AlertNumber", String.valueOf(alertBean.getAlertId()));
			valuesMap.put("srNumber", srNumber);
			valuesMap.put("AssignmentGroup", alertBean.getAssignmentGroup());
			valuesMap.put("Hour", String.valueOf(timeDifference / 60));
			valuesMap.put("Minutes", String.valueOf(timeDifference % 60));
			valuesMap.put("RemHour", String.valueOf(remainingMinutes / 60));
			valuesMap.put("RemMinutes", String.valueOf(remainingMinutes % 60));

			sub = new StrSubstitutor(valuesMap);

			if (callMessage != null) {

				commConfig.put("callmsg", sub.replace(callMessage));
			}

			commConfig.put("to_number", alertBean.getCallNumber());

			alertStatusBean.setServiceReqNo(srNumber);
			alertStatusBean.setAlertId(alertBean.getAlertId());
			alertStatusBean.setCallNumber(alertBean.getCallNumber());
			alertStatusBean.setAssignmentGroup(alertBean.getAssignmentGroup());
			alertStatusBean.setCallTime(Utility.getCurrentDatetime(timeZone));
			alertStatusBean.setCommChannel(CALL);
			alertStatusBean.setCriteriaDtl(alertBean.getPriority());
			callMap = MakeCall.Makecall(commConfig);

			if (callMap != null) {

				alertStatusBean.setCallSID(callMap.get("sid"));
				srSLAAlertDAOImpl.insertSRSLACommStatus(alertStatusBean);
			}

		} catch (Exception e) {

			logger.error("Exception in makeCall method of SRSLAAlertBizManagerImpl  : " + e);
		}
	}

	public static void updateSRSLAAlertStatus() {

		CommunicationAPIConfig apiConfig = null;
		Map<String, String> lmap = null, maps = new HashMap<>();

		final StringBuffer queryBuffer = new StringBuffer();

		queryBuffer.append("select ssd.comm_id as comm_id ,ssd.sr_id as sr_id, ssd.CALL_SID as SID  ");
		queryBuffer.append("from sr_sla_alert_status_dtls ssd, sr_sla_alert_details sad ");
		queryBuffer.append("where sad.ASSGN_GRP_DTL = ssd.ASSGN_GRP_DTL ");
		queryBuffer.append("and sad.CRITERIA_DTL = ssd.CRITERIA_DTL ");
		queryBuffer.append("and sad.alert_id = ssd.alert_id ");
		queryBuffer.append("and sad.call_number = ssd.CALL_NUMBER ");
		queryBuffer.append("and upper(sad.ENABLED) = 'Y' ");
		queryBuffer.append("and upper(ssd.COMM_CHANNEL) = 'CALL' ");
		queryBuffer.append("and ((ssd.CALL_STATUS is null) OR ");
		queryBuffer.append(" (upper(ssd.call_status) != 'COMPLETED' AND UPPER(ssd.call_status) != 'FAILED' ");
		queryBuffer.append("  AND UPPER(ssd.call_status) != 'NO-ANSWER' AND UPPER(ssd.call_status) != 'BUSY')) ");

		logger.info("SRSLAAlertStatus Check [" + queryBuffer + "]");

		StringBuffer updateBuffer = null;

		DBUtil dbUtil = null;
		ResultSet rss = null;

		String status = "";

		try {

			dbUtil = new DBUtil();

			apiConfig = Configurations.getCommunicationAPIConfig();
			maps.put("ACCOUNT_SID", apiConfig.getCallAccountSID());
			maps.put("AUTH_TOKEN", apiConfig.getAuthToken());
			maps.put("check", "true");

			rss = dbUtil.executePreparedStatment(queryBuffer.toString());

			while (rss.next()) {

				maps.put("sid", rss.getString("SID"));
				lmap = MakeCall.CheckCallStatus(maps);

				if (lmap != null) {

					status = lmap.get("status");

					updateBuffer = new StringBuffer();
					updateBuffer.append("update sr_sla_alert_status_dtls ");
					updateBuffer.append("set CALL_STATUS = '" + status + "', CALL_PROCESS_STATUS = 'true' ");
					updateBuffer.append("where comm_id =  " + rss.getString("comm_id"));

					logger.info("SRSLAAlertStatus update [" + updateBuffer + "]");

					dbUtil.executeUpdate(updateBuffer.toString());
				}
			}

		} catch (Exception e) {

			logger.error("Exception in updateSLAAlertStatus method of ReadSplunkBean : " + e);
		} finally {

			dbUtil.closeConnection(rss);
		}
	}
}
