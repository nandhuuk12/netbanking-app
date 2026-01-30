package com.myalert.DAOImpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.stereotype.Component;

import com.myalert.model.HeighPriorityAlertMember;
import com.myalert.model.Incident;
import com.myalert.model.TeamsChannelMessageStatus;
import com.myalert.utils.Configurations;
import com.myalert.utils.DBUtil;
import com.myalert.utils.Utility;


@ComponentScan
@Component
public class TeamsChannelStatusDAOImpl {

    private final static Logger logger = Logger.getLogger(TeamsChannelStatusDAOImpl.class);
    private static final String  TEAMS_CHANNEL_STATUS_QUERY= "insert into myalertbot.teams_channel_communication_status (incident_id,assignment_group,message,webhook_link,created_time,feature,alertId) VALUES (?,?,?,?,?,?,?)";
    private static final String  TEAMS_CHANNEL_P1_STATUS_QUERY= "insert into teams_channel_high_priority_comm_status (incident_id,assignment_group,message,webhook_link,created_time,feature,alertId) VALUES (?,?,?,?,?,?,?)";
    private static final String  TEAMS_CHANNEL_STATUS_COMMENTS_QUERY= "insert into myalertbot.teams_channel_communication_comments_status (assignment_group,message,webhook_link,created_time,feature,rule_days) VALUES (?,?,?,?,?,?)";


    public void insertChannelStatus(List<TeamsChannelMessageStatus> messageStatusList) {
        Map<String,String> mapConfig;
        mapConfig = Configurations.GetConfig();
        String timeZone = mapConfig.get("snowTimeZone");

        DBUtil dbUtil = new DBUtil();
        Connection connection = dbUtil.getConnection();
        try {
            try (PreparedStatement statement = connection.prepareStatement(TEAMS_CHANNEL_STATUS_QUERY)) {
                String currentTime = Utility.getCurrentDatetime(timeZone);
                messageStatusList.forEach(status -> {
                    try {
                        statement.setString(1, status.getIncident_id());
                        statement.setString(2, status.getAssignmentGroup());
                        statement.setString(3, status.getMessage());
                        statement.setString(4, status.getLink());
                        statement.setString(5, currentTime);
                        statement.setString(6, status.getFeature());
                        statement.setLong(7, status.getAlertId());
                        statement.addBatch();
                    } catch (Exception ignored) {
                    }
                });
                dbUtil.executeBatch(statement, connection);
            }
        } catch (Exception e) {
            logger.error(MessageFormat.format("Exception in inserting teams channel status details: {0}", e));
        }
    }

