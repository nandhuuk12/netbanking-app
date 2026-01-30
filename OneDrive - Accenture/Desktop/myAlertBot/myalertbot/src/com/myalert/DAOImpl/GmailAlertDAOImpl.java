package com.myalert.DAOImpl;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Component;

import com.myalert.model.AlteryxIntervals;
import com.myalert.model.Message;
import com.myalert.model.MessageAlertLookup;
import com.myalert.utils.Configurations;
import com.myalert.utils.DBUtil;
import com.myalert.utils.Utility;

import lombok.Builder;

@Component
public class GmailAlertDAOImpl {
    private final static Logger logger = Logger.getLogger(GmailAlertDAOImpl.class);

    public void insertMessageData(List<String> messagesList){

        DBUtil dbUtil = null;

        Statement statement;

        String insertqry;

        Map<String, String> mapConfig;

        try{
            mapConfig = Configurations.GetConfig();
            String timeZone = mapConfig.get("snowTimeZone");

            if(messagesList.size() > 0){

                dbUtil = new DBUtil();
                statement = dbUtil.getStatement();

                if(statement !=null){

                    for(String message : messagesList){
                        String alertId = "ALT-" + UUID.randomUUID() + "";
                        String currentTime = Utility.getCurrentDatetime(timeZone);
                        String alert_type_id = "1";
                        String alertMessage = message.replace("\\", "\\\\");

                        String errorCount = message.substring(message.length() - 8).substring(0,1);

                        if (Integer.parseInt(errorCount) >0) {

                            insertqry = "INSERT INTO gmail_alert_log(alert_id,alert_type_id,alert_description,logged_at,updated_at,incident_eligible,incident_created" + ") VALUES('"
                                    + alertId + "','"
                                    + alert_type_id + "','"
                                    + alertMessage + "','"
                                    + currentTime + "','"
                                    + currentTime + "','"
                                    + "Y" + "','"
                                    + "N')";

                        }else {
                            insertqry = "INSERT INTO gmail_alert_log(alert_id,alert_type_id,alert_description,logged_at,updated_at,incident_eligible,incident_created" + ") VALUES('"
                                    + alertId + "','"
                                    + alert_type_id + "','"
                                    + alertMessage + "','"
                                    + currentTime + "','"
                                    + currentTime + "','"
                                    + "N" + "','"
                                    + "N')";
                        }

                        statement.addBatch(insertqry);

                    }

                    statement.executeBatch();

                }
            }

        }catch(Exception e){

            logger.error("Exception in insertMessageData  : "+ e);
        }finally{

            if (dbUtil!=null) {
                dbUtil.closeConnection(null);
            }
        }
    }


    public List<Message> getMessageAlertDetails(){

        List<Message> messageList = null;

        DBUtil dbUtil = null;
        ResultSet rss = null;

        final String incidentQry = "select alert_id, alert_type_id,alert_description,logged_at ,updated_at,incident_eligible, incident_created "
                + "from gmail_alert_log where incident_eligible='Y' and incident_created='N'";

        try{

            dbUtil = new DBUtil();
            messageList = new ArrayList<>();

            rss  = dbUtil.executePreparedStatment(incidentQry);

            while(rss.next()){

                 messageList.add(Message.builder().alertId(rss.getString("alert_id"))
                        .alertTypeId(rss.getString("alert_type_id"))
                        .alertDescription(rss.getString("alert_description"))
                        .loggedAt(rss.getString("logged_at"))
                        .updatedAt(rss.getString("updated_at"))
                        .incidentEligible(rss.getString("incident_eligible"))
                        .incidentCreated(rss.getString("incident_created"))
                        .build());
            }

        }catch(Exception e){

            logger.error("Exception in getMessageDetails method of GmailAlertDAOImpl : "+ e);
        }finally{

            assert dbUtil != null;
            dbUtil.closeConnection(rss);
        }

        return messageList;
    }

    public void updateIncidentCreationStatus(List<String> alertIdList, String timeZone){

        DBUtil dbUtil;

        Statement statement;

        String updateQuery, currentTime;

        try{
            if(alertIdList.size() > 0){

                dbUtil = new DBUtil();
                statement = dbUtil.getStatement();
                currentTime = Utility.getCurrentDatetime(timeZone);

                if(statement !=null){

                    for(String alertId : alertIdList){

                        updateQuery = "update gmail_alert_log  SET incident_created = 'Y',updated_at='"+currentTime+"' where alert_id ='" + alertId + "'";

                        statement.addBatch(updateQuery);

                    }
                }
                assert statement != null;
                statement.executeBatch();
            }

        }catch(Exception e){

            logger.error("Exception in updateIncidentCreationStatus method of GmailDAOImpl : "+ e);
        }

    }

    public List<MessageAlertLookup> getMessageAlertLookupDetails(String alertTypeId){

        List<MessageAlertLookup> messageList = null;

        DBUtil dbUtil = null;
        ResultSet rss = null;

        final String incidentQry = "select lookup_id, alert_type_id,alert_description,assignment_grp ,priority,service_offering, service ,urgency,impact "
                + " from gmail_alert_look_up where alert_type_id='"+alertTypeId+"'";

        try{

            dbUtil = new DBUtil();
            messageList = new ArrayList<>();

            rss  = dbUtil.executePreparedStatment(incidentQry);

            while(rss.next()){

                messageList.add(MessageAlertLookup.builder().lookupId(rss.getString("lookup_id"))
                        .alertTypeId(rss.getString("alert_type_id"))
                        .alertDescription(rss.getString("alert_description"))
                        .assignmentGroup(rss.getString("assignment_grp"))
                        .priority(rss.getString("priority"))
                        .serviceOffering(rss.getString("service_offering"))
                        .service(rss.getString("service"))
                        .urgency(rss.getString("urgency"))
                        .impact(rss.getString("impact"))
                        .build());
            }

        }catch(Exception e){

            logger.error("Exception in getMessageAlertLookupDetails method of GmailAlertDAOImpl : "+ e);
        }finally{

            assert dbUtil != null;
            dbUtil.closeConnection(rss);
        }

        return messageList;
    }

