package com.myalert.rest.controller;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;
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
@RequestMapping("/tsr")
public class TSRController {
private final static Logger logger = Logger.getLogger(TSRController.class);
	@RequestMapping(value = "/sendssm", method = RequestMethod.POST)
	public String sendSSM(@RequestBody String issues) {
		String return_status = "SUCCESS";
		try {
			List<Issue> ssmList = new ArrayList<Issue>();
			issues = "{\"data\":" + issues + "}";
			logger.info("sendSSMtsr: "+issues);
			System.out.println("sendSSMtsr: "+issues);
			JSONObject jsonObj = new JSONObject(issues);
			String response_issues = jsonObj.getString("data");
			JSONArray response = new JSONArray(response_issues);
			System.out.println("size of HDEVs "+response.length());
			JSONObject Obj;
			for (int i = 0; i < response.length(); i++) {
				Issue ssm = new Issue();
				Obj = (JSONObject)response.get(i);
				    ssm.set_number(Obj.getString("number"));
					ssm.set_status(Obj.getString("status"));
					ssm.set_priority(Obj.getString("priority"));
					ssm.set_assignee(Obj.getString("assignee"));
					ssm.set_application(Obj.getString("application"));
					ssm.set_requestor(Obj.getString("requestor"));
					ssm.set_createdOn(Obj.getString("createdOn"));
					//added by jaya #1
				    ssm.set_days(Obj.getString("days"));
					//added by jaya #1
					ssmList.add(ssm);
			}
			insertssmData(ssmList);
		} catch (Exception e) {
			logger.error(e.getMessage());
			return_status = "FAILED";
		}
		return return_status;
	}
	public void insertssmData(List<Issue> ssmList) {
		DBUtil dbUtil = null;
		Statement statement;
		try {
			if (ssmList.size() > 0) {
				dbUtil = new DBUtil();
				statement = dbUtil.getStatement();
				if (statement != null) {
					for (Issue ssm : ssmList) {
						String insertqry = "INSERT INTO tsr_ssm(number, status, priority, assignee, application, requestor, createdOn, days) "
											+ "VALUES('" + ssm.get_number() + "', '"
											+ ssm.get_status() + "', '"
											+ ssm.get_priority() + "', '"
											+ ssm.get_assignee() + "', '"
											+ ssm.get_application() + "', '"
											+ ssm.get_requestor() + "', '"
											+ ssm.get_createdOn() + "', '"
											//added by jaya #2
											+ ssm.get_days() + "')";
											//added by jaya #2
					    System.out.println("Invoking API with query: " + insertqry);
					    logger.info("Insert Query: " + insertqry);
						System.out.println(insertqry.toString());
						statement.addBatch(insertqry);
					}
					statement.executeBatch();
//					System.out.println("API invoked successfully!");
//				        String deleteQuery = "DELETE FROM tsr_ssm WHERE number NOT IN (SELECT number FROM tsr_temp)";
//				        String cleanupQuery = "Delete from tsr_temp where number in(Select number from tsr_ssm)";
//				        String syncQuery = "INSERT INTO tsr_ssm (number,status,priority,assignee,application,requestor,createdOn,days)\r\n"
//				        		+ "SELECT\r\n"
//				        		+ "    t.number,\r\n"
//				        		+ "    t.status,\r\n"
//				        		+ "    t.priority,\r\n"
//				        		+ "    t.assignee,\r\n"
//								+ "    t.application,\r\n"
//				        		+ "    t.requestor,\r\n"
//				        		+ "    t.createdOn,\r\n"
//				        		+ "    0 AS days\r\n"
//				        		+ "FROM tsr_temp t";
//				        String updateQuery = "update tsr_ssm set Days = Days + 1";
//				        String truncateQuery = "TRUNCATE TABLE tsr_temp";
//						statement.executeUpdate(deleteQuery);
//				        statement.executeUpdate(cleanupQuery);
//				        statement.executeUpdate(syncQuery);
//				        statement.executeUpdate(updateQuery);
//				        statement.executeUpdate(truncateQuery);
//						System.out.println("Data synchronization and maintenance completed successfully.");
				}
			}
		} catch (Exception e) {
			logger.error("Exception in insertssmData  : " + e);
		} finally {
			assert dbUtil != null;
			dbUtil.closeConnection(null);
		}
	}
	