    public void insertHighPriorityChannelStatus(List<TeamsChannelMessageStatus> messageStatusList) {
        Map<String,String> mapConfig;
        mapConfig = Configurations.GetConfig();
        String timeZone = mapConfig.get("snowTimeZone");

        DBUtil dbUtil = new DBUtil();
        Connection connection = dbUtil.getConnection();
        try {
            try (PreparedStatement statement = connection.prepareStatement(TEAMS_CHANNEL_P1_STATUS_QUERY)) {
                String currentTime = Utility.getCurrentDatetime(timeZone);
                messageStatusList.forEach(status -> {
                    try {
                        statement.setString(1, status.getIncident_id());
                        statement.setString(2, status.getAssignmentGroup());
                        statement.setString(3, status.getMessage());
                        statement.setString(4, status.getLink());
                        statement.setString(5, currentTime);
                        statement.setString(6, status.getFeature());
                        statement.setLong(7, status.getAlertId());
                        statement.addBatch();
                    } catch (Exception ignored) {
                    }
                });
                dbUtil.executeBatch(statement, connection);
            }
        } catch (Exception e) {
            logger.error(MessageFormat.format("Exception in insertHighPriorityChannelStatus details: {0}", e));
        }
    }

public static boolean isExistingAlertPresentCommentsAlerting(String feature,String assGrp,String message, Integer ruleNumber, String currentDate){
        return isExistingAlertPresentCommentsAlert(feature,assGrp,message, ruleNumber, currentDate);
}

public static boolean isExistingAlertPresentCommentsAlert(String feature , String assGrp, String message, Integer ruleNumber, String currentDate){
    DBUtil dbUtil = null;
    ResultSet rs = null;
    StringBuilder builder = new StringBuilder();

    try{
        dbUtil = new DBUtil();

        builder.append("select created_time ");
        builder.append("from teams_channel_communication_comments_status ");
        builder.append("where assignment_group = '").append(assGrp).append("'");
//        builder.append(" and message = '").append(message).append("'");
        builder.append(" and feature =  '").append(feature).append("'");
        builder.append(" and created_time =  '").append(currentDate).append("'");
//        if (slaFlag){
        builder.append(" and rule_days = ").append(ruleNumber);

//        }

        rs = dbUtil.executePreparedStatment(builder.toString());
        if(rs.next()){
            		return true;

        }
    }catch(Exception e){
        logger.error("Exception in isExistingAlertPresentCommentsAlert method of TeamsChannelStatsDaoImpl : "+ e);
    }finally{
        assert dbUtil != null;
        dbUtil.closeConnection(rs);
    }
    return false;
}

public static boolean isExistingAlertPresent(String feature,String incidentId,String message, String tableName){
        return isExistingAlertPresent(feature,incidentId,message,0,false, tableName);
}
    public static boolean isExistingAlertPresent(String feature , String incidentId,String message,long alertId,boolean slaFlag, String tableName){
        DBUtil dbUtil = null;
        ResultSet rs = null;
        StringBuilder builder = new StringBuilder();

        try{
            dbUtil = new DBUtil();

            builder.append("select created_time ");
            builder.append("from " + tableName + " ");
            builder.append(" where incident_id = '").append(incidentId).append("'");
            builder.append(" and message = '").append(message).append("'");
            builder.append(" and feature =  '").append(feature).append("'");
            if (slaFlag){
                builder.append(" and alertId =").append(alertId);
            }
            builder.append(" order by created_time desc");
            logger.debug("isExistingAlertPresent === " + builder.toString());
            rs = dbUtil.executePreparedStatment(builder.toString());
            if(rs.next()){
                String createdTime = rs.getString("created_time");
                String incidentLoggedTime = getCurrentLoggedAtTime(incidentId);
                if (createdTime!= null  && incidentLoggedTime!= null) {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Date createdDateTime = sdf.parse(createdTime);
                    Date currentLoggedAt = sdf.parse(incidentLoggedTime);
                    return createdDateTime.after(currentLoggedAt);
                }
            }
        }catch(Exception e){
            logger.error("Exception in isExistingAlertPresent method of TeamsChannelStatsDaoImpl : "+ e);
        }finally{
            assert dbUtil != null;
            dbUtil.closeConnection(rs);
        }
        return false;
    }

    public static String getCurrentLoggedAtTime(String incidentId){
        DBUtil dbUtil = null;
        ResultSet rs = null;
        StringBuilder builder = new StringBuilder();

        try{
            dbUtil = new DBUtil();
            builder.append("select logged_at ");
            builder.append("from incidentlog ");
            builder.append("where INCIDENT_ID = '").append(incidentId).append("'");

            rs = dbUtil.executePreparedStatment(builder.toString());
            if(rs.next()){
                return rs.getString("logged_at");
            }
        }catch(Exception e){
            logger.error("Exception in getCurrentLoggedAtTime method of TeamsChannelStatsDaoImpl : "+ e);
        }finally{
            assert dbUtil != null;
            dbUtil.closeConnection(rs);
        }
        return null;
    }
	public static boolean checkAlertEntry(List<Incident> incidents, int ruleNumber) {
		 DBUtil dbUtil = null;
	        ResultSet rs = null;
	        StringBuilder builder = new StringBuilder();
	        Incident incident =incidents.get(0);
	        try{
	            dbUtil = new DBUtil();

	            builder.append("select incident_id ");
	            builder.append("from teams_channel_communication_status ");
	            builder.append("where incident_id = '").append(incident.getNumber()).append("'");
	            builder.append(" and feature =  '").append("CU").append("'");
	            builder.append(" and assignment_group =  '").append(incident.getAssignedGroup()).append("'");
	            builder.append(" and alertId =").append(ruleNumber);
	            System.out.println(builder);
	            rs = dbUtil.executePreparedStatment(builder.toString());
	            if(rs.next()){
					return true;
				}
	        }catch(Exception e){
	            logger.error("Exception in checkAlertEntry method of TeamsChannelStatsDaoImpl : "+ e);
	        }finally{
	            assert dbUtil != null;
	            dbUtil.closeConnection(rs);
	        }
	        return false;

	}
//samiksha commentUpdate
	public void insertChannelStatusCommentAlert(List<TeamsChannelMessageStatus> messageStatusList, String currentDate) {
        Map<String,String> mapConfig;
        mapConfig = Configurations.GetConfig();
        String timeZone = mapConfig.get("snowTimeZone");

        DBUtil dbUtil = new DBUtil();
        Connection connection = dbUtil.getConnection();
        try {
            try (PreparedStatement statement = connection.prepareStatement(TEAMS_CHANNEL_STATUS_COMMENTS_QUERY)) {
//                String currentTime = Utility.getCurrentDatetime(timeZone);
                messageStatusList.forEach(status -> {
                    try {
                        statement.setString(1, status.getAssignmentGroup());
                        statement.setString(2, status.getMessage());
                        statement.setString(3, status.getLink());
                        statement.setString(4, currentDate);
                        statement.setString(5, status.getFeature());
                        statement.setLong(6, status.getAlertId());

                        statement.addBatch();
                    } catch (Exception ignored) {
                    }
                });
                dbUtil.executeBatch(statement, connection);
            }
        } catch (Exception e) {
            logger.error(MessageFormat.format("Exception in inserting teams channel comment status details: {0}", e));
        }
    }


