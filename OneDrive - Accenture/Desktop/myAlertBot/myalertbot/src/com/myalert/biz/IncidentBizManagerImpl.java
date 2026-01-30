package com.myalert.biz;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.Alert.Scheduler.ReadSplunkBean;
import com.myalert.DAOImpl.FailOverDAOImpl;
import com.myalert.DAOImpl.IncidentDAOImpl;
import com.myalert.DAOImpl.SLAAlertDAOImpl;
import com.myalert.model.AssignmentGroup;
import com.myalert.model.FailOverFunction;
import com.myalert.model.Incident;
import com.myalert.model.TaskSLA;
import com.myalert.model.TicketSLA;
import com.myalert.utils.Configurations;
import com.myalert.utils.IncidentComparator;
import com.myalert.utils.ServiceNow;
import com.myalert.utils.Utility;

@Service
public class IncidentBizManagerImpl {

	private final static Logger logger = Logger.getLogger(IncidentBizManagerImpl.class);

	private final static String P3="P3",P4="P4",SLA_TO_BE_BREACHED ="SLA_To_Be_Breached", SLA_BREACHED ="SLA_Breached",
			                   REASSIGNED = "ReAssigned";

	private static final int BUSINESS_HOURS = 10, MINUTES_PER_HOUR = 60, HOURS_PER_DAY = 24, P4_SLA_MINUTES=7200;

	public final String RESOLVED="Resolved";
	public final String PENDINGFORINFO="Pending";
	public final String CLOSED="Closed";
	public final String CANCELLED="Cancelled";
	public final String ON_HOLD ="OnHold";
	public final String IN_PROGRESS ="In Progress";

	@Autowired
	private SLAAlertDAOImpl slaAlertDAOImpl;

	public List<Incident> processIncidentData(List<Incident> incidentList, String incidents, String timeZone){

		IncidentDAOImpl incidentDAOImpl = null;

		List<Incident> incidentDBList = null;

		List<Incident> insertList = null, updateList = null;

		Incident incidentBean =  null, incidentDBBean = null;

		int searchIndex = 0;

		try{

			String currentTime = "";
			if (timeZone != null) {

				currentTime = Utility.getCurrentDatetime("CET");
			} else {

				currentTime = Utility.getCurrentDatetime();
			}

			List<FailOverFunction> failOverFunctionList = FailOverDAOImpl.getFailOverConfig();
			incidentDAOImpl = new IncidentDAOImpl();
			insertList = new ArrayList<>();
			updateList = new ArrayList<>();

			incidentDBList = incidentDAOImpl.getIncidentDetails(incidents);
			Collections.sort(incidentDBList);

			incidentBean = new Incident();

			for(Incident incident : incidentList){

				incidentBean.setNumber(incident.getNumber());

				searchIndex = Collections.binarySearch(incidentDBList, incidentBean);

				if(searchIndex >= 0){

					updateList.add(incident);

					incidentDBBean = incidentDBList.get(searchIndex);
				//	incident.setOldAssignmentGroup(incidentDBBean.getAssignedGroup());
					String oldAssignmentGroup = incidentDBBean.getAssignedGroup();
					logger.debug("Old Assignment Group: " + oldAssignmentGroup);
					logger.debug("Current Assignment Group: " + incident.getAssignedGroup());
					if (!incident.getAssignedGroup().equals(oldAssignmentGroup)) {
				        // If the assignment groups are not the same, reset the assigned_to field
				        incident.setAssigned_to("");
					}
				    incident.setOldAssignmentGroup(oldAssignmentGroup);
					incident.setOldPriority(incidentDBBean.getPriority());
					incident.setOldIncidentState(incidentDBBean.getIncident_state());

					logger.debug("Logged at from DB " + incidentBean.getLogged_at());
					//incident.setLogged_at(incidentBean.getLogged_at());
					logger.debug("Logged at from JIRA " + incident.getLogged_at());

				}else{
					Map<String, String> mapConfig = Configurations.GetConfig();
					String processDate = mapConfig.get("processTicketIfGT");
					if(processDate!=null && !processDate.equals("")) {
						SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				        Date date1 = df.parse(processDate);
						String createAt = incident.getOpened_at();
						Date date2 = df.parse(createAt);
						String incidentStatus = incident.getIncident_state();
						if(date2.after(date1)) {
							if(incidentStatus!=null && !incidentStatus.equalsIgnoreCase(RESOLVED) && !incidentStatus.equalsIgnoreCase(CLOSED) &&
									!incidentStatus.equalsIgnoreCase(REASSIGNED) && !incidentStatus.equalsIgnoreCase(CANCELLED)
									&& !incidentStatus.equalsIgnoreCase(IN_PROGRESS) && !incidentStatus.equalsIgnoreCase(PENDINGFORINFO)) {
								incident.setAssigned_to("");
							}
							incident.setLogged_at(currentTime);
							insertList.add(incident);
						}
					}

				}
			}

			logger.info("Update List : "+ updateList.size());
			logger.info("Insert List : "+ insertList.size());

			if(updateList.size() > 0){

				incidentDAOImpl.updateIncidentData(updateList, incidentDBList,timeZone);

				Optional<String> enabledForTeamsCommunication = FailOverDAOImpl
						.getEnabledStatus("teams_channel_communication", failOverFunctionList);
				if (enabledForTeamsCommunication.isPresent() && enabledForTeamsCommunication.get().equalsIgnoreCase("Y")) {
					if (updateList != null) {
						ReadSplunkBean.processTeamsChannelCommunication(updateList, "Update Incident");
					}
				}
			}

			if(insertList.size() > 0){

				incidentDAOImpl.insertIncidentData(insertList);
			}

		}catch(Exception e){

//			logger.error("Exception in processIncidentData method of IncidentBizManagerImpl : "+ e);
			logger.error("Exception in processIncidentData method of IncidentBizManagerImpl :  " + e.getLocalizedMessage(), e);
		}
		return insertList;
	}

