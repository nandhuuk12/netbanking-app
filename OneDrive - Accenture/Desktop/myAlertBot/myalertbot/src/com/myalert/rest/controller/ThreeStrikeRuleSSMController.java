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
@RequestMapping("/threestrikeruleservicessm")
public class ThreeStrikeRuleSSMController {
private final static Logger logger = Logger.getLogger(ThreeStrikeRuleSSMController.class);
	@RequestMapping(value = "/sendssmtsr", method = RequestMethod.POST)
	public String sendSSMtsr(@RequestBody String ssms) {
		String status = "SUCCESS";
		try {
			List<SSM> ssmList = new ArrayList<SSM>();
			ssms = "{\"data\":" + ssms + "}";
			logger.info("sendSSMtsr: "+ssms);System.out.println("sendSSMtsr: "+ssms);
			JSONObject jsonObj = new JSONObject(ssms);
			String response_ssms = jsonObj.getString("data");
			JSONArray response = new JSONArray(response_ssms);
			System.out.println("size of HDEVs "+response.length());
			JSONObject Obj;
			for (int i = 0; i < response.length(); i++) {
				SSM ssm = new SSM();
				Obj = (JSONObject)response.get(i);
				    ssm.setNumber(Obj.getString("number"));
				    ssm.setSSM_state(Obj.getString("status"));
				    ssm.setPriority(Obj.getString("priority"));
					ssm.setAssigned_to(Obj.getString("assignee"));
					ssm.setApplication(Obj.getString("application"));
					ssm.setRequestor(Obj.getString("requestor"));
					//incident.setAssigned_to("");
					ssmList.add(ssm);
			}
			insertssmData(ssmList);
		} catch (Exception e) {
			logger.error(e.getMessage());
			status = "FAILED";
		}
		return status;
	}
	public void insertssmData(List<SSM> ssmList) {
		DBUtil dbUtil = null;
		Statement statement;
		try {
			if (ssmList.size() > 0) {
				dbUtil = new DBUtil();
				statement = dbUtil.getStatement();
				if (statement != null) {
					for (SSM ssm : ssmList) {
						String insertqry = "INSERT INTO SSM_temp(SSM_Number,Assigned_Person,APPLICATION,REQUESTOR,Status_of_Ticket,PRIORITY,SYSDATE) VALUES('"
									+ ssm.getNumber() + "','" + ssm.getAssigned_to() + "','" + ssm.getApplication() + "','" + ssm.getRequestor() + "','"
									+ ssm.getSSM_state() + "','" + ssm.getPriority() + "', CURRENT_DATE())";
					    System.out.println("Invoking API with query: " + insertqry);
					    logger.info("Insert Query: " + insertqry);
						System.out.println(insertqry.toString());
						statement.addBatch(insertqry);
					}
					statement.executeBatch();
					System.out.println("API invoked successfully!");
				        // Delete rows from SSM_base table where BOT_COMMENTS = 'Closed'
				        String deleteQuery = "DELETE FROM SSM_base WHERE `key` NOT IN (SELECT SSM_Number FROM SSM_temp)";
				        // Delete rows from SSM_base table that do not exist in TMP_TBL SSM_based on KEY
				        String cleanupQuery = "Delete from SSM_temp where SSM_Number in(Select `key` from SSM_base)";
				        String syncQuery = "INSERT INTO SSM_base (`key`, STATUS, ASSIGNEE, APPLICATION,REQUESTOR, PRIORITY, DATE, SYSDATE, DAYS)\r\n"
				        		+ "SELECT\r\n"
				        		+ "    t.SSM_Number AS `key`,\r\n"
				        		+ "    t.Status_of_Ticket AS STATUS,\r\n"
				        		+ "    t.Assigned_Person AS ASSIGNEE,\r\n"
				        		+ "    t.APPLICATION AS APPLICATION,\r\n"
								+ "    t.REQUESTOR AS REQUESTOR,\r\n"
				        		+ "    t.PRIORITY AS PRIORITY,\r\n"
				        		+ "    t.SYSDATE AS `DATE`,\r\n"
				        		+ "    CURRENT_DATE() AS `SYSDATE`,\r\n"
				        		+ "    0 AS `DAYS`\r\n"
				        		+ "FROM SSM_temp t";
				        String updateQuery = "update SSM_base set Days = Days + 1";
				        // Truncate the TMP_TBL table
				        String truncateQuery = "TRUNCATE TABLE SSM_temp";
						//String copyQuery = "INSERT INTO REJECT_TABLE SELECT `key`,'SSM' as TYPE, STATUS, ASSIGNEE,APPLICATION,REQUESTOR, PRIORITY, DATE, SYSDATE FROM SSM_base WHERE DAYS=7";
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
			logger.error("Exception in insertssmData  : " + e);
		} finally {
			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}
	
	// Function to reject SSM and insert into Reject_table
    @RequestMapping(value = "/rejectedSSMtsr", method = RequestMethod.POST)
    public String rejectedSSMtsr(@RequestBody String ssms) {
        String status = "SUCCESS";
        try {
            List<SSM> ssmList = new ArrayList<SSM>();
            ssms = "{\"data\":" + ssms + "}";
            logger.info("rejectedSSMtsr: " + ssms);
            JSONObject jsonObj = new JSONObject(ssms);
            String response_ssms = jsonObj.getString("data");
            JSONArray response = new JSONArray(response_ssms);
            JSONObject Obj;
            for (int i = 0; i < response.length(); i++) {
                SSM ssm = new SSM();
                Obj = (JSONObject) response.get(i);
                ssm.setNumber(Obj.getString("number"));
                ssm.setSSM_state(Obj.getString("status"));
                ssm.setPriority(Obj.getString("priority"));
                ssm.setAssigned_to(Obj.getString("assignee"));
                ssm.setApplication(Obj.getString("application"));
                ssm.setRequestor(Obj.getString("requestor"));
                ssmList.add(ssm);
            }
            insertRejectedSSMData(ssmList);
        } catch (Exception e) {
            logger.error(e.getMessage());
            status = "FAILED";
        }
        return status;
    }

    // Function to insert rejected SSM data into Reject_table
    public void insertRejectedSSMData(List<SSM> ssmList) {
        DBUtil dbUtil = null;
        Statement statement;
        try {
            if (ssmList.size() > 0) {
                dbUtil = new DBUtil();
                statement = dbUtil.getStatement();
                if (statement != null) {
                    for (SSM ssm : ssmList) {
                        String insertqry = "INSERT INTO Reject_table(TYPE,key,ASSIGNEE, APPLICATION,REQUESTOR,STATUS, PRIORITY,SYSDATE) "
                                + "VALUES('SSM', '" + ssm.getNumber() + "','" + ssm.getAssigned_to() + "','" + ssm.getApplication() + "','" + ssm.getRequestor() + "','"
                                + ssm.getSSM_state() + "','" + ssm.getPriority() + "', CURRENT_DATE())";
                        statement.addBatch(insertqry);
                    }
                    statement.executeBatch();
                    System.out.println("Rejected SSM data inserted successfully!");
                }
            }
        } catch (Exception e) {
            logger.error("Exception in insertRejectedSSMData : " + e);
        } finally {
            assert dbUtil != null;
            dbUtil.closeConnection(null);
        }
    }


	@RequestMapping(value = "/fetchssmdetails", method = RequestMethod.GET)
	public String fetchSSMDetailsAsJson() {
		DBUtil dbUtil = null;
		Statement statement;
        ResultSet resultSet = null;
        List<SSMDetails> ssmDetailsList = new ArrayList<>();
        try {
        	dbUtil = new DBUtil();
			statement = dbUtil.getStatement();
            String query = "SELECT `key`, Priority,REQUESTOR,APPLICATION,ASSIGNEE,Days FROM ssm_base";
            resultSet = statement.executeQuery(query);
            while (resultSet.next()) {
                SSMDetails details = new SSMDetails();
                details.setKey(resultSet.getString("key"));
                details.setPriority(resultSet.getString("Priority"));
                details.setRequestor(resultSet.getString("REQUESTOR"));
				details.setApplication(resultSet.getString("APPLICATION"));
				details.setAssigned_to(resultSet.getString("ASSIGNEE"));
				details.setDays(resultSet.getString("Days"));
            }
            Gson gson = new Gson();
            return gson.toJson(ssmDetailsList);
        } catch (Exception e) {
            logger.error("Exception in fetchSSMDetailsAsJson : " + e);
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
	
	 // Function to fetch rejected SSM data
    @RequestMapping(value = "/fetchrejectedssm", method = RequestMethod.GET)
    public String fetchRejectedSSMDetailsAsJson() {
        DBUtil dbUtil = null;
        Statement statement;
        ResultSet resultSet = null;
        List<SSMDetails> ssmDetailsList = new ArrayList<>();
        try {
            dbUtil = new DBUtil();
            statement = dbUtil.getStatement();
			
            String query = "SELECT TYPE,`key`, STATUS, ASSIGNEE,REQUESTOR, APPLICATION, PRIORITY, DATE, SYSDATE FROM Reject_table";
            resultSet = statement.executeQuery(query);
            while (resultSet.next()) {
                SSMDetails details = new SSMDetails();
                details.setType(resultSet.getString("TYPE"));
                details.setKey(resultSet.getString("key"));
                details.setAssigned_to(resultSet.getString("ASSIGNEE"));
                details.setApplication(resultSet.getString("APPLICATION"));
                details.setRequestor(resultSet.getString("REQUESTOR"));
                details.setSSM_state(resultSet.getString("STATUS"));
                details.setPriority(resultSet.getString("PRIORITY"));
                details.setDate(resultSet.getString("SYSDATE"));
                ssmDetailsList.add(details);
            }
            Gson gson = new Gson();
            return gson.toJson(ssmDetailsList);
        } catch (Exception e) {
            logger.error("Exception in fetchRejectedSSMDetailsAsJson : " + e);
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
	
	public class SSMDetails {
        private String key;
        private String priority;
        private String days;
		private String assigned_to;
        private String Application;
        private String Requestor;
        private String type;
        private String status;
        private String sysdate;
        
        public void setType(String type) {
            this.type = type;
        }
        public void setSSM_state(String status) {
            this.status = status;
        }
        public void setDate(String sysdate) {
            this.sysdate = sysdate;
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
public class SSM{
	String ssm_state = "";
	String priority = "";
    private String number;
    private String assigned_to;
	private String Requestor;
	private String application;
    // Getter methods
    public String getNumber() {
        return number;
    }
	public String getSSM_state() {
		return ssm_state;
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
    public void setSSM_state(String ssm_state) {
		this.ssm_state = ssm_state;
	}
    public void setPriority(String priority) {
		this.priority = priority;
	}
}
}