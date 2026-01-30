package com.myalert.utils;

import java.util.HashMap;
import java.util.Map;

import com.myalert.model.CommunicationAPIConfig;

public abstract class MyAlertBizConstants {

	public final String SUBJECT="Subject:";
	public final String descriptionKey = "subject";
	public final String UTF_8="UTF-8";
	public final String DURATION = "duration";
    public final String COMPLETED = "completed";
    public final String STATUS = "status";
	public final String CALL = "call";
	public final String SMS = "sms";
	public final String BOTH = "both";
	public final static String DEFAULT = "default";
	public final static String DELIMITER = "_";
	public final static String LIST_NAME="list";
	public final static String MAP_NAME="map";
	public final static int SUCCESS_CODE = 200;
	public final static String YES="Y";
	public final static String NO="N";
	public final static String BASIC_AUTO_ASSIGNMENT = "basic";
	public final static String LOAD_BASED_ASSIGNMENT = "workLoad";
	public final static String CRITICAL_LIST = "critical_list";
	public final static String SHIFT_LIST = "shift_list";
	public final static String P1 = "1";
	public final static String P2 = "2";
	public final static String P3 = "3";
	public final static String P4 = "4";
	public final static String P5 = "5";
	public final static String BASIC_ASSIGNMENT_CLASS="com.myalert.biz.AutoAssignmentBizManagerImpl";
	public final static String LOAD_BALANCED_ASSIGNMENT_CLASS="com.myalert.biz.LoadBalancedAssignmentBizManagerImpl";
	public final static int LEVEL_1 = 1;
	public final static String SUCCESS = "Success";
	public final static String FAILED = "Failed";
	public static final Integer CHECK_INCIDENT_UPDATE_AND_ALERT_IF_NO_UPDATE = 1;
	public static final Integer PROCESS_ESCALATION_MATRIX_IF_CALL_NOT_ANSWERED = 2;
	public static final Integer CHECK_INCIDENT_UPDATE_AND_REASSIGN_TO_NEXT_RESOURCE_AND_ALERT = 3;
	public static final Integer PROCESS_ESCALATION_MATRIX_IF_CALL_NOT_ANSWERED_BY_NEXT_RESOURCE = 4;
	public static final Integer CHECK_INCIDENT_UPDATE_AND_REASSIGN_TO_ESCALATION_AND_ALERT = 5;
	public final static String AUTO_ASSIGNMENT_USER="SIPSNU1M";
	public final static String SAP_BASD_ASSIGNMENT_GROUP = "DIA SAP L1 Team SC-BAS-Solution Maintenance";
	public final static String YET_TO_UPDATE = "YET_TO_UPDATE";
	public final static String NOT_INITIATED ="NOT_INITIATED";
	public final static String EMAIL_PROCESSED = "email_processed";
	public final static String CALL_PROCESSED = "call_processed";
	public final static String SMS_PROCESSED = "sms_processed";
	public final static String TEAMS_PROCESSED = "teams_channel_processed";
	public final static String SNOW_PROCESSED = "servicenow_processed";
	public final static String REPLACEMENT_ASSIGNMENT_GROUP = "DIA SAP L1 Team SC-BAS-Solution Maintenance";
	public final static String TRUE = "true";
    //samiksha : added new constants for comment updates

	public static final Integer CALL_ALERT_FOR_HIGH_PRIORITY = 1;
	public static final Integer CALL_ALERT_FOR_ALL_PRIORITY = 2;
	public static final Integer SMS_ALERT_FOR_HIGH_PRIORITY = 3;
	public static final Integer SMS_ALERT_FOR_ALL_PRIORITY = 4;
	public static final Integer TEAMS_NOTIFICATION_FOR_HIGH_PRIORITY = 5;
	public static final Integer TEAMS_NOTIFICATION_FOR_LOW_PRIORITY = 6;

	public static Map<String,String> getCommMap(){
		Map<String, String> commConfig = new HashMap<>();
		CommunicationAPIConfig apiConfig;
		apiConfig = Configurations.getCommunicationAPIConfig();
		commConfig.put("ACCOUNT_SID", apiConfig.getCallAccountSID());
		commConfig.put("AUTH_TOKEN", apiConfig.getAuthToken());
		commConfig.put("from_number", apiConfig.getCallFromNumber());
		commConfig.put("callurl",apiConfig.getCallUrl());
		commConfig.put("callstatus", "true");
		commConfig.put("ACCOUNT_SID_SMS", apiConfig.getCallAccountSID());
		commConfig.put("AUTH_TOKEN_SMS", apiConfig.getAuthToken());
		commConfig.put("from_number_SMS", apiConfig.getCallFromNumber());
		return commConfig;
	}

}