	public  Map<String,List> getOpenIncidentList(){

		TicketSLA ticketSLA = null;
//		TicketSLA ticketSLAP4=null;
		AssignmentGroup group = null;

		IncidentComparator incidentComparator = null;

		List<Incident> incidentList = null, breachedList = null, toBebreachedList =  null;
		List<AssignmentGroup> groupList = null;
		Map<String, String> mapConfig =null;
		Map<String,TicketSLA> slaMap = null;

		Map <String, List> incidentMap = null;


		String currentTime = "",timeZone = "";

		Date currentDate = null, ticketCreatedDate = null;

		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		int timeDifference = 0, hours = 0 , minutes = 0, remainingMinutes = 0, index = 0, breachedDays =0;

		try{

			incidentMap = new HashMap<>();
			breachedList = new ArrayList<>();
			toBebreachedList = new ArrayList<>();

			incidentList = slaAlertDAOImpl.getOpenIncidentList();

			slaMap=Configurations.getTicketSLA();
//			ticketSLAP4 = new TicketSLA();
//			ticketSLAP4.setPriority(P4);
//			ticketSLAP4.setSlaMinutes(P4_SLA_MINUTES);

//			if(slaMap!=null){
//
//				slaMap.put(ticketSLAP4.getPriority(),ticketSLAP4);
//			}

			groupList = Configurations.getAssignmentGroups();

			Collections.sort(groupList);
			group = new AssignmentGroup();

			//logger.info("SLA Breach Alert Job Started" + incidentList.size() );

			if(incidentList.size() > 0){

				mapConfig = Configurations.GetConfig();
				timeZone = mapConfig.get("snowTimeZone");
				currentTime  = Utility.getCurrentDatetime(timeZone);
				currentDate = dateFormat.parse(currentTime);

				//logger.info("SLA ALert Incident List : "+incidentList.size());

				for(Incident incidentBean : incidentList){

					remainingMinutes = 0;
					ticketSLA  = slaMap.get(incidentBean.getPriority());
					ticketCreatedDate = dateFormat.parse(incidentBean.getOpened_at());

					if(incidentBean.getPriority().equalsIgnoreCase(P3)){

						timeDifference = Utility.getP3MinutesDifference(ticketCreatedDate, currentDate);
					}else{

						timeDifference = Utility.getDifferenceInMinutes(ticketCreatedDate, currentDate);
					}

					hours = timeDifference/MINUTES_PER_HOUR;
					minutes = timeDifference%MINUTES_PER_HOUR;

					incidentBean.setAgeingMinutes(timeDifference);
					incidentBean.setAgeing(hours +" hrs "+minutes+" mins");

					if(ticketSLA !=null){

						remainingMinutes = ticketSLA.getSlaMinutes() - timeDifference;

						incidentBean.setRemainingMinutes(remainingMinutes);
						incidentBean.setRemainingTime((remainingMinutes/MINUTES_PER_HOUR)+" hrs "+(remainingMinutes%MINUTES_PER_HOUR)+" mins");
					}

					group.setGroupName(incidentBean.getAssignedGroup());

					index = Collections.binarySearch(groupList, group);

					if(index >=0){

						incidentBean.setApplicationGroup(groupList.get(index).getApplicationGroup());
					}

					if(remainingMinutes < 0){

						remainingMinutes*=-1;

						if(incidentBean.getPriority().equalsIgnoreCase(P3)){

							breachedDays = remainingMinutes/(BUSINESS_HOURS*MINUTES_PER_HOUR);
						}else{

							breachedDays= remainingMinutes/(HOURS_PER_DAY*MINUTES_PER_HOUR);
						}

						incidentBean.setBreachedDays(Utility.getAgeGroup(breachedDays));
						breachedList.add(incidentBean);

					}else{

						toBebreachedList.add(incidentBean);
					}
				}

				incidentComparator = new IncidentComparator();

				if(breachedList.size() > 0){

					Collections.sort(breachedList, incidentComparator);
				}
				if(toBebreachedList.size() > 0){

					Collections.sort(toBebreachedList,incidentComparator);
				}

				incidentMap.put(SLA_BREACHED, breachedList);
				incidentMap.put(SLA_TO_BE_BREACHED, toBebreachedList);
			}

		}catch(Exception e){

			logger.error("Exception in getOpenIncidentList method of IncidentBizManagerImpl  : "+ e);
		}
		return incidentMap;
	}

