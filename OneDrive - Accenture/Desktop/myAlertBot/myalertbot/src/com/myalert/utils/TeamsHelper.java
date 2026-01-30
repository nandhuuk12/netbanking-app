package com.myalert.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.http.HttpStatus;
import org.apache.log4j.Logger;

import com.myalert.DAOImpl.AssignmentGroupDAOImpl;
import com.myalert.DAOImpl.TeamsChannelStatusDAOImpl;
import com.myalert.model.Incident;
import com.myalert.model.TeamsChannelMessageStatus;

public class TeamsHelper {

    private final static Logger logger = Logger.getLogger(TeamsHelper.class);
    private static final Map<String,String> mapConfig = Configurations.GetConfig();
    private static final String FEATURE_INCIDENT_ASSIGNMENT="IA";

    public void sendTeamsChannelCommunication(String assignee, Incident incident) {

        TeamsIntegrator teamsIntegrator = new TeamsIntegrator();
        AssignmentGroupDAOImpl assignmentGroupDAO = new AssignmentGroupDAOImpl();
        HashMap<String, String> map;
        String channelWebhook;
        String teamsMsg = mapConfig.get("teamsChannelAssignmentMsg");
        teamsMsg = String.format(teamsMsg, assignee, incident.getPriority(), incident.getNumber());
        String message = teamsMsg.replaceAll("[<b></b>]","");
        if (!TeamsChannelStatusDAOImpl.isExistingAlertPresent(FEATURE_INCIDENT_ASSIGNMENT,incident.getNumber(),message,"teams_channel_communication_status")) {
        	map = assignmentGroupDAO.getAccentureTeamsChannelWebhookLink(incident.getAssignedGroup());
            int responseCode = 0;
            channelWebhook = map.get("teams_channel");
            if (channelWebhook != null) {
                try {
                    responseCode = teamsIntegrator.sendMessageToChannel(channelWebhook, teamsMsg);
                } catch (Exception e) {
                    logger.error("Teams Channel Communication failed for the webhook: " + channelWebhook);
                }

                if (responseCode == HttpStatus.SC_OK) {
                    saveTeamsChannelStatus(incident, message, channelWebhook);
                }
            }
            System.out.println("responseCode from Teams" + responseCode);
        }
    }

    private void saveTeamsChannelStatus(Incident incident,String message , String webhookLink){
        TeamsChannelStatusDAOImpl teamsChannelStatusDAO = new TeamsChannelStatusDAOImpl();
        List<TeamsChannelMessageStatus> teamsChannelMessageStatusList = new ArrayList<>();

        TeamsChannelMessageStatus teamsChannelMessageStatus = new TeamsChannelMessageStatus();
        teamsChannelMessageStatus.setAssignmentGroup(incident.getAssignedGroup());
        teamsChannelMessageStatus.setIncident_id(incident.getNumber());
        teamsChannelMessageStatus.setMessage(message);
        teamsChannelMessageStatus.setLink(webhookLink);
        teamsChannelMessageStatus.setFeature(FEATURE_INCIDENT_ASSIGNMENT);
        teamsChannelMessageStatus.setAlertId(1);
        teamsChannelMessageStatusList.add(teamsChannelMessageStatus);
        teamsChannelStatusDAO.insertChannelStatus(teamsChannelMessageStatusList);
    }
}
