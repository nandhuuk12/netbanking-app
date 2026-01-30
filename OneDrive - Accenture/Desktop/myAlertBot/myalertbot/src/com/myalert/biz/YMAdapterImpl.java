package com.myalert.biz;

import java.net.ConnectException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.log4j.Logger;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.stereotype.Service;

import com.google.common.base.Strings;
import com.myalert.DAOImpl.AutoAssignmentDAOImpl;
import com.myalert.DAOImpl.BASDAssignmentGroupReplacementDAOImpl;
import com.myalert.DAOImpl.IncidentDAOImpl;
import com.myalert.DAOImpl.UserAcceptanceDAOImpl;
import com.myalert.connectors.YMRestConnector;
import com.myalert.model.AssignmentMapping;
import com.myalert.model.Incident;
import com.myalert.model.Incidents;
import com.myalert.model.UserAcceptance;
import com.myalert.utils.Configurations;
import com.myalert.utils.MyAlertBizConstants;
import com.myalert.utils.Utility;

@Service
@ComponentScan
@SuppressWarnings("unchecked")
public class YMAdapterImpl extends MyAlertBizConstants {

    private final static Logger logger = Logger.getLogger(YMAdapterImpl.class);

    public void processIncidentNotification(List<Incident> incidents){
        Map<String,String> mapConfig;
        Map<Object,Object> assignmentMap;
        List<AssignmentMapping> mappingList;
        try {
            mapConfig = Configurations.GetConfig();
            String timeZone = mapConfig.get("snowTimeZone");
            DateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

            String currentTime = Utility.getCurrentDatetime(timeZone);
            Date currentDate = dateTimeFormat.parse(currentTime);
            String currentDateStr = dateFormat.format(currentDate);
            assignmentMap = new AutoAssignmentDAOImpl().getAssignmentMapping(currentDateStr);
            mappingList = (List)assignmentMap.get(LIST_NAME);

            List<AssignmentMapping> finalMappingList = mappingList;
            List<Incidents> incidentsList = new ArrayList<>();
            incidents.forEach(incident -> {
                try {
                    if (Utility.isTimeDiffAllowedToTriggerNotification(incident.getLogged_at())){

                        if (incident.getAssignedGroup().equalsIgnoreCase(REPLACEMENT_ASSIGNMENT_GROUP)) {
                            BASDAssignmentGroupReplacementDAOImpl basdAssignmentGroupReplacementDAO = new BASDAssignmentGroupReplacementDAOImpl();
                            String newAssignmentGroup = basdAssignmentGroupReplacementDAO.getReplacementAssignmentGroup(incident.getApplication(),incident.getAssignedGroup());
                            if (!Strings.isNullOrEmpty(newAssignmentGroup)){
                                incident.setAssignedGroup(newAssignmentGroup);
                            }
                        }

                        List<AssignmentMapping> assignmentMappingList = finalMappingList.stream()
                                .filter(y -> y.getAssignmentGroup().equalsIgnoreCase(incident.getAssignedGroup()))
                                .collect(Collectors.toList());

                        if (assignmentMappingList.size() > 0) {
                            Incidents filteredIncident = new Incidents();
                            filteredIncident.setIncidentNumber(incident.getNumber());
                            filteredIncident.setPriority(incident.getPriority());
                            filteredIncident.setAssignmentGroup(incident.getAssignedGroup());
                            filteredIncident.setLogged_at(incident.getLogged_at());
                            List<String> userIdList = assignmentMappingList.stream()
                                    .map(AssignmentMapping::getAssignee)
                                    .collect(Collectors.toList());
                            if (!userIdList.isEmpty()) {
                                filteredIncident.setUserIdList(userIdList);
                            }
                            incidentsList.add(filteredIncident);
                        }

                        IncidentDAOImpl incidentDAO = new IncidentDAOImpl();
                        incidentsList.forEach(z -> {
                            boolean commProcessed = incidentDAO.isCommunicationProcessed(z.getIncidentNumber());
                            if (commProcessed) {
                                incidentsList.remove(z);
                            }
                        });

                        if (incidentsList.size() > 0) {
                            YMRestConnector ymRestConnector = new YMRestConnector();
                            try {
                                ymRestConnector.sendIncidentsToGchatFromYM(incidentsList);
                            }catch (Exception e){
                                if (e instanceof ConnectException){
                                    try {
                                        logger.info("retrying count 1 for incidents" + incidentsList.stream().map(Incidents::getIncidentNumber).collect(Collectors.joining(",")));
                                        ymRestConnector.sendIncidentsToGchatFromYM(incidentsList);
                                    }catch (Exception exception){
                                        if (exception instanceof  ConnectException){
                                            try{
                                                logger.info("retrying count 2 for incidents" + incidentsList.stream().map(Incidents::getIncidentNumber).collect(Collectors.joining(",")));
                                                ymRestConnector.sendIncidentsToGchatFromYM(incidentsList);
                                            }catch (Exception ex){
                                                logger.error("Sending incident Notification to Yellow Messenger failed after retry attempts" + incidentsList.stream().map(Incidents::getIncidentNumber).collect(Collectors.toList()));
                                            }
                                        }else {
                                            logger.error("Sending incident Notification to Yellow Messenger failed " + incidentsList.stream().map(Incidents::getIncidentNumber).collect(Collectors.toList()));
                                        }
                                    }
                                }else {
                                    logger.error("Sending incident Notification to Yellow Messenger failed " + incidentsList.stream().map(Incidents::getIncidentNumber).collect(Collectors.toList()));
                                }
                            }
                            List<Incidents> notificationList = mapIncidentData(incidentsList);
                            incidentDAO.insertGoogleChatIncidentNotification(notificationList);
                        }
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            });
        }catch (Exception e){
            logger.error("Google chat incident notification failed for the incidents " + incidents);
        }
    }

    private List<Incidents> mapIncidentData(List<Incidents> incidentsList){
        List<Incidents> incidents = new ArrayList<>();
        incidentsList.forEach(x -> {
            if (x.getUserIdList().size()>1){
                x.getUserIdList().forEach(y -> {
                    Incidents notificationIncident = new Incidents();
                    notificationIncident.setIncidentNumber(x.getIncidentNumber());
                    notificationIncident.setPriority(x.getPriority());
                    notificationIncident.setAssignmentGroup(x.getAssignmentGroup());
                    notificationIncident.setUserId(y);
                    notificationIncident.setLogged_at(x.getLogged_at());
                    incidents.add(notificationIncident);
                });
            }else {
                Incidents notificationIncident = new Incidents();
                notificationIncident.setIncidentNumber(x.getIncidentNumber());
                notificationIncident.setPriority(x.getPriority());
                notificationIncident.setAssignmentGroup(x.getAssignmentGroup());
                notificationIncident.setUserId(x.getUserIdList().get(0));
                incidents.add(notificationIncident);
            }
        });
        return incidents;
    }

    public int insertUserAcceptanceData(UserAcceptance userAcceptance) {
        if (userAcceptance != null) {
            UserAcceptanceDAOImpl userAcceptanceDAO = new UserAcceptanceDAOImpl();
            AutoAssignmentDAOImpl autoAssignmentDAO = new AutoAssignmentDAOImpl();
            String resource_name = autoAssignmentDAO.getResourceNameBasedOnResourceId(userAcceptance.getUserId());
            if (resource_name != null) {
                userAcceptance.setUserName(resource_name);
            }
            return userAcceptanceDAO.insertUserAcceptanceData(userAcceptance);
        }
        return 0;
    }
}
