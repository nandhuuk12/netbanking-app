package com.myalert.biz;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import com.myalert.DAOImpl.FailOverDAOImpl;
import com.myalert.DAOImpl.GmailAlertDAOImpl;
import com.myalert.model.AlteryxIntervals;
import com.myalert.model.DBRegion;
import com.myalert.model.FailOverFunction;
import com.myalert.model.Message;
import com.myalert.model.MessageAlertLookup;
import com.myalert.model.Region;
import com.myalert.services.GmailClient;
import com.myalert.utils.Configurations;
import com.myalert.utils.MyAlertBizConstants;
import com.myalert.utils.MyAlertDBConstants;
import com.myalert.utils.ServiceNowIntegrator;
import com.myalert.utils.Utility;

@Service
public class GmailAlertBizManagerImpl extends MyAlertDBConstants {

    GmailAlertDAOImpl gmailAlertDAO = new GmailAlertDAOImpl();
    ServiceNowIntegrator serviceNowIntegrator = new ServiceNowIntegrator();

    private final static Logger logger = Logger.getLogger(GmailAlertBizManagerImpl.class);

    public void processGmailAlertData() {

        Map<String,String> mapConfig = Configurations.GetConfig();
        String snowHost,snowUsr,snowPwd,snowIncidentUrl,timeZone,callerId;

        try {
            snowHost = mapConfig.get("snow_mulesoft_incident_host");
            snowUsr = mapConfig.get("snowUser");
            snowPwd = mapConfig.get("snowPwd");
            snowIncidentUrl = mapConfig.get("snow_mulesoft_incident_create");
            timeZone = mapConfig.get("snowTimeZone");
            callerId = mapConfig.get("callerId");


            List<String> messageList = GmailClient.GmailClientAPI();
            List<Message> messages = gmailAlertDAO.getAllMessageAlerts();
            if (messageList.size() > 0 && messages.size() > 0) {
                messageList.removeIf(msg -> messages.stream().anyMatch(dbmsg -> dbmsg.getAlertDescription().replace("\\", "\\\\").equalsIgnoreCase(msg.replace("\\", "\\\\"))));
            }
            gmailAlertDAO.insertMessageData(messageList);

            List<FailOverFunction> failOverFunctionList = FailOverDAOImpl.getFailOverConfig();
            Optional<String> enabled = FailOverDAOImpl.getEnabledStatus("Incident Creation",failOverFunctionList);
            if (enabled.isPresent() && enabled.get().equalsIgnoreCase("Y")) {
                List<Message> messageListFromDB = gmailAlertDAO.getMessageAlertDetails();

                List<String> alertIdList = new ArrayList<>();

                if (messageListFromDB.size() > 0) {
                    messageListFromDB.forEach(message -> {
                        try {
                            List<MessageAlertLookup> messageAlertLookupList = gmailAlertDAO.getMessageAlertLookupDetails(message.getAlertTypeId());
                            if (messageAlertLookupList.size() > 0) {
                                MessageAlertLookup messageAlertLookup = messageAlertLookupList.stream().findFirst().get();
                                int responseCode = serviceNowIntegrator.createIncident(snowHost, snowUsr, snowPwd, snowIncidentUrl, callerId, message.getAlertDescription(), messageAlertLookup.getServiceOffering(), messageAlertLookup.getAssignmentGroup(),messageAlertLookup.getUrgency(),messageAlertLookup.getImpact());
                                if (responseCode == MyAlertBizConstants.SUCCESS_CODE) {
                                    alertIdList.add(message.getAlertId());
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });

                }

                if (alertIdList.size() > 0) {
                    gmailAlertDAO.updateIncidentCreationStatus(alertIdList, timeZone);
                }

                checkForJobRunAndCreateDefaultIncident(snowHost, snowUsr, snowPwd, snowIncidentUrl, callerId);
            }
        }
        catch (Exception e){
            logger.error(e);
        }


    }

    private void checkForJobRunAndCreateDefaultIncident(String host,String user,String password,String url,String callerId) throws Exception {

        List<AlteryxIntervals> alteryxIntervals = gmailAlertDAO.getRegionSpecificIntervals();

        if (!alteryxIntervals.isEmpty()) {

            Optional<AlteryxIntervals> optionalEMEAInterval = alteryxIntervals.stream()
                    .filter(interval -> interval.getRegion().equalsIgnoreCase(DBRegion.EMEA_JOB_CHECK_DB.toString()))
                    .findFirst();

            Optional<AlteryxIntervals> optionalNALAInterval = alteryxIntervals.stream()
                    .filter(interval -> interval.getRegion().equalsIgnoreCase(DBRegion.NALA_JOB_CHECK_DB.toString()))
                    .findFirst();

            Optional<AlteryxIntervals> optionalAPACInterval = alteryxIntervals.stream()
                    .filter(interval -> interval.getRegion().equalsIgnoreCase(DBRegion.APAC_JOB_CHECK_DB.toString()))
                    .findFirst();

            Optional<AlteryxIntervals> optionalAPAC2Interval = alteryxIntervals.stream()
                    .filter(interval -> interval.getRegion().equalsIgnoreCase(DBRegion.APAC2_JOB_CHECK_DB.toString()))
                    .findFirst();

            Optional<AlteryxIntervals> optionalEMEASUNInterval = alteryxIntervals.stream()
                    .filter(interval -> interval.getRegion().equalsIgnoreCase(DBRegion.EMEA_SUN_JOB_CHECK_DB.toString()))
                    .findFirst();


            if (Utility.isTodayWeekDay()) {

                if (Utility.isJobScheduledTimeFallsUnderEMEARegion()
                        && optionalEMEAInterval.isPresent()
                        && !gmailAlertDAO.isAlertPresent(optionalEMEAInterval.get().getStartTime(), optionalEMEAInterval.get().getEndTime())) {
                    createIncident(host, user, password, url, callerId, Region.EMEA.toString());
                }

                if (Utility.isJobScheduledTimeFallsUnderNALARegion()
                        && optionalNALAInterval.isPresent()
                        && !gmailAlertDAO.isAlertPresent(optionalNALAInterval.get().getStartTime(), optionalNALAInterval.get().getEndTime())){
                    createIncident(host, user, password, url, callerId, Region.NALA.toString());

                }

                if (Utility.isJobScheduledTimeFallsUnderAPACRegion()
                        && optionalAPACInterval.isPresent()
                        && !gmailAlertDAO.isAlertPresent(optionalAPACInterval.get().getStartTime(), optionalAPACInterval.get().getEndTime())) {
                    createIncident(host, user, password, url, callerId, Region.APAC.toString());

                }

                if (Utility.isJobScheduledTimeFallsUnderAPAC2Region()
                        && optionalAPAC2Interval.isPresent()
                        && !gmailAlertDAO.isAlertPresent(optionalAPAC2Interval.get().getStartTime(), optionalAPAC2Interval.get().getEndTime())) {
                    createIncident(host, user, password, url, callerId, Region.APAC2.toString());
                }
            }


            if (Utility.isTodaySunday()
                    && Utility.isSundayJobScheduledTimeFallsUnderEMEARegion()
                    && optionalEMEASUNInterval.isPresent()
                    && !gmailAlertDAO.isAlertPresent(optionalEMEASUNInterval.get().getStartTime(), optionalEMEASUNInterval.get().getEndTime())) {
                createIncident(host, user, password, url, callerId, Region.ALL.toString());
            }
        }
    }

    private void createIncident(String host,String user,String password,String url,String callerId,String region) throws Exception {
        List<MessageAlertLookup> messageAlertLookupLists = gmailAlertDAO.getMessageAlertLookupDetails("1");
        String desc = gmailAlertDAO.getRegionDescription(region);
        if (desc != null && messageAlertLookupLists.size() > 0) {
            MessageAlertLookup messageAlertLookup = messageAlertLookupLists.stream().findFirst().get();
            int responseCode = serviceNowIntegrator.createIncident(host, user, password, url, callerId, desc, messageAlertLookup.getServiceOffering(), messageAlertLookup.getAssignmentGroup(),messageAlertLookup.getUrgency(),messageAlertLookup.getImpact());
            if (responseCode == MyAlertBizConstants.SUCCESS_CODE) {
                gmailAlertDAO.insertDefaultAlertLog(region);
            }
        }
    }

}
