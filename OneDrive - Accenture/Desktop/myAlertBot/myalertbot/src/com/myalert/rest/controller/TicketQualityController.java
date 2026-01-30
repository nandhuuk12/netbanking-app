package com.myalert.rest.controller;

import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.myalert.utils.DBUtil;

@RestController
@RequestMapping("/tqaservice")
public class TicketQualityController {
	private final static Logger logger = Logger.getLogger(TicketQualityController.class);

	@RequestMapping(value = "/tqaSendIncidents", method = RequestMethod.POST)
	public String sendIncidentstqa(@RequestBody String incidents) {

		String status = "SUCCESS";
		try {
			List<IncidentTQA> incidentList = new ArrayList<>();
			incidents = "{\"data\":" + incidents + "}";
			logger.info("tqaSendIncidents: "+incidents);System.out.println("tqaSendIncidents: "+incidents);
			JSONObject jsonObj = new JSONObject(incidents);
			String response_incidents = jsonObj.getString("data");
			JSONArray response = new JSONArray(response_incidents);
			System.out.println("size of incidents "+response.length());
			JSONObject Obj;
			for (int i = 0; i < response.length(); i++) {
				IncidentTQA incident = new IncidentTQA();
				Obj = (JSONObject)response.get(i);
				    incident.setNumber(Obj.getString("number"));
					incident.setEntrega(Obj.getString("entrega"));
					incident.setNombre_GestorServicio(Obj.getString("nombre_gestorservicio"));
					incident.setGestorServicio(Obj.getString("gestorservicio"));
					incident.setDescription_Resolution(Obj.getString("description_resolution"));
					incident.setIssueType(Obj.getString("issuetype"));
					incident.setIncident_state(Obj.getString("status"));
					incident.setAssigned_to(Obj.getString("assignee"));
					//incident.setAssigned_to("");
					incident.setTimespent(Obj.getString("aggregatetimespent"));
					incidentList.add(incident);

			}
			insertIncidentData(incidentList);
		} catch (Exception e) {

			logger.error(e.getMessage());
			status = "FAILED";

		}
		return status;

	}

	public void insertIncidentData(List<IncidentTQA> incidentList) {

		DBUtil dbUtil = null;

		Statement statement;

		String insertqry;


		try {

			if (incidentList.size() > 0) {


				dbUtil = new DBUtil();
				statement = dbUtil.getStatement();

				if (statement != null) {

					for (IncidentTQA incident : incidentList) {


							insertqry = "INSERT INTO TQA_TMP_TBL(Incident_Number,Assigned_Person,Status_of_Ticket,IssueType,description_resolution,Service_Manager_ID,Accenture_AM_Service_Manager,Timespent,Delivery_Name) VALUES('"
									+ incident.getNumber() + "','" + incident.getAssigned_to() + "','"
									+ incident.getIncident_state() + "','" + incident.getIssueType() + "','"
									+ incident.getDescription_Resolution() + "','" + incident.getGestorServicio() + "','"
									+ incident.getNombre_GestorServicio() + "','" + incident.getTimespent() + "','"
									+ incident.getEntrega() + "')";

					    System.out.println("Invoking API with query: " + insertqry);
					    logger.info("Insert Query: " + insertqry);
						System.out.println(insertqry.toString());
						statement.addBatch(insertqry);



					}

					statement.executeBatch();
					System.out.println("API invoked successfully!");

				}
			}

		} catch (Exception e) {

			logger.error("Exception in insertIncidentData  : " + e);
		} finally {

			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}



public class IncidentTQA{
    private String number;
    private String entrega;
    private String nombre_GestorServicio;
    private String gestorServicio;
    private String description_Resolution;
    private String issueType;
    private String incident_state;
    private String assigned_to;
    private String timespent;

    // Constructor (if needed)

    // Getter methods
    public String getNumber() {
        return number;
    }

    public String getEntrega() {
        return entrega;
    }

    public String getNombre_GestorServicio() {
        return nombre_GestorServicio;
    }

    public String getGestorServicio() {
        return gestorServicio;
    }

    public String getDescription_Resolution() {
        return description_Resolution;
    }

    public String getIssueType() {
        return issueType;
    }

    public String getIncident_state() {
        return incident_state;
    }

    public String getAssigned_to() {
        return assigned_to;
    }

    public String getTimespent() {
        return timespent;
    }

    // Setter methods
    public void setNumber(String number) {
        this.number = number;
    }

    public void setEntrega(String entrega) {
        this.entrega = entrega;
    }

    public void setNombre_GestorServicio(String nombre_GestorServicio) {
        this.nombre_GestorServicio = nombre_GestorServicio;
    }

    public void setGestorServicio(String gestorServicio) {
        this.gestorServicio = gestorServicio;
    }

    public void setDescription_Resolution(String description_Resolution) {
        this.description_Resolution = description_Resolution;
    }

    public void setIssueType(String issueType) {
        this.issueType = issueType;
    }

    public void setIncident_state(String incident_state) {
        this.incident_state = incident_state;
    }

    public void setAssigned_to(String assigned_to) {
        this.assigned_to = assigned_to;
    }

    public void setTimespent(String timespent) {
        this.timespent = timespent;
    }
}


}