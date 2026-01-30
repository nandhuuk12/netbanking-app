package com.myalert.services;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myalert.model.Incident;
import com.myalert.utils.Configurations;
import com.myalert.utils.ServiceNow;

public class ServiceNowIncidents implements IncidentTypeService {
	private final static Logger LOG = LoggerFactory.getLogger(ServiceNowIncidents.class);

	@Override
	public List<Incident> getIncidents(String snowFilterQuery,String mlFlag) {
		ServiceNow serviceNow = new ServiceNow();
		String snowHost="",snowUsr="",snowPwd="",snowGetUrl="",timeZone="";
		Map <String,String> mapConfig = null;
		mapConfig = Configurations.GetConfig();
		List<Incident> incidentList = new ArrayList<>();

		/*ServiceNow Integration changes start*/
		snowHost = mapConfig.get("snow_mulesoft_host");
		snowUsr = mapConfig.get("snowUser");
		snowPwd = mapConfig.get("snowPwd");
		snowGetUrl = mapConfig.get("snow_mulesoft_generic_url");
		timeZone  = mapConfig.get("snowTimeZone");
		try {
			incidentList =  serviceNow.getSnowIncidents(snowHost, snowUsr, snowPwd,
					snowGetUrl
							+ "?sysparm_display_value=true&sysparm_fields=number,sys_updated_on,incident_state,caller_id,assignment_group,"
							+ "cmdb_ci,priority,severity,description,opened_at,short_description,description,company,location,sys_id,correlation_id,"
							+ "assigned_to",
							timeZone);
		} catch (IOException e) {
			LOG.error("Error in get Incidents in Service now "+e.getMessage());
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			LOG.error("Error in get Incidents in Service now ParseException "+e.getMessage());
		}
		return incidentList;
	}


}