	@RequestMapping(value = "/sendinc", method = RequestMethod.POST)
	public String sendINC(@RequestBody String issues) {
		String return_status = "SUCCESS";
		try {
			List<Issue> incList = new ArrayList<Issue>();
			issues = "{\"data\":" + issues + "}";
			logger.info("sendINC: "+issues);
			System.out.println("sendINC: "+issues);
			JSONObject jsonObj = new JSONObject(issues);
			String response_issues = jsonObj.getString("data");
			JSONArray response = new JSONArray(response_issues);
			System.out.println("size of HDEVs "+response.length());
			JSONObject Obj;
			for (int i = 0; i < response.length(); i++) {
				Issue inc = new Issue();
				Obj = (JSONObject)response.get(i);
				    inc.set_number(Obj.getString("number"));
					inc.set_status(Obj.getString("status"));
					inc.set_priority(Obj.getString("priority"));
					inc.set_assignee(Obj.getString("assignee"));
					inc.set_application(Obj.getString("application"));
					inc.set_requestor(Obj.getString("requestor"));
					inc.set_createdOn(Obj.getString("createdOn"));
					//added by jaya #1
					inc.set_days(Obj.getString("days"));
					//added by jaya #1
					incList.add(inc);
			}
			insertincData(incList);
		} catch (Exception e) {
			logger.error(e.getMessage());
			return_status = "FAILED";
		}
		return return_status;
	}