    public static Map<String, String> getHeighPriorityAlertMemberDetails(String assignedGroup){
        DBUtil dbUtil = null;
        ResultSet rs = null;
        Map<String, String> values = null;

        try{
            dbUtil = new DBUtil();

            String query = "SELECT assgn_grp_dtl, member_name, member_phone FROM heigh_priority_alert_members "
            		+ "where assgn_grp_dtl='"+assignedGroup+"';";

            rs = dbUtil.executePreparedStatment(query);
            if(rs.next()){
            	values = new HashMap<>();
                String assgn_grp_dtl = rs.getString("assgn_grp_dtl");
                String member_name = rs.getString("member_name");
                String member_phone = rs.getString("member_phone");

                values.put("assgn_grp_dtl", assgn_grp_dtl);
                values.put("member_name", member_name);
                values.put("member_phone", member_phone);

            }
        }catch(Exception e){
            logger.error("Exception in getHeighPriorityAlertMemberDetails method of TeamsChannelStatsDaoImpl : "+ e);
        }finally{
            assert dbUtil != null;
            dbUtil.closeConnection(rs);
        }
        return values;
    }

    public static List<HeighPriorityAlertMember> getHeighPriorityAlertMemberDetailsSMS(String domainName){
        DBUtil dbUtil = null;
        ResultSet rs = null;
        //Map<String, String> values = null;
        List<HeighPriorityAlertMember> memberList = null;

        try{
            dbUtil = new DBUtil();
            logger.debug("Inside getHeighPriorityAlertMemberDetailsSMS");
            String query = "SELECT member_name, member_phone, domain FROM heigh_priority_members where domain in ('" + domainName + "','ALL')";

            rs = dbUtil.executePreparedStatment(query);
            //values = new HashMap<>();
            memberList = new ArrayList<>();
            while(rs.next()){
            	HeighPriorityAlertMember alertMember = new HeighPriorityAlertMember();
                String memberName = rs.getString("member_name");
                String memberPhone = rs.getString("member_phone");
                String memberDomain = rs.getString("domain");
                alertMember.setMemberName(memberName);
                alertMember.setMemberDomain(memberDomain);
                alertMember.setMemberNumber(memberPhone);
                memberList.add(alertMember);
                //values.put(member_name, member_phone);
            }
            logger.debug("End getHeighPriorityAlertMemberDetailsSMS");
        }catch(Exception e){
            logger.error("Exception in getHeighPriorityAlertMemberDetails method of TeamsChannelStatsDaoImpl : "+ e);
        }finally{
            assert dbUtil != null;
            dbUtil.closeConnection(rs);
        }
        return memberList;
    }
}