	public boolean checkForReAssignment(List<Incident>incidentList, Incident incidentBean){

		boolean isReAssigned = false;

		int searchIndex = 0;

		Incident resultantBean = null;

		try{

			searchIndex = Collections.binarySearch(incidentList, incidentBean);

			if(searchIndex >=0){

				resultantBean  = incidentList.get(searchIndex);

				if(resultantBean.getOldIncidentState() !=null &&
				   resultantBean.getOldIncidentState().equalsIgnoreCase(REASSIGNED) &&
				   !resultantBean.getIncident_state().equalsIgnoreCase(resultantBean.getOldIncidentState())){

					isReAssigned = true;
				}
			}

		}catch(Exception e){

			logger.error("Exception in checkForReAssignment emthod of IncidentBizManagerImpl  : "+ e);
		}

		return isReAssigned;
	}

	public static void processResolutionSLA() throws IOException {

		String snowHost,snowUsr,snowPwd,snowGetUrl;
		Map <String,String> mapConfig;
		mapConfig = Configurations.GetConfig();
		snowHost = mapConfig.get("snow_mulesoft_host");
		snowUsr = mapConfig.get("snowUser");
		snowPwd = mapConfig.get("snowPwd");
		snowGetUrl = mapConfig.get("snow_mulesoft_generic_url");
		List<TaskSLA> updateList = new ArrayList<>();

		String incidentStr = IncidentDAOImpl.getInprogressIncidents();
		List<TaskSLA> taskSLAListFromSnow = ServiceNow.getSnowIncidentsResolutionSLA(snowHost,snowUsr,snowPwd,snowGetUrl,incidentStr);
		List<TaskSLA> taskSLASFromDB = IncidentDAOImpl.getAllResolutionSLAIncidents();

		logger.info("TaskSLA size : "+ taskSLAListFromSnow.size());

		if (taskSLAListFromSnow.size()>0){
			taskSLAListFromSnow.forEach(snowTask -> {
				if (taskSLASFromDB.size()>0){
					for (TaskSLA sla:taskSLASFromDB){
						if(sla.getTaskNumber().equalsIgnoreCase(snowTask.getTaskNumber())){
							updateList.add(snowTask);
							break;
						}
					}

				}
			});

			if (updateList.size()>0) {
				taskSLAListFromSnow.removeIf(slaX -> updateList.stream().anyMatch(slaY -> slaY.getTaskNumber().equals(slaX.getTaskNumber())));
			}
		}

		if (updateList.size()>0){
			StringBuffer taskReq = new StringBuffer();
			updateList.forEach(request -> taskReq.append("'").append(request.getTaskNumber()).append("',"));
			List<TaskSLA> tasks = IncidentDAOImpl.getResolutionSLAIncidents(taskReq.substring(0,taskReq.lastIndexOf(",")));
			IncidentDAOImpl.updateResolutionSLA(updateList,tasks);
		}

		if (taskSLAListFromSnow.size() > 0) {
			IncidentDAOImpl.insertResolutionSLA(taskSLAListFromSnow);
		}

	}
}