    public List<Message> getAllMessageAlerts(){

        List<Message> messageList = null;

        DBUtil dbUtil = null;
        ResultSet rss = null;

        final String incidentQry = "select alert_id, alert_type_id,alert_description,logged_at ,updated_at,incident_eligible, incident_created from gmail_alert_log";

        try{

            dbUtil = new DBUtil();
            messageList = new ArrayList<>();

            rss  = dbUtil.executePreparedStatment(incidentQry);

            while(rss.next()){

                messageList.add(Message.builder().alertId(rss.getString("alert_id"))
                        .alertTypeId(rss.getString("alert_type_id"))
                        .alertDescription(rss.getString("alert_description"))
                        .loggedAt(rss.getString("logged_at"))
                        .updatedAt(rss.getString("updated_at"))
                        .incidentEligible(rss.getString("incident_eligible"))
                        .incidentCreated(rss.getString("incident_created"))
                        .build());
            }

        }catch(Exception e){

            logger.error("Exception in getMessageDetails method of GmailAlertDAOImpl : "+ e);
        }finally{

            assert dbUtil != null;
            dbUtil.closeConnection(rss);
        }

        return messageList;
    }


    public boolean isAlertPresent(String startTime,String endTime){

        DBUtil dbUtil = null;
        ResultSet rss = null;

        String date = Utility.getCurrentDate();
        startTime = date + " " + startTime;
        endTime = date +" "+ endTime;


        final String alertQuery = "select * from gmail_alert_log where logged_at between '"+startTime+"' and '"+endTime+"'";

        try{
            dbUtil = new DBUtil();
            rss  = dbUtil.executePreparedStatment(alertQuery);

            while(rss.next()){
                return Boolean.TRUE;
            }
        }catch(Exception e){
            logger.error("Exception in getting alerts : "+ e);
        }finally{
            assert dbUtil != null;
            dbUtil.closeConnection(rss);
        }

        return false;
    }

    public boolean isRegionSpecificIntervalMatched(String region,String currentTime){

        DBUtil dbUtil = null;
        ResultSet rss = null;

        final String alertQuery = "select * from alteryx_job_schedule where region ='"+region+"' and '"+currentTime+"' between job_start_time and job_end_time";

        try{
            dbUtil = new DBUtil();
            rss  = dbUtil.executePreparedStatment(alertQuery);

            while(rss.next()){
                return Boolean.TRUE;
            }
        }catch(Exception e){
            logger.error("Exception in region specific interval Matched alerts : "+ e);
        }finally{
            assert dbUtil != null;
            dbUtil.closeConnection(rss);
        }

        return false;
    }

    public List<AlteryxIntervals> getRegionSpecificIntervals(){

        DBUtil dbUtil = null;
        ResultSet rss = null;
        List<AlteryxIntervals> alteryxIntervalsList = new ArrayList<>();

        final String alertQuery = "select * from alteryx_job_schedule";

        try{
            dbUtil = new DBUtil();
            rss  = dbUtil.executePreparedStatment(alertQuery);
            while(rss.next()){
                alteryxIntervalsList.add(AlteryxIntervals.builder()
                        .region(rss.getString("region"))
                        .startTime(rss.getString("job_start_time"))
                        .endTime(rss.getString("job_end_time"))
                        .build());
            }
        }catch(Exception e){
            logger.error("Exception in getting region specific interval alerts : "+ e);
        }finally{
            assert dbUtil != null;
            dbUtil.closeConnection(rss);
        }

        return alteryxIntervalsList;
    }


    public String getRegionDescription(String regionName){

        DBUtil dbUtil = null;
        ResultSet rss = null;

        final String alertQuery = "select description from gmail_default_alert where region = '"+regionName+"'";

        try{
            dbUtil = new DBUtil();
            rss  = dbUtil.executePreparedStatment(alertQuery);

            while(rss.next()){
                return rss.getString("description");
            }
        }catch(Exception e){
            logger.error("Exception in getting default alerts : "+ e);
        }finally{
            assert dbUtil != null;
            dbUtil.closeConnection(rss);
        }

        return null;
    }

    public void insertDefaultAlertLog(String region){

        DBUtil dbUtil = null;

        Statement statement;

        String insertqry;

        Map<String, String> mapConfig;

        try{
            mapConfig = Configurations.GetConfig();
            String timeZone = mapConfig.get("snowTimeZone");
            dbUtil = new DBUtil();
            statement = dbUtil.getStatement();

            if(statement !=null){
                String currentTime = Utility.getCurrentDatetime(timeZone);
                insertqry = "INSERT INTO gmail_default_alert_log(region,logged_at,incident_created" + ") VALUES('"
                        + region + "','"
                        + currentTime + "','"
                        + "Y')";
                statement.addBatch(insertqry);
            }
            assert statement != null;
            statement.executeBatch();
        }catch(Exception e){
            logger.error("Exception in insertDefaultAlertLog  : "+ e);
        }finally{
            if (dbUtil!=null) {
                dbUtil.closeConnection(null);
            }
        }
    }
}
