package com.myalert.services;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.io.Files;
import com.myalert.model.Incident;
import com.myalert.utils.Configurations;
import com.myalert.utils.MyAlertBizConstants;

public class ReadCsvIncidents extends MyAlertBizConstants implements IncidentTypeService{
	private final static Logger LOG = LoggerFactory.getLogger(ReadCsvIncidents.class);

	@Override
	public List<Incident> getIncidents(String snowFilterQuery, String mlFlag) {
		Map<String, String> mapConfig = new HashMap<>();
		mapConfig = Configurations.GetConfig();
		final File source_folder = new File(mapConfig.get("emailfolder"));
		final File dest_folder = new File(mapConfig.get("archivefolder"));
		System.out.println("getCsvData->Datetime - " + new Date());
		 LOG.info("getCsvData->Datetime - " + new Date());
		List<Incident> incidents = new ArrayList<>();

		try {
			File[] files = source_folder.listFiles();
			List<String> gpList = new ArrayList<>();
			HashMap<String, String> incmap = new HashMap<>();

			if (source_folder.exists()) {
				if (files.length > 0) {
					for (final File fileEntry : files) {
						File afile = new File(fileEntry.getPath());
						File bfile = null;
						if (mapConfig.get("archivedtimestamp").toString() != null
								&& "true".equals(mapConfig.get("archivedtimestamp").toString())) {
							SimpleDateFormat formatter = new SimpleDateFormat("dd-MMM-yyyy");
							bfile = new File(dest_folder + "\\" + mapConfig.get("archivedfile")
									+ formatter.format(new Date()) + "_" + fileEntry.getName());
						} else {
							bfile = new File(dest_folder + "\\" + mapConfig.get("archivedfile") + fileEntry.getName());
						}
						BufferedReader br = new BufferedReader(new FileReader(afile));
						String fileLine, priority = null, code_group = null, incident = null,opened_at_date=null,short_description=null,incident_state=null, newLine = "";
						br.readLine();
						while ((fileLine = br.readLine()) != null) {

							if ((!newLine.endsWith(",") || newLine.endsWith(" "))
									&& ((fileLine.startsWith("IM") || fileLine.startsWith("\"IM"))
											&& fileLine.split("\b").length < 12)
									&& !"".equals(newLine)) {
								newLine = newLine + "\n" + fileLine;
							} else {
								newLine = newLine + fileLine;
							}
						}
						Scanner scanner = new Scanner(newLine);
						while (scanner.hasNextLine()) {
							try {

								String[] b = scanner.nextLine().split(",");
								incident = (b[Integer.parseInt(mapConfig.get("incidentstart"))]).replace("\"", "");
								priority = (b[Integer.parseInt(mapConfig.get("priority"))]).replace("\"", "");
								code_group = (b[Integer.parseInt(mapConfig.get("assignment"))]).replace("\"", "");
								opened_at_date = (b[Integer.parseInt(mapConfig.get("opened_at"))]).replace("\"", "");
								incident_state = (b[Integer.parseInt(mapConfig.get("incident_state"))]).replace("\"", "");
								short_description = (b[Integer.parseInt(mapConfig.get("short_description"))]).replace("\"", "");
								if (priority != null && code_group != null) {
									String mkey = null;
									mkey = code_group + mapConfig.get("threexclamation") + priority;
									gpList.add(mkey);
									incmap.put(mkey, incident);
									incidents.add(constructIncidents(priority, code_group, incident,opened_at_date,incident_state,short_description,mlFlag));

								}
							} catch (Exception e) {
								e.printStackTrace();
							}
						}
						scanner.close();
						br.close();
						if (dest_folder.exists()) {
							Files.copy(afile, bfile);
						}
						afile.delete();
					}
				}
			}

		} catch (Exception e) {
			LOG.error("Exception in File Read Incident " + e.getMessage());
		}

		return incidents;
	}

	private Incident constructIncidents(String priority, String code_group, String incident,String opened_at_date,String incident_state,
			                            String short_description,String mlFlag) {
		Incident incidentVO;
		incidentVO = new Incident();
		incidentVO.setNumber(incident);
		incidentVO.setShort_description(short_description);
		incidentVO.setPriority("P"+priority);
		incidentVO.setIncident_state(incident_state);
		incidentVO.setOpened_at(opened_at_date);
		incidentVO.setAssignedGroup(code_group);
		if(StringUtils.equalsIgnoreCase(mlFlag, YES)){

			incidentVO.setApplication(DEFAULT);
		}
		return incidentVO;

	}


}
