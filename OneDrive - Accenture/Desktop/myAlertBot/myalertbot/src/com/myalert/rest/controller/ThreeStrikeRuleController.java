package com.myalert.rest.controller;
import java.sql.ResultSet;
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
import com.google.gson.Gson;
import com.myalert.utils.DBUtil;
@RestController
@RequestMapping("/threestrikeruleservice")
public class ThreeStrikeRuleController {
private final static Logger logger = Logger.getLogger(ThreeStrikeRuleController.class);
	@RequestMapping(value = "/sendIncidentstsr", method = RequestMethod.POST)
	public String sendIncidentstsr(@RequestBody String incidents) {
		String status = "SUCCESS";
		try {
			List<IncidentTQA> incidentList = new ArrayList<IncidentTQA>();
			incidents = "{\"data\":" + incidents + "}";
			logger.info("sendIncidentstsr: "+incidents);System.out.println("sendIncidentstsr: "+incidents);
			JSONObject jsonObj = new JSONObject(incidents);
			String response_incidents = jsonObj.getString("data");
			JSONArray response = new JSONArray(response_incidents);
			System.out.println("size of incidents "+response.length());
			JSONObject Obj;
			for (int i = 0; i < response.length(); i++) {
				IncidentTQA incident = new IncidentTQA();
				Obj = (JSONObject)response.get(i);
				    incident.setNumber(Obj.getString("number"));
				    incident.setIncident_state(Obj.getString("status"));
				    incident.setPriority(Obj.getString("priority"));
					incident.setAssigned_to(Obj.getString("assignee"));
					incident.setApplication(Obj.getString("application"));
					incident.setRequestor(Obj.getString("requestor"));
					//incident.setAssigned_to("");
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
		try {
			if (incidentList.size() > 0) {
				dbUtil = new DBUtil();
				statement = dbUtil.getStatement();
				if (statement != null) {
					for (IncidentTQA incident : incidentList) {
						 String insertqry = "INSERT INTO temp(Incident_Number, Assigned_Person, APPLICATION,REQUESTOR, Status_of_Ticket, PRIORITY, SYSDATE) VALUES('"
		                            + incident.getNumber() + "','" + incident.getAssigned_to() + "','" + incident.getApplication()+ "','" + incident.getRequestor() + "','"
		                            + incident.getIncident_state() + "','" + incident.getPriority() + "', CURRENT_DATE())";
					    System.out.println("Invoking API with query: " + insertqry);
					    logger.info("Insert Query: " + insertqry);
					    System.out.println(insertqry.toString());
						statement.addBatch(insertqry);
					}
					statement.executeBatch();
					System.out.println("API invoked successfully!");
				        // Delete rows from base table where BOT_COMMENTS = 'Closed'
				        String deleteQuery = "DELETE FROM base WHERE `key` NOT IN (SELECT Incident_Number FROM temp)";
				        // Delete rows from base table that do not exist in TMP_TBL based on KEY
				        String cleanupQuery = "Delete from temp where Incident_Number in(Select `key` from base)";
				        String syncQuery = "INSERT INTO base (`key`, STATUS, ASSIGNEE,APPLICATION,REQUESTOR, PRIORITY, DATE, SYSDATE, DAYS)\r\n"
				        		+ "SELECT\r\n"
				        		+ "    t.Incident_Number AS `key`,\r\n"
				        		+ "    t.Status_of_Ticket AS STATUS,\r\n"
				        		+ "    t.Assigned_Person AS ASSIGNEE,\r\n"
				        		+ "    t.APPLICATION AS APPLICATION,\r\n"
								+ "    t.REQUESTOR AS REQUESTOR,\r\n"
				        		+ "    t.PRIORITY AS PRIORITY,\r\n"
				        		+ "    t.SYSDATE AS `DATE`,\r\n"
				        		+ "    CURRENT_DATE() AS `SYSDATE`,\r\n"
				        		+ "    0 AS `DAYS`\r\n"
				        		+ "FROM temp t";
				        String updateQuery = "update base set Days = Days + 1";
				        // Truncate the TMP_TBL table
				        String truncateQuery = "TRUNCATE TABLE temp";
						//String copyQuery = "INSERT INTO REJECT_TABLE SELECT 'INC' as TYPE,`key`, STATUS, ASSIGNEE, APPLICATION,REQUESTOR, PRIORITY, DATE, SYSDATE FROM base WHERE DAYS=7";
				        statement.executeUpdate(deleteQuery);
				        statement.executeUpdate(cleanupQuery);
				        statement.executeUpdate(syncQuery);
				        statement.executeUpdate(updateQuery);
				        statement.executeUpdate(truncateQuery);
						//statement.executeUpdate(copyQuery);
				        System.out.println("Data synchronization and maintenance completed successfully.");
				}
			}
		} catch (Exception e) {
			logger.error("Exception in insertIncidentData  : " + e);
		} finally {
			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}
	
	    // New function to insert rejected incidents into REJECT_TABLE
    @RequestMapping(value = "/rejectedIncidentstsr", method = RequestMethod.POST)
    public String rejectedIncidentstsr(@RequestBody String incidents) {
        String status = "SUCCESS";
        try {
            List<IncidentTQA> incidentList = new ArrayList<IncidentTQA>();
            incidents = "{\"data\":" + incidents + "}";
            logger.info("rejectedIncidentstsr: " + incidents);
            JSONObject jsonObj = new JSONObject(incidents);
            String response_incidents = jsonObj.getString("data");
            JSONArray response = new JSONArray(response_incidents);
            System.out.println("size of incidents " + response.length());
            JSONObject Obj;
            for (int i = 0; i < response.length(); i++) {
                IncidentTQA incident = new IncidentTQA();
                Obj = (JSONObject) response.get(i);
                incident.setNumber(Obj.getString("number"));
                incident.setIncident_state(Obj.getString("status"));
                incident.setPriority(Obj.getString("priority"));
                incident.setAssigned_to(Obj.getString("assignee"));
                incident.setApplication(Obj.getString("application"));
                incident.setRequestor(Obj.getString("requestor"));
                incidentList.add(incident);
            }
            insertRejectedIncidentData(incidentList);
        } catch (Exception e) {
            logger.error(e.getMessage());
            status = "FAILED";
        }
        return status;
    }

    // New function to insert rejected incidents data into REJECT_TABLE
    public void insertRejectedIncidentData(List<IncidentTQA> incidentList) {
        DBUtil dbUtil = null;
        Statement statement;
        try {
            if (incidentList.size() > 0) {
                dbUtil = new DBUtil();
                statement = dbUtil.getStatement();
                if (statement != null) {
                    for (IncidentTQA incident : incidentList) {
                        String insertqry = "INSERT INTO REJECT_TABLE(TYPE,key,ASSIGNEE, APPLICATION,REQUESTOR,STATUS, PRIORITY,SYSDATE) VALUES('INC', '" + incident.getNumber() + "','" + incident.getAssigned_to() + "','" + incident.getApplication() + "','" + incident.getRequestor() + "','"
                                + incident.getIncident_state() + "','" + incident.getPriority() + "', CURRENT_DATE())";
                        System.out.println("Inserting rejected incident: " + insertqry);
                        logger.info("Insert Query for Reject: " + insertqry);
                        statement.addBatch(insertqry);
                    }
                    statement.executeBatch();
                    System.out.println("Rejected incidents inserted successfully!");
                }
            }
        } catch (Exception e) {
            logger.error("Exception in insertRejectedIncidentData  : " + e);
        } finally {
            assert dbUtil != null;
            dbUtil.closeConnection(null);
        }
    }

	
	@RequestMapping(value = "/fetchincdetails", method = RequestMethod.GET)
	public String fetchIncidentDetailsAsJson() {
		DBUtil dbUtil = null;
		Statement statement;
        ResultSet resultSet = null;
        List<IncidentDetails> incidentDetailsList = new ArrayList<>();
        try {
        	dbUtil = new DBUtil();
			statement = dbUtil.getStatement();
            String query = "SELECT `key`, Priority,REQUESTOR,APPLICATION,ASSIGNEE, Days FROM base";
            resultSet = statement.executeQuery(query);
            while (resultSet.next()) {
                IncidentDetails details = new IncidentDetails();
                details.setKey(resultSet.getString("key"));
                details.setPriority(resultSet.getString("Priority"));
                details.setRequestor(resultSet.getString("REQUESTOR"));
				details.setApplication(resultSet.getString("APPLICATION"));
				details.setAssigned_to(resultSet.getString("ASSIGNEE"));
				details.setDays(resultSet.getString("Days"));
                incidentDetailsList.add(details);
            }
            Gson gson = new Gson();
            return gson.toJson(incidentDetailsList);
        } catch (Exception e) {
            logger.error("Exception in fetchIncidentDetailsAsJson : " + e);
            return null;
        } finally {
            if (resultSet != null) {
                try {
                    resultSet.close();
                } catch (Exception e) {
                    logger.error("Exception closing ResultSet: " + e);
                }
            }
        }
	}
	
	    // New function to fetch rejected incidents from REJECT_TABLE
    @RequestMapping(value = "/fetchrejectedinc", method = RequestMethod.GET)
    public String fetchRejectedIncidentsAsJson() {
        DBUtil dbUtil = null;
        Statement statement;
        ResultSet resultSet = null;
        List<IncidentDetails> rejectedIncidentDetailsList = new ArrayList<>();
        try {
            dbUtil = new DBUtil();
            statement = dbUtil.getStatement();
            String query = "SELECT TYPE,`key`, STATUS, ASSIGNEE,REQUESTOR, APPLICATION, PRIORITY, DATE, SYSDATE FROM REJECT_TABLE";
            resultSet = statement.executeQuery(query);
            while (resultSet.next()) {
                IncidentDetails details = new IncidentDetails();
				details.setType(resultSet.getString("TYPE"));
				details.setINC_state(resultSet.getString("STATUS"));
                details.setDate(resultSet.getString("SYSDATE"));
                details.setKey(resultSet.getString("key"));
                details.setPriority(resultSet.getString("PRIORITY"));
                details.setRequestor(resultSet.getString("REQUESTOR"));
                details.setApplication(resultSet.getString("APPLICATION"));
                details.setAssigned_to(resultSet.getString("ASSIGNEE"));
                rejectedIncidentDetailsList.add(details);
            }
            Gson gson = new Gson();
            return gson.toJson(rejectedIncidentDetailsList);
        } catch (Exception e) {
            logger.error("Exception in fetchRejectedIncidentsAsJson : " + e);
            return null;
        } finally {
            if (resultSet != null) {
                try {
                    resultSet.close();
                } catch (Exception e) {
                    logger.error("Exception closing ResultSet: " + e);
                }
            }
        }
    }
	
	public class IncidentDetails {
        private String key;
        private String priority;
        private String days;
		private String assigned_to;
        private String Application;
        private String Requestor;
		private String Type;
        private String Status;
        private String sdate;
		
		public String getType() {
            return Type;
        }
        public void setType(String Type) {
            this.Type = Type;
        }
        public String getINC_state() {
            return Status;
        }
		

        public void setINC_state(String Status) {
            this.Status = Status;
        }
        public String getDate() {
            return sdate;
        }
        public void setDate(String sdate) {
            this.sdate = sdate;
        }
                
                
				
        public String getKey() {
            return key;
        }
        public void setKey(String key) {
            this.key = key;
        }
        public String getPriority() {
            return priority;
        }
		

        public void setPriority(String priority) {
            this.priority = priority;
        }
        public String getDays() {
            return days;
        }
        public void setDays(String days) {
            this.days = days;
        }
		public String getAssigned_to() {
        return assigned_to;
    }
        public void setAssigned_to(String assigned_to) {
            this.assigned_to = assigned_to;
        }
        public String getApplication() {
            return Application;
        }
        public void setApplication(String Application) {
            this.Application = Application;
        }
        public String getRequestor() {
            return Requestor;
        }
        public void setRequestor(String Requestor) {
            this.Requestor = Requestor;
        }							 
    }	
public class IncidentTQA{
	String incident_state = "";
	String priority = "";
    private String number;
    private String assigned_to;
	private String Requestor;
	private String application;					  
    // Getter methods
    public String getNumber() {
        return number;
    }
	public String getIncident_state() {
		return incident_state;
	}
    public String getPriority() {
		return priority;
	}
    public String getAssigned_to() {
        return assigned_to;
    }
    public String getApplication() {
        return application;
    }
        public String getRequestor() {
            return Requestor;
        }
        public void setRequestor(String Requestor) {
            this.Requestor = Requestor;
        }								  
 // Setter methods
    public void setNumber(String number) {
        this.number = number;
    }
    public void setAssigned_to(String assigned_to) {
        this.assigned_to = assigned_to;
    }
	public void setApplication(String application) {
        this.application = application;
    }
    public void setIncident_state(String incident_state) {
		this.incident_state = incident_state;
	}
    public void setPriority(String priority) {
		this.priority = priority;
	}
}
}