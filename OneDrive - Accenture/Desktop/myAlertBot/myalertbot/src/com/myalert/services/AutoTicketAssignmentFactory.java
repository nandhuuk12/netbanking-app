package com.myalert.services;

import java.util.Map;

import org.apache.log4j.Logger;

import com.myalert.utils.Configurations;
import com.myalert.utils.MyAlertBizConstants;
public class AutoTicketAssignmentFactory extends MyAlertBizConstants {

	private static final Logger logger = Logger.getLogger(AutoTicketAssignmentFactory.class);

	public static AutoTicketAssignmentService getAutoTicketAssignmentInstance()throws Exception{

		Map<String, String> mapConfig = null;
		AutoTicketAssignmentService autoTicketAssignmentService =null;

		String autoAssignmentMode = null, autoAssignmentClass = null;

		try{

			mapConfig = Configurations.GetConfig();
			autoAssignmentMode = mapConfig.get("autoAssignmentMode");

			switch(autoAssignmentMode){

			 case BASIC_AUTO_ASSIGNMENT : autoAssignmentClass = BASIC_ASSIGNMENT_CLASS;
			 							  break;
			 case LOAD_BASED_ASSIGNMENT : autoAssignmentClass = LOAD_BALANCED_ASSIGNMENT_CLASS;
			  							  break;
			                    default : autoAssignmentClass = BASIC_ASSIGNMENT_CLASS;

			}

			autoTicketAssignmentService = (AutoTicketAssignmentService)Class.forName(autoAssignmentClass).newInstance();

		}catch (InstantiationException | IllegalAccessException | ClassNotFoundException e) {

			logger.error("Exception in getAutoTicketAssignmentInstance method of  AutoTicketAssignmentFactory class : " + e.getMessage());
			throw new Exception(e);
		}catch(Exception e){

			logger.error("Exception in getAutoTicketAssignmentInstance method of  AutoTicketAssignmentFactory class " + e.getMessage());
			throw new Exception(e);
		}
		return autoTicketAssignmentService;
	}

}