	public void insertincData(List<Issue> incList) {
		DBUtil dbUtil = null;
		Statement statement;
		try {
			if (incList.size() > 0) {
				dbUtil = new DBUtil();
				statement = dbUtil.getStatement();
				if (statement != null) {
					for (Issue inc : incList) {
						String insertqry = "INSERT INTO tsr_inc(number, status, priority, assignee, application, requestor, createdOn, days) "
											+ "VALUES('" 
											+ inc.get_number() + "', '"
											+ inc.get_status() + "', '"
											+ inc.get_priority() + "', '"
											+ inc.get_assignee() + "', '"
											+ inc.get_application() + "', '"
											+ inc.get_requestor() + "', '"
											+ inc.get_createdOn() + "', '"
											//added by jaya #2
											+ inc.get_days() + "')";
											//added by jaya #2
					    System.out.println("Invoking API with query: " + insertqry);
					    logger.info("Insert Query: " + insertqry);
						System.out.println(insertqry.toString());
						statement.addBatch(insertqry);
					}
					statement.executeBatch();
//					System.out.println("API invoked successfully!");
//				        String deleteQuery = "DELETE FROM tsr_inc WHERE number NOT IN (SELECT number FROM tsr_itemp)";
//				        String cleanupQuery = "Delete from tsr_itemp where number in(Select number from tsr_inc)";
//				        String syncQuery = "INSERT INTO tsr_inc (number,status,priority,assignee,application,requestor,createdOn,days)\r\n"
//				        		+ "SELECT\r\n"
//				        		+ "    t.number,\r\n"
//				        		+ "    t.status,\r\n"
//				        		+ "    t.priority,\r\n"
//				        		+ "    t.assignee,\r\n"
//								+ "    t.application,\r\n"
//				        		+ "    t.requestor,\r\n"
//				        		+ "    t.createdOn,\r\n"
//				        		+ "    0 AS days\r\n"
//				        		+ "FROM tsr_itemp t";
//				        String updateQuery = "update tsr_inc set Days = Days + 1";
//				        String truncateQuery = "TRUNCATE TABLE tsr_itemp";
//						
//						statement.executeUpdate(deleteQuery);
//				        statement.executeUpdate(cleanupQuery);
//				        statement.executeUpdate(syncQuery);
//				        statement.executeUpdate(updateQuery);
//				        statement.executeUpdate(truncateQuery);
//						System.out.println("Data synchronization and maintenance completed successfully.");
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
    @RequestMapping(value = "/rejectedissues", method = RequestMethod.POST)
    public String rejectedSSM(@RequestBody String issues) {
        String return_status = "SUCCESS";
        try {
            List<Issue> issueList = new ArrayList<Issue>();
            issues = "{\"data\":" + issues + "}";
            logger.info("rejectedSSMtsr: " + issues);
            JSONObject jsonObj = new JSONObject(issues);
            String response_issues = jsonObj.getString("data");
            JSONArray response = new JSONArray(response_issues);
            JSONObject Obj;
            for (int i = 0; i < response.length(); i++) {
                Issue issues1 = new Issue();
                Obj = (JSONObject) response.get(i);
                    issues1.set_type(Obj.getString("type"));
					issues1.set_number(Obj.getString("number"));
					issues1.set_status(Obj.getString("status"));
					issues1.set_priority(Obj.getString("priority"));
					issues1.set_assignee(Obj.getString("assignee"));
					issues1.set_application(Obj.getString("application"));
					issues1.set_requestor(Obj.getString("requestor"));
					issues1.set_createdOn(Obj.getString("createdOn"));
					issues1.set_days(Obj.getString("days"));
					issues1.set_comments(Obj.getString("comments"));
					issueList.add(issues1);
            }
            insertRejectedData(issueList);
        } catch (Exception e) {
            logger.error(e.getMessage());
            return_status = "FAILED";
        }
        return return_status;
    }
	
    // Function to insert rejected SSM data into Reject_table
    public void insertRejectedData(List<Issue> issueList) {
        DBUtil dbUtil = null;
        Statement statement;
        try {
            if (issueList.size() > 0) {
                dbUtil = new DBUtil();
                statement = dbUtil.getStatement();
                if (statement != null) {
                    for (Issue issues1 : issueList) {
                        String insertqry = "INSERT INTO tsr_reject(type,number, status, priority, assignee, application, requestor, createdOn, days, comments) "
						+ "VALUES('"
						+ issues1.get_type() + "', '"
						+ issues1.get_number() + "', '"
						+ issues1.get_status() + "', '"
						+ issues1.get_priority() + "', '"
						+ issues1.get_assignee() + "', '"
						+ issues1.get_application() + "', '"
						+ issues1.get_requestor() + "', '"
						+ issues1.get_createdOn() + "', '"
						+ issues1.get_days() + "', '"
						+ issues1.get_comments() + "')";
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
	

	
	@RequestMapping(value = "/fetchssm", method = RequestMethod.GET)
	public String fetchSSMDetail() {
		DBUtil dbUtil = null;
		Statement statement;
        ResultSet resultSet = null;
        List<Issue> IssueList = new ArrayList<>();
        try {
        	dbUtil = new DBUtil();
			statement = dbUtil.getStatement();
            String query = "SELECT number,status,priority,assignee,application,requestor,createdOn,days FROM tsr_ssm";
            resultSet = statement.executeQuery(query);
            while (resultSet.next()) {
                Issue details = new Issue();
				details.set_number(resultSet.getString("number"));
				details.set_status(resultSet.getString("status"));
				details.set_priority(resultSet.getString("priority"));
				details.set_assignee(resultSet.getString("assignee"));
				details.set_application(resultSet.getString("application"));
				details.set_requestor(resultSet.getString("requestor"));
				details.set_createdOn(resultSet.getString("createdOn"));
				details.set_days(resultSet.getString("days"));
				IssueList.add(details);
            }
            Gson gson = new Gson();
            return gson.toJson(IssueList);
        } catch (Exception e) {
            logger.error("Exception in fetchIssueAsJson : " + e);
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
	
	@RequestMapping(value = "/fetchinc", method = RequestMethod.GET)
	public String fetchINCDetail() {
		DBUtil dbUtil = null;
		Statement statement;
        ResultSet resultSet = null;
        List<Issue> IssueList = new ArrayList<>();
        try {
        	dbUtil = new DBUtil();
			statement = dbUtil.getStatement();
            String query = "SELECT number,status,priority,assignee,application,requestor,createdOn,days FROM tsr_inc";
            resultSet = statement.executeQuery(query);
            while (resultSet.next()) {
                Issue details = new Issue();
				details.set_number(resultSet.getString("number"));
				details.set_status(resultSet.getString("status"));
				details.set_priority(resultSet.getString("priority"));
				details.set_assignee(resultSet.getString("assignee"));
				details.set_application(resultSet.getString("application"));
				details.set_requestor(resultSet.getString("requestor"));
				details.set_createdOn(resultSet.getString("createdOn"));
				details.set_days(resultSet.getString("days"));
				IssueList.add(details);
            }
            Gson gson = new Gson();
            return gson.toJson(IssueList);
        } catch (Exception e) {
            logger.error("Exception in fetchIssueAsJson : " + e);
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
    @RequestMapping(value = "/fetchrejectedissues", method = RequestMethod.GET)
    public String fetchRejected() {
        DBUtil dbUtil = null;
        Statement statement;
        ResultSet resultSet = null;
        List<Issue> IssueList = new ArrayList<>();
        try {
            dbUtil = new DBUtil();
            statement = dbUtil.getStatement();
            //String query = "SELECT number, status, priority, assignee, application, requestor, createdOn, days, comments FROM tsr_reject";
			//added by jaya #4
			String query = "SELECT type, number, status, priority, assignee, application, requestor, createdOn, days, comments FROM tsr_reject";
			//added by jaya #4
			resultSet = statement.executeQuery(query);
			while (resultSet.next()) {
				Issue details = new Issue();
				// Setting the fields using the corresponding setters
				details.set_type(resultSet.getString("type"));
				details.set_number(resultSet.getString("number"));
				details.set_status(resultSet.getString("status"));
				details.set_priority(resultSet.getString("priority"));
				details.set_assignee(resultSet.getString("assignee"));
				details.set_application(resultSet.getString("application"));
				details.set_requestor(resultSet.getString("requestor"));
				details.set_createdOn(resultSet.getString("createdOn"));
				details.set_days(resultSet.getString("days"));
				details.set_comments(resultSet.getString("comments"));				
				// Add the details object to the IssueList
				IssueList.add(details);
			}
            Gson gson = new Gson();
            return gson.toJson(IssueList);
        } catch (Exception e) {
            logger.error("Exception in fetchRejectedIssueAsJson : " + e);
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
	
	public class Issue {
		private String type;
		private String number;
		private String status;
		private String priority;
		private String assignee;
		private String application;
		private String requestor;
		private String createdOn;
		private String days;
		private String comments;
		
		public Issue() {
        this.type = "-";
        this.number = "-";
        this.status = "-";
        this.priority = "-";
        this.assignee = "-";
        this.application = "-";
        this.requestor = "-";
        this.createdOn = "-";
        this.days = "0";
        this.comments = "-";
		}
	
		// Getter and Setter for 'number'
		public String get_type() {
			return type;
		}
		public void set_type(String type) {
			this.type = type;
		}
		// Getter and Setter for 'number'
		public String get_number() {
			return number;
		}
		public void set_number(String number) {
			this.number = number;
		}
		// Getter and Setter for 'status'
		public String get_status() {
			return status;
		}
		public void set_status(String status) {
			this.status = status;
		}
		// Getter and Setter for 'priority'
		public String get_priority() {
			return priority;
		}
		public void set_priority(String priority) {
			this.priority = priority;
		}
		// Getter and Setter for 'assignee'
		public String get_assignee() {
			return assignee;
		}
		public void set_assignee(String assignee) {
			this.assignee = assignee;
		}
		// Getter and Setter for 'application'
		public String get_application() {
			return application;
		}
		public void set_application(String application) {
			this.application = application;
		}
		// Getter and Setter for 'requestor'
		public String get_requestor() {
			return requestor;
		}
		public void set_requestor(String requestor) {
			this.requestor = requestor;
		}
		// Getter and Setter for 'createdOn'
		public String get_createdOn() {
			return createdOn;
		}
		public void set_createdOn(String createdOn) {
			this.createdOn = createdOn;
		}
		// Getter and Setter for 'days'
		public String get_days() {
			return days;
		}
		public void set_days(String days) {
			this.days = days;
		}
		// Getter and Setter for 'comments'
		public String get_comments() {
			return comments;
		}
		public void set_comments(String comments) {
			this.comments = comments;
		}
	}
	
	
	@RequestMapping(value = "/addlogs", method = RequestMethod.POST)
    public String addLogs(@RequestBody String issues) {
        String return_status = "SUCCESS";
        try {
            List<Logs> issueList = new ArrayList<Logs>();
            issues = "{\"data\":" + issues + "}";
            logger.info("Logs: " + issues);
            JSONObject jsonObj = new JSONObject(issues);
            String response_issues = jsonObj.getString("data");
            JSONArray response = new JSONArray(response_issues);
            JSONObject Obj;
            for (int i = 0; i < response.length(); i++) {
                Logs log = new Logs();
                Obj = (JSONObject) response.get(i);
                    log.set_log_date(Obj.getString("log_date"));
					log.set_sys_date(Obj.getString("sys_date"));
					log.set_log(Obj.getString("log"));
					issueList.add(log);
            }
            insertLog(issueList);
        } catch (Exception e) {
            logger.error(e.getMessage());
            return_status = "FAILED";
        }
        return return_status;
    }
	
    // Function to insert rejected SSM data into Reject_table
    public void insertLog(List<Logs> issueList) {
        DBUtil dbUtil = null;
        Statement statement;
        try {
            if (issueList.size() > 0) {
                dbUtil = new DBUtil();
                statement = dbUtil.getStatement();
                if (statement != null) {
                    for (Logs issues : issueList) {
                        String insertqry = "INSERT INTO tsr_log(log_date,sys_date,log) "
						+ "VALUES('"
						+ issues.get_log_date() + "', '"
						+ issues.get_sys_date() + "', '"
						+ issues.get_log() + "')";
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
    @RequestMapping(value = "/fetchlogs", method = RequestMethod.GET)
    public String fetchLog() {
        DBUtil dbUtil = null;
        Statement statement;
        ResultSet resultSet = null;
        List<Logs> IssueList = new ArrayList<>();
        try {
            dbUtil = new DBUtil();
            statement = dbUtil.getStatement();
            String query = "SELECT log_date,sys_date,log FROM tsr_log";
			resultSet = statement.executeQuery(query);
			while (resultSet.next()) {
				Logs details = new Logs();
				details.set_log_date(resultSet.getString("log_date"));
				details.set_sys_date(resultSet.getString("sys_date"));
				details.set_log(resultSet.getString("log"));			
				// Add the details object to the IssueList
				IssueList.add(details);
			}
            Gson gson = new Gson();
            return gson.toJson(IssueList);
        } catch (Exception e) {
            logger.error("Exception in fetchRejectedIssueAsJson : " + e);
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
	
   @RequestMapping(value = "/deletedata", method = RequestMethod.GET)
   public void deleteALMA() {
       DBUtil dbUtil = null;
       Statement statement;
       try {
           dbUtil = new DBUtil();
           statement = dbUtil.getStatement();
           if (statement != null) {
               String deleteQuery = "DELETE FROM tsr_log";
               statement.executeUpdate(deleteQuery);
               System.out.println("API invoked successfully!");
           }

       } catch (Exception e) {
           logger.error("Exception in insertalmaData  : " + e);
       } finally {
           assert dbUtil != null;
           dbUtil.closeConnection(null);
       }
   }
   //added by jaya #3
   // to delete inc from tsr_inc

    @RequestMapping(value = "/deleteinc", method = RequestMethod.GET)
    public void deleteINC() {
        DBUtil dbUtil = null;
        Statement statement;
        try {
            dbUtil = new DBUtil();
            statement = dbUtil.getStatement();
            if (statement != null) {
               String deleteQuery = "DELETE FROM tsr_inc";
               statement.executeUpdate(deleteQuery);
               System.out.println("INC data deleted successfully!");
            }
        } catch (Exception e) {
        logger.error("Exception in deleteINC  : " + e);
        } finally {
            assert dbUtil != null;
            dbUtil.closeConnection(null);
        }
    }
    
	// to delete ssm from tsr_ssm

    @RequestMapping(value = "/deletessm", method = RequestMethod.GET)
    public void deleteSSM() {
        DBUtil dbUtil = null;
        Statement statement;
        try {
            dbUtil = new DBUtil();
            statement = dbUtil.getStatement();
            if (statement != null) {
				String deleteQuery = "DELETE FROM tsr_ssm";
				statement.executeUpdate(deleteQuery);
				System.out.println("SSM data deleted successfully!");
       		 }
    	} catch (Exception e) {
        	logger.error("Exception in deleteSSM  : " + e);
    	} finally {
        	assert dbUtil != null;
        	dbUtil.closeConnection(null);
		}	
    }  
	
	@RequestMapping(value = "/deleterejectedissues", method = RequestMethod.GET)
    public void deletereject() {
        DBUtil dbUtil = null;
        Statement statement;
        try {
            dbUtil = new DBUtil();
            statement = dbUtil.getStatement();
            if (statement != null) {
				String deleteQuery = "DELETE FROM tsr_reject";
				statement.executeUpdate(deleteQuery);
				System.out.println("Rejected data deleted successfully!");
       		 }
    	} catch (Exception e) {
        	logger.error("Exception in deleteRejected  : " + e);
    	} finally {
        	assert dbUtil != null;
        	dbUtil.closeConnection(null);
		}	
    }  
	
	//added by jaya #3

	public class Logs {
		private String log_date;
		private String sys_date;
		private String log;
		
		public Logs() {
        this.log_date = "-";
        this.sys_date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        this.log = "-";
		}
	
		public String get_log_date() {
			return log_date;
		}
		public void set_log_date(String log_date) {
			this.log_date = log_date;
		}
		public String get_sys_date() {
			return sys_date;
		}
		public void set_sys_date(String sys_date) {
			this.sys_date = sys_date;
		}
		public String get_log() {
			return log;
		}
		public void set_log(String log) {
			this.log = log;
		}
		
	}

	
	
}