package com.Alert.Scheduler;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.myalert.utils.Configurations;

public class IncidentFactory {
	private final static Logger LOG = LoggerFactory.getLogger(ServiceNowIncidents.class);

	public static IncidentTypeService getIncidentTypeInstance() {
		Map<String, String> mapConfig = Configurations.GetConfig();
		String incidentClass = mapConfig.get("IncidentTypeClass");
		IncidentTypeService incidentType = null;
		try {
			LOG.info("incidentClass " + incidentClass);
			incidentType = (IncidentTypeService) Class.forName(incidentClass).newInstance();
		} catch (InstantiationException e) {
			LOG.error("Error In Instantiation " + e.getMessage());
		} catch (IllegalAccessException e) {
			LOG.error("Error getIncidentTypeInstance " + e.getMessage());

		} catch (ClassNotFoundException e) {
			LOG.error("Error getIncidentTypeInstance " + e.getMessage());

		}

		return incidentType;
	}

}
