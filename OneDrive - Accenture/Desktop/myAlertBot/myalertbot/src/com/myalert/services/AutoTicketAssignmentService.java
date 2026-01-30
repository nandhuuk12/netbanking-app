package com.myalert.services;

import org.apache.log4j.Logger;

import com.myalert.model.AssignmentMappingStatus;
import com.myalert.model.Incident;
import com.myalert.utils.Utility;

public interface AutoTicketAssignmentService {

	final static Logger logger = Logger.getLogger(AutoTicketAssignmentService.class);

	public void assignTickets();

	public static void populateAssignmentStatus(Incident incident, AssignmentMappingStatus assignmentMappingStatus,String assignee,String status, String timeZone){

		String currentTime = null;

		try{
			assignmentMappingStatus.setIncidentNumber(incident.getNumber());
			assignmentMappingStatus.setAssignmentGroup(incident.getAssignedGroup());
			assignmentMappingStatus.setAssignee(assignee);
			assignmentMappingStatus.setAssignmentStatus(status);
			assignmentMappingStatus.setPriority(incident.getPriority());

			currentTime = Utility.getCurrentDatetime(timeZone);

			assignmentMappingStatus.setCreatedTime(currentTime);
			assignmentMappingStatus.setLastUpdatedTime(currentTime);

		}catch(Exception e){

			logger.error("Exception in populateAssignmentStatus method of AutoTicketAssignmentService : "+e.getStackTrace()[2].getLineNumber());
		}
	}
}
